package com.wanderwildwood.onsa.tone

import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/** A sound made as it plays, until it has faded out. */
interface ToneSource {
    /** True once there is nothing more to hear. */
    val silent: Boolean
    fun release()
    fun fill(out: FloatArray, n: Int = out.size)
}

/**
 * A steady note to tune against by ear, made from nothing: no sound files.
 *
 * A phone's speaker gives almost nothing below a few hundred hertz, so a pure low E would be
 * a faint hum. The ear takes a note's pitch from the spacing of its overtones as readily as
 * from its fundamental, so a low note is given more of them and a high one fewer; none goes
 * above [TOP_HZ]. It swells in over a few milliseconds and fades the same way when
 * [release]d, since a tone that starts or stops dead clicks.
 *
 * The idea of a held tone, and of a brighter one for low notes, is from Slow Pixels' Tuner
 * for the Light Phone III (MIT); the sound here is this app's own.
 *
 * Plain arithmetic with no Android in it.
 */
class ToneSynth(private val rate: Int, val hz: Float) : ToneSource {
    /** How much of each overtone, the fundamental first. */
    val partials: FloatArray = partialsFor(hz)
    private val scale = LEVEL / partials.sum()
    private val step = 2.0 * PI * hz / rate
    private var phase = 0.0
    private var gain = 0f
    private var releasing = false
    private val ramp = 1f / (RAMP_SECONDS * rate)

    /** True once a [release] has faded all the way out. */
    override var silent = false
        private set

    /** Fades out from the next sample on. */
    override fun release() { releasing = true }

    /** Writes the next [n] samples into [out], each from -1 to 1. */
    override fun fill(out: FloatArray, n: Int) {
        for (i in 0 until n) {
            if (releasing) {
                gain -= ramp
                if (gain <= 0f) { gain = 0f; silent = true }
            } else if (gain < 1f) {
                gain = min(1f, gain + ramp)
            }
            var v = 0.0
            for (k in partials.indices) v += partials[k] * sin(phase * (k + 1))
            out[i] = (v * scale * gain).toFloat()
            phase += step
            if (phase > 2.0 * PI) phase -= 2.0 * PI
        }
    }

    companion object {
        /** The loudest a sample gets, short of full scale. */
        const val LEVEL = 0.6f

        /** No overtone is made above this: past it a small speaker only buzzes. */
        const val TOP_HZ = 5000f

        const val MOST_PARTIALS = 8

        private const val RAMP_SECONDS = 0.02f

        /** A low note gets many overtones, each a little quieter than the last; a high one is nearly pure. */
        fun partialsFor(hz: Float): FloatArray {
            val fit = (TOP_HZ / hz).toInt().coerceIn(1, MOST_PARTIALS)
            // Below about 330 Hz (a guitar's top string) the overtones carry the note.
            val wanted = when {
                hz < 110f -> MOST_PARTIALS
                hz < 330f -> 6
                hz < 660f -> 3
                else -> 2
            }
            val count = min(fit, wanted)
            return FloatArray(count) { k -> 1f / (k + 1) }
        }
    }
}
