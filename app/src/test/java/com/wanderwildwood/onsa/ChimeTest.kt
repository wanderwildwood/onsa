package com.wanderwildwood.onsa

import androidx.compose.ui.unit.dp
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.tone.BellSynth
import com.wanderwildwood.onsa.ui.tuning.ChimeGate
import com.wanderwildwood.onsa.ui.tuning.ShownReading
import com.wanderwildwood.onsa.ui.tuning.circleLayout
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChimeTest {
    private val scale = MusicalScale2.createTestEdo12()
    private val a = scale.referenceNote
    private val b = scale.getNote(scale.getNoteIndex2(a) + 2)
    private fun right(note: com.wanderwildwood.onsa.notenames.MusicalNote = a) = ShownReading(note, TuningState.InTune, 0)
    private val flat = ShownReading(a, TuningState.TooLow, -20)
    private val quiet = ShownReading(a, TuningState.Unknown, null)

    @Test fun ringsOnceWhenANoteSettles() {
        val gate = ChimeGate()
        assertEquals(listOf(false, false, true, false, false),
            listOf(flat, right(), right(), right(), right()).map { gate.offer(it) })
    }

    @Test fun aNoteSweptPastDoesNotRing() {
        val gate = ChimeGate()
        assertFalse(listOf(flat, right(), flat, right(), flat).any { gate.offer(it) })
    }

    @Test fun pluckedAgainStillInTuneSaysNothing() {
        val gate = ChimeGate()
        gate.offer(right()); assertTrue(gate.offer(right()))
        assertFalse(listOf(quiet, quiet, right(), right(), right()).any { gate.offer(it) })
    }

    @Test fun ringsAgainAfterItWentOutOrForAnotherNote() {
        val gate = ChimeGate()
        gate.offer(right()); gate.offer(right())
        assertEquals(listOf(false, false, true), listOf(flat, right(), right()).map { gate.offer(it) })
        assertEquals(listOf(false, true), listOf(right(b), right(b)).map { gate.offer(it) })
    }

    private fun ring(bell: BellSynth, rate: Int = 44100): FloatArray {
        val out = ArrayList<Float>(); val chunk = FloatArray(441)
        while (!bell.silent) { bell.fill(chunk); out.addAll(chunk.toList()); check(out.size < rate * 3) }
        return out.toFloatArray()
    }

    @Test fun theBellEndsByItselfWithoutAClick() {
        for (hz in listOf(30f, 82.41f, 440f, 4000f)) {
            val s = ring(BellSynth(44100, hz))
            assertEquals(1.3f, s.size / 44100f, 0.05f)
            assertTrue(s.all { abs(it) <= BellSynth.LEVEL })
            assertTrue("it can be heard at $hz", s.maxOf { abs(it) } > 0.15f)
            assertTrue(abs(s.first()) < 0.01f && abs(s.last()) < 0.01f)
            assertTrue("no jumps at $hz", s.toList().zipWithNext().all { (x, y) -> abs(x - y) < 0.35f })
        }
    }

    @Test fun lettingGoEndsItSoon() {
        val bell = BellSynth(44100, 440f); val chunk = FloatArray(4410)
        bell.fill(chunk); bell.release(); bell.fill(chunk)
        assertTrue(bell.silent)
    }

    @Test fun aLowStringRingsInItsOwnNoteOctavesUp() {
        for (hz in listOf(30.87f, 41.2f, 82.41f, 110f, 146.83f, 329.63f, 440f)) {
            val rung = BellSynth(44100, hz).hz
            assertTrue(rung >= BellSynth.LOWEST_HZ)
            val octaves = ln(rung / hz) / ln(2f)
            assertEquals(octaves.roundToInt().toFloat(), octaves, 0.0005f)
        }
    }

    @Test fun circlesFitOrGiveWay() {
        val guitar = circleLayout(6, 336.dp, 240.dp)!!
        assertEquals(1, guitar.rows)
        val twelve = circleLayout(12, 336.dp, 240.dp)!!
        assertEquals(2 to 6, twelve.rows to twelve.perRow)
        for (n in 1..60) for (w in listOf(240, 300, 336, 380, 600)) circleLayout(n, w.dp, 240.dp)?.let {
            assertTrue(it.size >= 40.dp)
            assertTrue(it.rows * it.perRow >= n)
            assertTrue(it.size * it.perRow + 8.dp * (it.perRow - 1) <= w.dp + 0.1.dp)
            assertTrue((it.size + 18.dp) * it.rows <= 240.5.dp)
        }
        assertNull(circleLayout(0, 336.dp, 240.dp))
        assertNull("a piano is a list", circleLayout(88, 336.dp, 240.dp))
        assertNotNull(circleLayout(4, 200.dp, 100.dp))
    }
}
