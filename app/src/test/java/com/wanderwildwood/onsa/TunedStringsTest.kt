package com.wanderwildwood.onsa

import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.notenames.BaseNote
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.notenames.NoteModifier
import com.wanderwildwood.onsa.ui.instruments.StringWithInfo
import com.wanderwildwood.onsa.ui.tuning.ShownReading
import com.wanderwildwood.onsa.ui.tuning.tunedAfter
import org.junit.Assert.assertEquals
import org.junit.Test

class TunedStringsTest {
    private val e2 = MusicalNote(BaseNote.E, NoteModifier.None, 2)
    private val a2 = MusicalNote(BaseNote.A, NoteModifier.None, 2)
    private val d3 = MusicalNote(BaseNote.D, NoteModifier.None, 3)
    private val guitar = listOf(StringWithInfo(e2, 0), StringWithInfo(a2, 1), StringWithInfo(d3, 2))
    private val pairs = listOf(StringWithInfo(e2, 0), StringWithInfo(e2, 1), StringWithInfo(a2, 2))

    @Test
    fun aStringInTuneGainsTheTick() {
        assertEquals(setOf(1), tunedAfter(emptySet(), ShownReading(a2, TuningState.InTune, 2), null, guitar))
    }

    @Test
    fun aStringHeardOutOfTuneLosesIt() {
        assertEquals(setOf(0), tunedAfter(setOf(0, 1), ShownReading(a2, TuningState.TooLow, -20), null, guitar))
        assertEquals(setOf(0), tunedAfter(setOf(0, 1), ShownReading(a2, TuningState.TooHigh, 20), null, guitar))
    }

    @Test
    fun silenceChangesNothing() {
        assertEquals(setOf(0, 1), tunedAfter(setOf(0, 1), ShownReading(a2, TuningState.Unknown, null), null, guitar))
        assertEquals(setOf(0, 1), tunedAfter(setOf(0, 1), ShownReading(a2, TuningState.Unknown, -30), null, guitar))
    }

    @Test
    fun thePickedStringIsTheOneMarked() {
        assertEquals(setOf(1), tunedAfter(emptySet(), ShownReading(e2, TuningState.InTune, 0), 1, pairs))
    }

    @Test
    fun twoStringsOnOneNoteAndNonePickedMovesNoTick() {
        assertEquals(emptySet<Int>(), tunedAfter(emptySet(), ShownReading(e2, TuningState.InTune, 0), null, pairs))
        assertEquals(setOf(2), tunedAfter(emptySet(), ShownReading(a2, TuningState.InTune, 0), null, pairs))
    }

    @Test
    fun theChromaticListHasNoTicks() {
        assertEquals(emptySet<Int>(), tunedAfter(emptySet(), ShownReading(a2, TuningState.InTune, 0), null, null))
    }

    @Test
    fun aNoteThatIsNoStringMovesNoTick() {
        val g3 = MusicalNote(BaseNote.G, NoteModifier.None, 3)
        assertEquals(setOf(0), tunedAfter(setOf(0), ShownReading(g3, TuningState.InTune, 0), null, guitar))
    }
}
