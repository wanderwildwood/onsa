package com.wanderwildwood.onsa

import com.wanderwildwood.onsa.tone.ToneSynth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The note to tune against is the pitch asked for, never clips, and starts and stops without a click. */
class ToneSynthTest {
    private val rate = 44100

    /** The pitch of a second of steady tone, from how often it repeats (the best lag near the period). */
    private fun pitchOf(hz: Float): Double {
        val synth = ToneSynth(rate, hz)
        val x = FloatArray(rate * 2)
        synth.fill(x)
        val from = rate / 2 // past the swell
        val n = rate
        val guess = rate / hz.toDouble()
        // Many periods on, so a small error in the period shows.
        val periods = (n / 2 / guess).toInt()
        var best = Double.NEGATIVE_INFINITY
        var at = 0.0
        var lag = guess * periods - 3.0
        while (lag <= guess * periods + 3.0) {
            var sum = 0.0
            for (i in 0 until n / 2) {
                val j = from + i + lag
                val j0 = j.toInt()
                val frac = j - j0
                sum += x[from + i] * (x[j0] * (1 - frac) + x[j0 + 1] * frac)
            }
            if (sum > best) { best = sum; at = lag }
            lag += 0.01
        }
        return rate / (at / periods)
    }

    @Test
    fun theToneIsThePitchAskedFor() {
        for (hz in floatArrayOf(41.2f, 82.41f, 110f, 329.63f, 440f, 1318.5f)) {
            val cents = 1200 * Math.log(pitchOf(hz) / hz) / Math.log(2.0)
            assertEquals("$hz Hz", 0.0, cents, 1.0)
        }
    }

    @Test
    fun itNeverClipsAndIsLoudEnoughToHear() {
        for (hz in floatArrayOf(30.87f, 82.41f, 440f, 2093f, 4186f)) {
            val x = FloatArray(rate)
            ToneSynth(rate, hz).fill(x)
            val peak = x.maxOf { abs(it) }
            assertTrue("$hz Hz peaks at $peak", peak <= ToneSynth.LEVEL + 1e-4f)
            assertTrue("$hz Hz peaks at $peak", peak > 0.2f)
        }
    }

    @Test
    fun aLowNoteGetsOvertonesAndAHighOneIsNearlyPure() {
        assertEquals(ToneSynth.MOST_PARTIALS, ToneSynth.partialsFor(82.41f).size)
        assertEquals(6, ToneSynth.partialsFor(196f).size)
        assertEquals(2, ToneSynth.partialsFor(1318.5f).size)
        // Nothing above the top: 4186 Hz has room for its fundamental only.
        assertEquals(1, ToneSynth.partialsFor(4186f).size)
        for (hz in floatArrayOf(30f, 100f, 400f, 900f, 3000f))
            assertTrue(hz * ToneSynth.partialsFor(hz).size <= ToneSynth.TOP_HZ || ToneSynth.partialsFor(hz).size == 1)
    }

    @Test
    fun itSwellsInAndFadesOutWithoutAJump() {
        val synth = ToneSynth(rate, 440f)
        val x = FloatArray(rate / 10)
        synth.fill(x)
        assertEquals(0f, x[0], 1e-3f)
        // No step between neighbours bigger than the steepest a full-level tone can make.
        fun steepest(a: FloatArray) = (1 until a.size).maxOf { abs(a[it] - a[it - 1]) }
        val steady = steepest(x)
        assertFalse(synth.silent)
        synth.release()
        val tail = FloatArray(rate / 10)
        synth.fill(tail)
        assertTrue(synth.silent)
        assertEquals(0f, tail.last(), 0f)
        assertTrue(steepest(tail) <= steady * 1.05f)
        assertTrue(abs(tail[0] - x.last()) <= steady * 1.05f)
    }
}
