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
package com.wanderwildwood.onsa.ui.screens

import com.wanderwildwood.onsa.ui.tuning.ToneSounding
import com.wanderwildwood.onsa.notenames.ReadInKey
import com.wanderwildwood.onsa.notenames.writtenNote
import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.times
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.ui.tuning.InstrumentTitle
import com.wanderwildwood.onsa.ui.tuning.LockedLine
import com.wanderwildwood.onsa.ui.tuning.NeighborNotes
import com.wanderwildwood.onsa.ui.tuning.ScaleLine
import com.wanderwildwood.onsa.ui.tuning.StringCircles
import com.wanderwildwood.onsa.ui.tuning.circleLayout
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wanderwildwood.onsa.ui.misc.AudioPermissionBanner
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.ui.misc.MetronomeButton
import com.wanderwildwood.onsa.instruments.Instrument
import com.wanderwildwood.onsa.instruments.InstrumentIcon
import com.wanderwildwood.onsa.notedetection.SortedAndDistinctInstrumentStrings
import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.ui.instruments.StringWithInfo
import com.wanderwildwood.onsa.ui.instruments.Strings
import com.wanderwildwood.onsa.ui.instruments.StringsScrollMode
import com.wanderwildwood.onsa.ui.instruments.StringsSidebarPosition
import com.wanderwildwood.onsa.ui.instruments.StringsState
import com.wanderwildwood.onsa.ui.misc.TunerScaffold
import com.wanderwildwood.onsa.ui.misc.rememberTunerAudioPermission
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.notes.rememberMaxNoteSize
import com.wanderwildwood.onsa.ui.plot.GestureBasedViewPort
import com.wanderwildwood.onsa.ui.theme.TunerTheme
import com.wanderwildwood.onsa.ui.tuning.PitchHistory
import com.wanderwildwood.onsa.ui.tuning.PitchHistoryState
import com.wanderwildwood.onsa.ui.tuning.TuningReadout
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private val CONCERT_PITCH = MutableStateFlow(ReadInKey.C)

interface InstrumentTunerData {
    val musicalScale: StateFlow<MusicalScale2>
    val notePrintOptions: StateFlow<NotePrintOptions2>
    val toleranceInCents: StateFlow<Int>

    /** The key the chromatic readout names notes in; concert pitch unless set. */
    val readInKey: StateFlow<ReadInKey> get() = CONCERT_PITCH

    val instrument: StateFlow<Instrument>

    // Data specific to instruments
    val strings: ImmutableList<StringWithInfo>?
    val selectedNoteKey: Int?
    val stringsState: StringsState
    fun onStringClicked(key: Int, note: MusicalNote)

    /** The note the phone is sounding to tune against, or null; the tuner does not listen meanwhile. */
    val soundingNote: MusicalNote? get() = null
    /** A string's label held down: sound its note until [stopTone] or a minute has gone. */
    fun onStringLongClicked(key: Int, note: MusicalNote) {}
    fun stopTone() {}
    //val onStringClicked: (key: Int, note: MusicalNote) -> (Unit)

    // Data specific to history plot
    val pitchHistoryState: PitchHistoryState

    val pitchHistoryGestureBasedViewPort: GestureBasedViewPort
    val tuningState: TuningState

    /** Cents from [targetNote] as last shown (averaged, rounded); kept after the note dies
     * away, null until something is heard on this note. */
    val shownCents: Int?

    /** Keys of the strings whose last reading was in tune: each carries a small tick. */
    val tunedStringKeys: Set<Int> get() = emptySet()

    /** The pitch graph in place of the readout; a tap on either switches. */
    val showPitchGraph: StateFlow<Boolean>
    fun toggleReadoutAndGraph()

    // Data shared over different plots
    val targetNote: MusicalNote

    /** Same as target note but does not change, when note is unselected. */
    val targetNoteForLockButton: MusicalNote

    // others
    fun onClearFixedTargetClicked()

    fun startTuner()
    fun stopTuner()
}

private fun checkInstrumentCompatibility(
    musicalScale: MusicalScale2,
    instrument: Instrument): Boolean {
    if (instrument.isChromatic)
        return true
    val sortedStrings = SortedAndDistinctInstrumentStrings(instrument, musicalScale)
    return when {
        sortedStrings.sortedAndDistinctNoteIndices.isEmpty() -> true
        sortedStrings.sortedAndDistinctNoteIndices.last() == Int.MAX_VALUE -> false
        else -> true
    }
}

@Composable
fun InstrumentTuner(
    data: InstrumentTunerData,
    canNavigateUp: Boolean,
    onNavigateUpClicked: () -> Unit,
    onPreferenceButtonClicked: () -> Unit,
    onReferenceNoteClicked: () -> Unit,
    onTemperamentClicked: () -> Unit,
    onStretchTuningClicked: () -> Unit,
    onMetronomeClicked: () -> Unit = {},
    onInstrumentButtonClicked: () -> Unit,
    modifier: Modifier = Modifier,
    tunerPlotStyle: TunerPlotStyle = TunerPlotStyle.create()
) {
    val instrumentAsState by data.instrument.collectAsStateWithLifecycle()
    val isEmptyInstrument = !instrumentAsState.isChromatic && instrumentAsState.strings.isEmpty()

    val musicalScale by data.musicalScale.collectAsStateWithLifecycle()
    val notePrintOptions by data.notePrintOptions.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val title = instrumentAsState.group?.let { stringResource(it.nameResource) }
        ?: instrumentAsState.getNameString(context)
    val scaleLine: @Composable () -> Unit = {
        ScaleLine(
            musicalScale = musicalScale,
            notePrintOptions = notePrintOptions,
            onReferenceNoteClicked = onReferenceNoteClicked,
            onTemperamentClicked = onTemperamentClicked,
            onStretchTuningClicked = onStretchTuningClicked,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
    val permission = rememberTunerAudioPermission()
    val permissionGranted = permission.granted

    LifecycleResumeEffect(permissionGranted) {
        if (permissionGranted)
            data.startTuner()
        onPauseOrDispose { data.stopTuner() }
    }
    TunerScaffold(
        canNavigateUp = canNavigateUp,
        onNavigateUpClicked = onNavigateUpClicked,
        showPreferenceButton = true,
        onPreferenceButtonClicked = onPreferenceButtonClicked,
        // The pitch, the temperament and the sharps or flats are chosen in Settings; the first two
        // stand under the strings when they are not the usual ones.
        showBottomBar = false,
        titleContent = { InstrumentTitle(title, onInstrumentButtonClicked) },
        defaultModeTools = { MetronomeButton(onMetronomeClicked) },
        musicalScale = musicalScale,
        notePrintOptions = notePrintOptions,
        modifier = modifier
    ) { paddingValues ->
        val configuration = LocalConfiguration.current
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            AudioPermissionBanner(permission)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE && !isEmptyInstrument) {
                    InstrumentTunerLandscape(
                        data = data,
                        modifier = Modifier.fillMaxSize(),
                        onInstrumentButtonClicked = onInstrumentButtonClicked,
                        scaleLine = scaleLine,
                        tunerPlotStyle = tunerPlotStyle
                    )
                } else {
                    InstrumentTunerPortrait(
                        data = data,
                        modifier = Modifier.fillMaxSize(),
                        onInstrumentButtonClicked = onInstrumentButtonClicked,
                        scaleLine = scaleLine,
                        tunerPlotStyle = tunerPlotStyle
                    )
                }
            }
        }
    }
}

/** The readout or the graph in the same place, never both; a tap on either switches. While the
 * phone sounds a note to tune against, that note is there instead. */
@Composable
private fun ReadoutOrGraph(
    data: InstrumentTunerData,
    tunerPlotStyle: TunerPlotStyle,
    modifier: Modifier = Modifier
) {
    val musicalScale by data.musicalScale.collectAsStateWithLifecycle()
    val notePrintOptions by data.notePrintOptions.collectAsStateWithLifecycle()
    val toleranceInCents by data.toleranceInCents.collectAsStateWithLifecycle()
    val instrument by data.instrument.collectAsStateWithLifecycle()
    val showGraph by data.showPitchGraph.collectAsStateWithLifecycle()
    val sounding = data.soundingNote
    if (sounding != null) {
        ToneSounding(
            note = sounding,
            notePrintOptions = notePrintOptions,
            modifier = modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { data.stopTone() }
                .padding(tunerPlotStyle.margin)
        )
    } else if (!showGraph) {
        val readInKey by data.readInKey.collectAsStateWithLifecycle()
        // Only the chromatic tuner transposes: a string is tuned to what it sounds.
        val written = if (instrument.isChromatic)
            musicalScale.writtenNote(data.targetNote, readInKey) else null
        TuningReadout(
            targetNote = written ?: data.targetNote,
            soundingNote = if (written != null) data.targetNote else null,
            keyName = if (written != null) stringResource(readInKey.nameResource) else null,
            isString = !instrument.isChromatic,
            cents = data.shownCents,
            tuningState = data.tuningState,
            toleranceInCents = toleranceInCents,
            notePrintOptions = notePrintOptions,
            modifier = modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { data.toggleReadoutAndGraph() }
                .padding(tunerPlotStyle.margin)
        )
    } else {
        val noteWidthDp = rememberNoteWidth(musicalScale, notePrintOptions, tunerPlotStyle)
        val scope = rememberCoroutineScope()
        PitchHistory(
            state = data.pitchHistoryState,
            musicalScale = musicalScale,
            notePrintOptions = notePrintOptions,
            modifier = modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    // A finger's tap often drifts enough to count as a small
                    // drag, which leaves the graph in its own zoom: a tap still
                    // goes back to the readout, and ends that zoom on the way.
                    scope.launch { data.pitchHistoryGestureBasedViewPort.finish() }
                    data.toggleReadoutAndGraph()
                },
            gestureBasedViewPort = data.pitchHistoryGestureBasedViewPort,
            tuningState = data.tuningState,
            targetNote = data.targetNote,
            toleranceInCents = toleranceInCents,
            plotWindowPadding = DpRect(
                bottom = tunerPlotStyle.margin,
                top = tunerPlotStyle.margin,
                left = tunerPlotStyle.margin,
                right = noteWidthDp
            ),
            lineWidth = tunerPlotStyle.plotLineWidth,
            lineColor = tunerPlotStyle.plotLineColor,
            lineWidthInactive = tunerPlotStyle.plotLineWidthInactive,
            lineColorInactive = tunerPlotStyle.inactiveColor,
            pointSize = tunerPlotStyle.plotPointSize,
            pointSizeInactive = tunerPlotStyle.plotPointSizeInactive,
            colorInTune = tunerPlotStyle.positiveColor,
            colorOutOfTune = tunerPlotStyle.negativeColor,
            colorInactive = tunerPlotStyle.inactiveColor,
            targetNoteLineWidth = tunerPlotStyle.targetNoteLineWith,
            colorOnInTune = tunerPlotStyle.onPositiveColor,
            colorOnOutOfTune = tunerPlotStyle.onNegativeColor,
            colorOnInactive = tunerPlotStyle.onInactiveColor,
            centDeviationStyle = tunerPlotStyle.toleranceTickFontStyle,
            //centDeviationColor = ,
            toleranceLineColor = tunerPlotStyle.toleranceColor,
            toleranceLabelStyle = tunerPlotStyle.toleranceTickFontStyle,
            toleranceLabelColor = tunerPlotStyle.toleranceColor,
            tickLineWidth = tunerPlotStyle.tickLineWidth,
            tickLineColor = tunerPlotStyle.tickLineColor,
            tickLabelStyle = tunerPlotStyle.stringFontStyle,
            plotWindowOutline = if (data.pitchHistoryGestureBasedViewPort.isActive)
                tunerPlotStyle.plotWindowOutlineDuringGesture
            else
                tunerPlotStyle.plotWindowOutline
        )
    }
}

/** The widest note name there can be, for the names beside the graph or a list of strings. */
@Composable
private fun rememberNoteWidth(
    musicalScale: MusicalScale2,
    notePrintOptions: NotePrintOptions2,
    tunerPlotStyle: TunerPlotStyle
): Dp {
    val noteNames = remember(musicalScale) {
        musicalScale.temperament.noteNames(musicalScale.rootNote)
    }
    return rememberMaxNoteSize(
        notes = noteNames.notes,
        notePrintOptions = notePrintOptions,
        fontSize = tunerPlotStyle.stringFontStyle.fontSize,
        octaveRange = musicalScale.getNote(musicalScale.noteIndexBegin).octave..
            musicalScale.getNote(musicalScale.noteIndexEnd - 1).octave
    ).width + 8.dp + 4.dp
}

/** Under the title, small: which tuning of the instrument this is, or what is wrong with it. */
@Composable
private fun TuningName(data: InstrumentTunerData, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val musicalScale by data.musicalScale.collectAsStateWithLifecycle()
    val instrument by data.instrument.collectAsStateWithLifecycle()
    val scaleInvalid = remember(musicalScale, instrument) {
        !checkInstrumentCompatibility(musicalScale, instrument)
    }
    val tuning = if (instrument.group != null) instrument.getTuningNameString(LocalContext.current) else null
    if (!scaleInvalid && tuning == null) return
    Column(modifier.clickable(onClick = onClick)) {
        if (tuning != null)
            TextMMD(tuning, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (scaleInvalid)
            TextMMD(
                stringResource(R.string.incorrect_temperament),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
    }
}

/** The strings as circles, or the notes beside the one heard: a tap listens for one alone, a
 * hold sounds it. More strings than circles have room for are a list that scrolls. */
@Composable
private fun Notes(
    data: InstrumentTunerData,
    maxHeight: Dp,
    tunerPlotStyle: TunerPlotStyle,
    modifier: Modifier = Modifier
) {
    val musicalScale by data.musicalScale.collectAsStateWithLifecycle()
    val notePrintOptions by data.notePrintOptions.collectAsStateWithLifecycle()
    val instrument by data.instrument.collectAsStateWithLifecycle()
    val readInKey by data.readInKey.collectAsStateWithLifecycle()
    val heard = data.shownCents != null
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (data.selectedNoteKey != null) {
            LockedLine(
                note = data.targetNoteForLockButton.let { note ->
                    if (instrument.isChromatic) musicalScale.writtenNote(note, readInKey) ?: note else note
                },
                isChromatic = instrument.isChromatic,
                notePrintOptions = notePrintOptions,
                onClick = { data.onClearFixedTargetClicked() }
            )
        }
        if (instrument.isChromatic) {
            NeighborNotes(
                musicalScale = musicalScale,
                note = data.targetNote,
                heard = heard,
                selectedKey = data.selectedNoteKey,
                readInKey = readInKey,
                notePrintOptions = notePrintOptions,
                onClick = data::onStringClicked,
                onLongClick = data::onStringLongClicked,
                modifier = Modifier.padding(horizontal = tunerPlotStyle.margin, vertical = 10.dp)
            )
        } else data.strings?.takeIf { it.isNotEmpty() }?.let { strings ->
            BoxWithConstraints(
                Modifier.fillMaxWidth().padding(horizontal = tunerPlotStyle.margin),
                contentAlignment = Alignment.Center
            ) {
                val layout = circleLayout(strings.size, maxWidth, maxHeight)
                if (layout != null) StringCircles(
                    strings = strings,
                    layout = layout,
                    targetNote = if (heard) data.targetNote else null,
                    selectedKey = data.selectedNoteKey,
                    tunedKeys = data.tunedStringKeys,
                    notePrintOptions = notePrintOptions,
                    onClick = data::onStringClicked,
                    onLongClick = data::onStringLongClicked
                ) else Strings(
                    strings = strings,
                    musicalScale = musicalScale,
                    modifier = Modifier.fillMaxWidth().heightIn(0.dp, maxHeight),
                    tuningState = data.tuningState,
                    highlightedNoteKey = data.selectedNoteKey,
                    highlightedNote = data.targetNote,
                    tunedKeys = data.tunedStringKeys,
                    notePrintOptions = notePrintOptions,
                    defaultColor = tunerPlotStyle.stringColor,
                    onDefaultColor = tunerPlotStyle.onStringColor,
                    inTuneColor = tunerPlotStyle.positiveColor,
                    onInTuneColor = tunerPlotStyle.onPositiveColor,
                    outOfTuneColor = tunerPlotStyle.negativeColor,
                    onOutOfTuneColor = tunerPlotStyle.onNegativeColor,
                    unknownTuningColor = tunerPlotStyle.inactiveStringColor,
                    onUnknownTuningColor = tunerPlotStyle.onInactiveStringColor,
                    fontSize = tunerPlotStyle.stringFontStyle.fontSize,
                    sidebarPosition = StringsSidebarPosition.End,
                    sidebarWidth = rememberNoteWidth(musicalScale, notePrintOptions, tunerPlotStyle),
                    outline = if (data.stringsState.scrollMode == StringsScrollMode.Manual)
                        tunerPlotStyle.plotWindowOutlineDuringGesture
                    else
                        tunerPlotStyle.plotWindowOutline,
                    state = data.stringsState,
                    onStringLongClicked = data::onStringLongClicked,
                    onStringClicked = data::onStringClicked
                )
            }
        }
    }
}

@Composable
fun InstrumentTunerPortrait(
    data: InstrumentTunerData,
    modifier: Modifier = Modifier,
    onInstrumentButtonClicked: () -> Unit = {},
    scaleLine: @Composable () -> Unit = {},
    tunerPlotStyle: TunerPlotStyle = TunerPlotStyle.create()
) {
    BoxWithConstraints(modifier = modifier) {
        val stringsHeight = 0.4f * maxHeight
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            TuningName(
                data, onInstrumentButtonClicked,
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
            ReadoutOrGraph(data, tunerPlotStyle, Modifier.fillMaxWidth().weight(1f))
            Notes(data, stringsHeight, tunerPlotStyle, Modifier.fillMaxWidth())
            scaleLine()
            Spacer(Modifier.height(tunerPlotStyle.margin))
        }
    }
}

@Composable
fun InstrumentTunerLandscape(
    data: InstrumentTunerData,
    modifier: Modifier = Modifier,
    onInstrumentButtonClicked: () -> Unit = {},
    scaleLine: @Composable () -> Unit = {},
    tunerPlotStyle: TunerPlotStyle = TunerPlotStyle.create()
) {
    // What the pitch is doing on the left, the strings on the right.
    BoxWithConstraints(modifier = modifier) {
        val stringsHeight = 0.6f * maxHeight
        Row(modifier = Modifier.fillMaxSize()) {
            ReadoutOrGraph(data, tunerPlotStyle, Modifier.weight(0.5f).fillMaxHeight())
            Column(
                modifier = Modifier.weight(0.5f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TuningName(
                    data, onInstrumentButtonClicked,
                    Modifier.fillMaxWidth().padding(start = tunerPlotStyle.margin, end = 16.dp, top = 8.dp)
                )
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Notes(data, stringsHeight, tunerPlotStyle, Modifier.fillMaxWidth())
                }
                scaleLine()
                Spacer(Modifier.height(tunerPlotStyle.margin))
            }
        }
    }
}

class TestInstrumentTunerData : InstrumentTunerData {
    override val musicalScale: StateFlow<MusicalScale2> = MutableStateFlow(
        MusicalScale2.createTestEdo12()
    )

    override val notePrintOptions: StateFlow<NotePrintOptions2>
            = MutableStateFlow(NotePrintOptions2())
    override val toleranceInCents: StateFlow<Int>
            = MutableStateFlow(10)

    private val noteNameScale = musicalScale.value.temperament.noteNames(
        musicalScale.value.rootNote
    )

    override val instrument: StateFlow<Instrument> = MutableStateFlow(
        Instrument(
            name = "Test instrument",
            nameResource = null,
            strings = arrayOf(
                noteNameScale.notes[0].copy(octave = 2),
                noteNameScale.notes[1].copy(octave = 3),
                noteNameScale.notes[4].copy(octave = 3),
                noteNameScale.notes[2].copy(octave = 3),
                noteNameScale.notes[4].copy(octave = 3),
                noteNameScale.notes[3].copy(octave = 4),
                noteNameScale.notes[5].copy(octave = 4),
                noteNameScale.notes[7].copy(octave = 4),
                noteNameScale.notes[4].copy(octave = 3),
                noteNameScale.notes[9].copy(octave = 4),
                noteNameScale.notes[11].copy(octave = 5),
                noteNameScale.notes[6].copy(octave = 5),
                noteNameScale.notes[4].copy(octave = 6),
                noteNameScale.notes[5].copy(octave = 7),
                noteNameScale.notes[3].copy(octave = 8),
            ),
            icon = InstrumentIcon.piano,
            stableId = 1L,
            isChromatic = false
        )
    )

    override var strings by mutableStateOf(
        instrument.value.strings.mapIndexed { index, note ->
            StringWithInfo(note, index) //, musicalScale.value.getNoteIndex(note))
        }.toPersistentList()
    )
    override var selectedNoteKey by mutableStateOf<Int?>(null)

    override val stringsState: StringsState = StringsState(0)

    override fun onStringClicked(key: Int, note: MusicalNote) {
        selectedNoteKey = key
    }

    override var pitchHistoryState: PitchHistoryState = PitchHistoryState(
        5
    ).apply {
        addFrequency(442f)
        addFrequency(441f)
        addFrequency(450f)
        addFrequency(442f)
        addFrequency(440f)
        addFrequency(445f)
        addFrequency(438f)
        addFrequency(437f)
        addFrequency(435f)
    }

    override val pitchHistoryGestureBasedViewPort: GestureBasedViewPort
            = GestureBasedViewPort()
    override var tuningState: TuningState
            by mutableStateOf(TuningState.TooLow)
    override val shownCents: Int? = -12
    override val showPitchGraph: StateFlow<Boolean> = MutableStateFlow(false)
    override fun toggleReadoutAndGraph() {}
    override var targetNote: MusicalNote
            by mutableStateOf(musicalScale.value.referenceNote)
    override val targetNoteForLockButton get() = targetNote

    override fun onClearFixedTargetClicked() {
        selectedNoteKey = null
    }

    override fun startTuner() {}
    override fun stopTuner() {}
}

@Preview(widthDp = 300, heightDp = 600, showBackground = true)
@Composable
private fun InstrumentTunerPreview() {
    TunerTheme {
        Surface {
            val data = remember { TestInstrumentTunerData() }
            InstrumentTunerPortrait(data = data)
        }
    }
}

@Preview(widthDp = 600, heightDp = 300, showBackground = true)
@Composable
private fun ScientificTunerLandscapePreview() {
    TunerTheme {
        Surface {
            val data = remember { TestInstrumentTunerData() }
            InstrumentTunerLandscape(data = data)
        }
    }
}
