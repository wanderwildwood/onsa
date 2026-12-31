/*
* Copyright 2024 Michael Moessner
*
* This file is part of Tuner.
*
* Tuner is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* Tuner is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with Tuner.  If not, see <http://www.gnu.org/licenses/>.
*/
package com.wanderwildwood.onsa.viewmodels

import com.wanderwildwood.onsa.ui.tuning.tunedAfter
import com.wanderwildwood.onsa.notedetection.MicInput
import com.wanderwildwood.onsa.tone.BellSynth
import com.wanderwildwood.onsa.tone.TonePlayer
import com.wanderwildwood.onsa.ui.tuning.ChimeGate
import kotlinx.coroutines.Dispatchers
import com.wanderwildwood.onsa.notenames.ReadInKey
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.wanderwildwood.onsa.instruments.Instrument
import com.wanderwildwood.onsa.instruments.InstrumentResources
import com.wanderwildwood.onsa.notedetection.FrequencyDetectionCollectedResults
import com.wanderwildwood.onsa.notedetection.FrequencyEvaluationResult
import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.notedetection.checkTuning
import com.wanderwildwood.onsa.preferences.PreferenceResources
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.temperaments.TemperamentResources
import com.wanderwildwood.onsa.tuner.Tuner
import com.wanderwildwood.onsa.ui.instruments.StringWithInfo
import com.wanderwildwood.onsa.ui.instruments.StringsState
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.plot.GestureBasedViewPort
import com.wanderwildwood.onsa.ui.screens.InstrumentTunerData
import com.wanderwildwood.onsa.ui.tuning.PitchHistoryState
import com.wanderwildwood.onsa.ui.tuning.ShownReading
import com.wanderwildwood.onsa.ui.tuning.ShownReadingGate
import com.wanderwildwood.onsa.ui.tuning.ReadingWindow
import com.wanderwildwood.onsa.ui.tuning.looksLike
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InstrumentTunerViewModel @Inject constructor (
    val pref: PreferenceResources,
    val instruments: InstrumentResources,
    val temperaments: TemperamentResources
) : ViewModel(), InstrumentTunerData {
    override val musicalScale: StateFlow<MusicalScale2> get() = temperaments.musicalScale
    override val notePrintOptions: StateFlow<NotePrintOptions2> get() = pref.notePrintOptions
    override val toleranceInCents: StateFlow<Int> get() = pref.toleranceInCents
    override val readInKey: StateFlow<ReadInKey> = pref.readInKey
        .map { ReadInKey.of(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ReadInKey.of(pref.readInKey.value))

    private var autodetectedTargetNote = musicalScale.value.referenceNote
    private var currentSmoothedFrequency = musicalScale.value.referenceFrequency

    /** False until a first pitch arrives: [currentSmoothedFrequency] is then only a stand-in, and
     * judging it would show A4 as heard in tune (and ring the bell for it) in a silent room. */
    private var heardAny = false

    override var pitchHistoryState: PitchHistoryState = PitchHistoryState(
        computePitchHistorySize()
    )
        private set

    override val pitchHistoryGestureBasedViewPort: GestureBasedViewPort
            = GestureBasedViewPort()
    // The pitch detection updates these at its full rate; the screen sees them through
    // [shownGate], at most twice a second and only when what it draws would change.
    private var liveTuningState = TuningState.Unknown
    private var liveTargetNote = autodetectedTargetNote

    override var tuningState by mutableStateOf(TuningState.Unknown)
        private set

    override var targetNote by mutableStateOf(autodetectedTargetNote)
        private set

    private val heard = ReadingWindow()
    private val shownGate = ShownReadingGate(liveReading()) { a, b -> a.looksLike(b) }

    override var shownCents by mutableStateOf<Int?>(null)

    /** The strings whose last reading was in tune; emptied when the tuning or the pitch changes. */
    override var tunedStringKeys by mutableStateOf<Set<Int>>(emptySet())
        private set

    override val showPitchGraph: StateFlow<Boolean> get() = pref.showPitchGraph
    override fun toggleReadoutAndGraph() {
        pref.writeShowPitchGraph(!pref.showPitchGraph.value)
    }
    private var shownClock: Job? = null
    override var targetNoteForLockButton: MusicalNote by mutableStateOf(autodetectedTargetNote)
        private set

    override var selectedNoteKey by mutableStateOf<Int?>(null)
        private set

    override val instrument: StateFlow<Instrument> get() = instruments.currentInstrument

    override var strings by mutableStateOf<ImmutableList<StringWithInfo>?>(
        instrument.value.strings.mapIndexed { index, note ->
            StringWithInfo(note, index) //, musicalScale.value.getNoteIndex(note))
        }.toImmutableList()
    )
        private set

    override val stringsState = StringsState(-musicalScale.value.noteIndexBegin)

    override fun onStringClicked(key: Int, note: MusicalNote) {
        selectedNoteKey = if (selectedNoteKey == key) null else key
        handleTargetNoteOnSelectionChange(selectedNoteKey)
        // leave tuningState unknown in case, this should only be changed by the
        // frequencyEvaluator callback
        resetTuningState(null)
        showNow()
    }

    // The note to tune against by ear. The mic is off while it sounds, or the tuner would only
    // hear the phone; it comes back when the tone stops, if the screen still wants it.
    private val tone = TonePlayer()
    private var tunerWanted = false
    private var toneRun = 0

    override var soundingNote by mutableStateOf<MusicalNote?>(null)
        private set

    override fun onStringLongClicked(key: Int, note: MusicalNote) {
        val scale = musicalScale.value
        val index = scale.getNoteIndex2(note)
        if (index == Int.MAX_VALUE) return
        stopChime()
        if (!MicInput.debugFlag(MicInput.LISTEN_TO_TONE_NAME)) tuner.disconnect()
        soundingNote = note
        val mine = ++toneRun
        MicInput.logTone(scale.getNoteFrequency(index))
        tone.start(scale.getNoteFrequency(index)) {
            // From the audio thread, when the note has ended by itself or been stopped.
            viewModelScope.launch(Dispatchers.Main) { if (mine == toneRun) toneEnded() }
        }
    }

    override fun stopTone() {
        if (soundingNote == null) return
        tone.stop()
        toneEnded()
    }

    private fun toneEnded() {
        toneRun++
        soundingNote = null
        if (tunerWanted) tuner.connect()
    }

    // The bell when a note comes in tune. The mic is off while it rings, as for the held note:
    // the tuner would hear the bell in place of the string.
    private val bell = TonePlayer()
    private val chimeGate = ChimeGate()
    private var chiming = false
    private var chimeRun = 0

    private fun chimeIfInTune(reading: ShownReading) {
        // Asked even while the bell is off, so switching it on does not ring for an old note.
        if (!chimeGate.offer(reading) || !pref.chime.value || soundingNote != null) return
        val scale = musicalScale.value
        val index = scale.getNoteIndex2(reading.targetNote)
        if (index == Int.MAX_VALUE) return
        if (!MicInput.debugFlag(MicInput.LISTEN_TO_TONE_NAME)) tuner.disconnect()
        chiming = true
        val mine = ++chimeRun
        val sound = BellSynth(TonePlayer.RATE, scale.getNoteFrequency(index))
        MicInput.logTone(sound.hz)
        bell.start(sound) {
            viewModelScope.launch(Dispatchers.Main) {
                // The last of it is still on its way out of the speaker.
                delay(CHIME_TAIL_MS)
                if (mine == chimeRun) {
                    chiming = false
                    if (tunerWanted && soundingNote == null) tuner.connect()
                }
            }
        }
    }

    private fun stopChime() {
        chimeRun++
        chiming = false
        bell.stop()
    }

    override fun onCleared() {
        bell.stop()
        tone.stop()
        super.onCleared()
    }

    override fun onClearFixedTargetClicked() {
        selectedNoteKey = null
        handleTargetNoteOnSelectionChange(selectedNoteKey)
        resetTuningState(null)
        showNow()
    }

    private val tuner = Tuner(
        pref,
        instruments.currentInstrument,
        musicalScale,
        viewModelScope,
        onResultAvailableListener = object : Tuner.OnResultAvailableListener {
            override fun onFrequencyDetected(result: FrequencyDetectionCollectedResults) { }

            override fun onFrequencyEvaluated(result: FrequencyEvaluationResult) {
                if (result.smoothedFrequency > 0f) {
                    MicInput.logHeard(result.smoothedFrequency)
                    pitchHistoryState.record(result.smoothedFrequency)
                    currentSmoothedFrequency = result.smoothedFrequency
                    heardAny = true

                    val noteBefore = liveTargetNote
                    result.target?.let { tuningTarget ->
                        handleTargetNoteOnAutodetectChange(tuningTarget.note)
                    }
                    // A median across two notes means nothing: start again on the new one.
                    if (liveTargetNote != noteBefore)
                        heard.clear()
                    heard.add(result.smoothedFrequency)
                }
                //Log.v("Tuner", "ScientificTunerViewModel: dt = ${result.timeSinceThereIsNoFrequencyDetectionResult}")
                resetTuningState(result.timeSinceThereIsNoFrequencyDetectionResult)
            }
        }
    )


    init {
        viewModelScope.launch {
            pref.pitchHistoryDuration.collect {
                pitchHistoryState.resize(computePitchHistorySize())
            }
        }
        viewModelScope.launch {
            pref.windowSize.collect {
                pitchHistoryState.resize(computePitchHistorySize())
            }
        }
        viewModelScope.launch {
            pref.overlap.collect {
                pitchHistoryState.resize(computePitchHistorySize())
            }
        }

        viewModelScope.launch {
            instruments.currentInstrument.collect {
                strings = it.strings.mapIndexed { index, note ->
                    StringWithInfo(note, index) //, musicalScale.value.getNoteIndex(note))
                }.toImmutableList()
                tunedStringKeys = emptySet()
                // A string picked on one instrument says nothing about the next.
                if (selectedNoteKey != null) onClearFixedTargetClicked()
            }
        }
        // Another reference pitch or temperament: what was in tune before no longer is.
        viewModelScope.launch {
            musicalScale.collect { tunedStringKeys = emptySet() }
        }
    }
    override fun startTuner() {
        tunerWanted = true
        // Not while the phone itself is sounding a note; [toneEnded] connects it then.
        if (soundingNote == null && !chiming) tuner.connect()
        if (shownClock?.isActive != true) {
            shownClock = viewModelScope.launch {
                while (isActive) {
                    delay(ShownReadingGate.INTERVAL_MS)
                    val reading = windowReading()
                    shownGate.offer(reading)
                    heard.clear()
                    if (!chiming) chimeIfInTune(reading)
                    shownGate.take()?.let { show(it) }
                }
            }
        }
    }
    override fun stopTuner() {
        tunerWanted = false
        // Leaving the screen ends the tone with it: nothing else would say it is still sounding.
        if (soundingNote != null) { tone.stop(); toneRun++; soundingNote = null }
        stopChime()
        tuner.disconnect()
        shownClock?.cancel()
        shownClock = null
    }

    private fun liveReading(): ShownReading {
        val scale = musicalScale.value
        return ShownReading.of(
            liveTargetNote,
            liveTuningState,
            currentSmoothedFrequency,
            scale.getNoteFrequency(scale.getNoteIndex2(liveTargetNote))
        )
    }

    /** The half second just heard, as one reading: its median against the note aimed at. */
    private fun windowReading(): ShownReading {
        val frequency = heard.median() ?: return liveReading()
        val scale = musicalScale.value
        val targetFrequency = scale.getNoteFrequency(scale.getNoteIndex2(liveTargetNote))
        val state = if (liveTuningState == TuningState.Unknown)
            TuningState.Unknown
        else
            checkTuning(frequency, targetFrequency, toleranceInCents.value.toFloat())
        return ShownReading.of(liveTargetNote, state, frequency, targetFrequency)
    }

    private fun show(reading: ShownReading) {
        // When the string dies away the last reading stays (grayed by the screen), until a
        // new note is aimed at: cents from another note would mean nothing.
        if (reading.cents != null)
            shownCents = reading.cents
        else if (reading.targetNote != targetNote)
            shownCents = null
        targetNote = reading.targetNote
        tuningState = reading.tuningState
        if (!instrument.value.isChromatic)
            tunedStringKeys = tunedAfter(tunedStringKeys, reading, selectedNoteKey, strings)
        pitchHistoryState.publish()
    }

    /** A tap on a string or the lock button: shown at once, not on the next tick. */
    private fun showNow() {
        heard.clear()
        val reading = liveReading()
        shownGate.showNow(reading)
        show(reading)
    }

    private fun handleTargetNoteOnSelectionChange(
        selectedNoteKey: Int? = null,
    ) {
        this.selectedNoteKey = selectedNoteKey
        liveTargetNote = if (selectedNoteKey == null) {
            autodetectedTargetNote
        } else if (instrument.value.isChromatic) {
            musicalScale.value.getNote(
                musicalScale.value.noteIndexBegin + selectedNoteKey
            )
        } else {
            strings?.find { it.key == selectedNoteKey }?.note ?: autodetectedTargetNote
        }

        if (selectedNoteKey != null) {
            targetNoteForLockButton = liveTargetNote
        }
    }

    private fun handleTargetNoteOnAutodetectChange(
        autodetectedTargetNote: MusicalNote
    ) {
        this.autodetectedTargetNote = autodetectedTargetNote
        if (selectedNoteKey == null)
            liveTargetNote = autodetectedTargetNote
    }

    /** Only provide the timeWithoutFreqDetectionResult if available */
    private fun resetTuningState(timeSinceThereIsNoFrequencyDetectionResult: Float? = null) {
        liveTuningState = if (!heardAny) {
            TuningState.Unknown
        } else if (timeSinceThereIsNoFrequencyDetectionResult == null
            && liveTuningState == TuningState.Unknown) {
            TuningState.Unknown
        } else if (timeSinceThereIsNoFrequencyDetectionResult != null
            && timeSinceThereIsNoFrequencyDetectionResult > DURATION_FOR_MARKING_NOTEDETECTION_AS_INACTIVE) {
            TuningState.Unknown
        } else {
            val noteIndex = musicalScale.value.getNoteIndex2(liveTargetNote)
            checkTuning(
                currentSmoothedFrequency,
                musicalScale.value.getNoteFrequency(noteIndex),
                toleranceInCents.value.toFloat()
            )
        }
    }

    /** Compute number of samples to be stored in pitch history. */
    private fun computePitchHistorySize() = PitchHistoryState.computePitchHistorySize(
        pref.pitchHistoryDuration.value,
        pref.sampleRate, pref.windowSize.value,
        pref.overlap.value
    )

    companion object {
        const val DURATION_FOR_MARKING_NOTEDETECTION_AS_INACTIVE = 0.5f // in seconds

        private const val CHIME_TAIL_MS = 150L
    }

}