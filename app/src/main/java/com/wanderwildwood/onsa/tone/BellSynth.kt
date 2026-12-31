package com.wanderwildwood.onsa.tone

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * A soft bell in a string's own note, for when it comes in tune: struck once, and gone by itself
 * in a little over a second.
 *
 * A phone's speaker gives almost nothing of a low string, and a bell has few overtones to carry
 * it, so a note below [LOWEST_HZ] rings an octave or more up, where it is the same note. Every
 * overtone is a whole multiple, unlike a real bell's: a stretched one would sound out of tune at
 * just the moment that says it is not.
 *
 * A chime at the moment a string is right is an idea from Slow Pixels' Tuner for the Light Phone
 * III (MIT); the sound here is this app's own.
 *
 * Plain arithmetic with no Android in it.
 */
class BellSynth(private val rate: Int, hz: Float) : ToneSource {
    /** What is rung: [hz], or an octave of it that the speaker can give. */
    val hz: Float = ringing(hz)
    private val step = 2.0 * PI * this.hz / rate
    private val count = PARTIALS.indices.count { this.hz * (it + 1) <= ToneSynth.TOP_HZ }.coerceAtLeast(1)
    private val scale = LEVEL / PARTIALS.take(count).sum()
    private val length = (SECONDS * rate).toInt()
    private val fade = (FADE_SECONDS * rate).toInt()
    private var releasedAt = Int.MAX_VALUE
    private var at = 0

    override val silent get() = at >= length || at >= releasedAt.toLong() + fade

    override fun release() { if (releasedAt == Int.MAX_VALUE) releasedAt = at }

    override fun fill(out: FloatArray, n: Int) {
        for (i in 0 until n) {
            if (silent) { out[i] = 0f; continue }
            val t = at.toDouble() / rate
            var v = 0.0
            for (k in 0 until count) v += PARTIALS[k] * exp(-t * DECAY * (1 + 0.8 * k)) * sin(step * (k + 1) * at)
            val attack = min(1.0, t / ATTACK_SECONDS)
            val left = min(length - at, if (releasedAt == Int.MAX_VALUE) Int.MAX_VALUE else releasedAt + fade - at)
            val end = min(1.0, left.toDouble() / fade)
            out[i] = (v * scale * attack * end).toFloat()
            at++
        }
    }

    companion object {
        /** Softer than the held note: it is heard over nothing, right beside the player. */
        const val LEVEL = 0.4f
        const val SECONDS = 1.3f

        /** About the guitar's top string; a small speaker is thin below it. */
        const val LOWEST_HZ = 320f

        private val PARTIALS = floatArrayOf(1f, 0.45f, 0.2f, 0.12f)
        private const val DECAY = 3.2
        private const val ATTACK_SECONDS = 0.008
        private const val FADE_SECONDS = 0.05f

        fun ringing(hz: Float): Float {
            var f = hz
            while (f > 0f && f < LOWEST_HZ) f *= 2
            return f
        }
    }
}
