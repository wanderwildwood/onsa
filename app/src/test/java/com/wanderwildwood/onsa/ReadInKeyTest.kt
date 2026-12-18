package com.wanderwildwood.onsa

import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.notenames.BaseNote
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.notenames.NoteModifier
import com.wanderwildwood.onsa.notenames.ReadInKey
import com.wanderwildwood.onsa.notenames.writtenNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A transposing instrument's written note for what the tuner hears. */
class ReadInKeyTest {
    private val scale = MusicalScale2.createTestEdo12()
    private fun note(base: BaseNote, octave: Int) = scale.getNote(scale.getNoteIndex2(MusicalNote(base, NoteModifier.None, octave)))

    @Test
    fun concertPitchChangesNothing() {
        assertNull(scale.writtenNote(note(BaseNote.A, 4), ReadInKey.C))
    }

    @Test
    fun aClarinetsWrittenCSoundsBFlat() {
        // B flat 3 is two semitones under C4.
        val bFlat3 = scale.getNote(scale.getNoteIndex2(note(BaseNote.C, 4)) - 2)
        assertEquals(note(BaseNote.C, 4), scale.writtenNote(bFlat3, ReadInKey.B_FLAT))
    }

    @Test
    fun anAltoSaxAndAHorn() {
        // Concert E flat 4 reads as C5 on an alto sax; concert F3 as C4 on a horn.
        val eFlat4 = scale.getNote(scale.getNoteIndex2(note(BaseNote.E, 4)) - 1)
        assertEquals(note(BaseNote.C, 5), scale.writtenNote(eFlat4, ReadInKey.E_FLAT))
        assertEquals(note(BaseNote.C, 4), scale.writtenNote(note(BaseNote.F, 3), ReadInKey.F))
    }

    @Test
    fun theTopOfTheScaleHasNoWrittenNote() {
        val top = scale.getNote(scale.noteIndexEnd - 1)
        assertNull(scale.writtenNote(top, ReadInKey.B_FLAT))
    }

    @Test
    fun aSavedNumberNobodyKnowsIsConcertPitch() {
        assertEquals(ReadInKey.C, ReadInKey.of(5))
        assertEquals(ReadInKey.E_FLAT, ReadInKey.of(9))
    }
}
