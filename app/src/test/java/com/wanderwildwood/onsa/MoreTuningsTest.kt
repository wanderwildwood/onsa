package com.wanderwildwood.onsa

import com.wanderwildwood.onsa.instruments.InstrumentGroup
import com.wanderwildwood.onsa.instruments.TuningFamily
import com.wanderwildwood.onsa.instruments.familiesOf
import com.wanderwildwood.onsa.instruments.instrumentDatabase
import com.wanderwildwood.onsa.instruments.needsLighterStrings
import com.wanderwildwood.onsa.instruments.notesOf
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/** The tunings added on 18 Dec 2026 (MoreTunings.kt). */
class MoreTuningsTest {
    private val scale = MusicalScale2.createTestEdo12()

    private fun hz(name: String) =
        instrumentDatabase.first { it.getNameString(null) == name }.strings.map {
            scale.getNoteFrequency(scale.getNoteIndex2(it))
        }

    /** Equal temperament from a MIDI number, A4 = 440 Hz. */
    private fun midi(n: Int) = 440f * 2f.pow((n - 69) / 12f)

    @Test
    fun everyStringOfEveryBuiltInTuningIsANoteOfTheScale() {
        for (tuning in instrumentDatabase) {
            val name = tuning.getNameString(null)
            tuning.strings.forEachIndexed { i, note ->
                // A selected string is looked up exactly, enharmonics included.
                assertNotEquals("$name string $i: $note", Int.MAX_VALUE, scale.getNoteIndex2(note))
                assertEquals("$name string $i", 1, scale.getMatchingNoteIndices(note).size)
            }
        }
    }

    @Test
    fun flatsAndSharpsLandOnTheRightPitch() {
        // E flat 2 is MIDI 39, F sharp 3 is 54, B0 is 23.
        val notes = notesOf("Eb2 F#3 B0 C4")
        val got = notes.map { scale.getNoteFrequency(scale.getNoteIndex2(it)) }
        listOf(39, 54, 23, 60).forEachIndexed { i, n -> assertEquals(midi(n), got[i], 0.02f) }
    }

    @Test
    fun aFewTuningsByEar() {
        fun check(name: String, vararg midis: Int) =
            midis.forEachIndexed { i, n -> assertEquals("$name string $i", midi(n), hz(name)[i], 0.02f) }
        check("Guitar, drop C", 36, 43, 48, 53, 57, 62)
        check("Guitar, open C minor", 36, 43, 48, 55, 60, 63)
        check("Guitar, Nashville", 52, 57, 62, 67, 59, 64)
        check("Guitar, drop B♭", 34, 41, 46, 51, 55, 60)
        check("Mandolin", 55, 62, 69, 76)
        check("Ukulele, baritone", 50, 55, 59, 64)
        check("6-string bass", 23, 28, 33, 38, 43, 48)
        check("Banjo, tenor", 48, 55, 62, 69)
        check("Lap steel, C6 eight string", 45, 48, 52, 55, 57, 60, 64, 67)
        check("Double bass, solo", 30, 35, 40, 45)
    }

    @Test
    fun nothingThatWasThereMoved() {
        // The last row before these was the guitar's open E, the 27th.
        assertEquals("Guitar, open E", instrumentDatabase[26].getNameString(null))
        assertEquals(-27L, instrumentDatabase[26].stableId)
        assertEquals("Guitar, 1½ steps down", instrumentDatabase[27].getNameString(null))
        instrumentDatabase.forEachIndexed { i, it -> assertEquals(-1L - i, it.stableId) }
        assertEquals(instrumentDatabase.size, instrumentDatabase.map { it.getNameString(null) }.toSet().size)
    }

    @Test
    fun everyGuitarTuningIsInOneFamily() {
        val families = familiesOf(InstrumentGroup.guitar)
        assertEquals(7, families.size)
        val filed = families.flatMap { it.tunings }
        assertEquals("a tuning is filed twice", filed.size, filed.toSet().size)
        val guitars = instrumentDatabase.filter { it.group == InstrumentGroup.guitar }.map { it.getNameString(null) }
        assertEquals(guitars.toSet(), filed.toSet())
        assertEquals(58, guitars.size)
        // Each family finds every one of its names.
        for (family in families) assertEquals(family.name, family.tunings.size, family.tuningsIn().size)
        assertEquals("6-string guitar", TuningFamily.standard_and_lower.tuningsIn().first().getNameString(null))
        assertTrue(familiesOf(InstrumentGroup.banjo).isEmpty())
    }

    @Test
    fun aFamilyKnowsItsOwn() {
        val dadgad = instrumentDatabase.first { it.getNameString(null) == "Guitar, DADGAD" }
        assertTrue(TuningFamily.folk_and_modal.holds(dadgad))
        assertFalse(TuningFamily.drop.holds(dadgad))
        assertFalse(TuningFamily.drop.holds(null))
    }

    @Test
    fun tuningsThatCanSnapAStringSaySo() {
        fun needs(name: String) = instrumentDatabase.first { it.getNameString(null) == name }.needsLighterStrings()
        assertTrue(needs("Guitar, Nashville"))
        assertTrue(needs("Guitar, all fifths"))
        assertTrue(needs("Guitar, new standard"))
        assertTrue(needs("Guitar, Dobro G"))
        assertFalse(needs("6-string guitar"))
        assertFalse(needs("Guitar, open A"))
        assertFalse(needs("Guitar, drop D"))
        assertFalse(needs("Guitar, half-step up"))
        assertFalse(needs("Mandolin"))
    }
}
