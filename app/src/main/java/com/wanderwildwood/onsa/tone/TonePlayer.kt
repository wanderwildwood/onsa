package com.wanderwildwood.onsa.tone

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import android.util.Log

/**
 * Plays a [ToneSynth], or a [BellSynth], through the speaker until it is stopped or [MOST_MS] has gone by.
 *
 * One thread writes the sound a chunk at a time, the way the metronome's does. Each start is
 * a run of its own: stopping, or starting another note, ends the run before it, which fades
 * out and lets go of its track by itself.
 */
class TonePlayer {
    private class Run { @Volatile var live = true }

    @Volatile private var run: Run? = null

    val playing get() = run?.live == true

    /** Starts a held note at [hz], ending whatever was sounding. [onEnded] is called from the audio thread when this run is over. */
    fun start(hz: Float, onEnded: () -> Unit = {}) = start(ToneSynth(RATE, hz), onEnded)

    /** Starts [sound] the same way. */
    fun start(sound: ToneSource, onEnded: () -> Unit) {
        stop()
        val mine = Run()
        run = mine
        Thread({
            try {
                play(mine, sound)
            } catch (e: Exception) {
                // No speaker to be had: the tone is silent, and the tuner comes back as if it had ended.
                Log.w("Tone", "the tone could not be played", e)
            } finally {
                mine.live = false
                onEnded()
            }
        }, "tone").start()
    }

    fun stop() {
        run?.live = false
        run = null
    }

    private fun play(mine: Run, synth: ToneSource) {
        val minBytes = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_FLOAT)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBytes, RATE / 10 * 4))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        try {
            val out = FloatArray(CHUNK)
            val until = SystemClock.elapsedRealtime() + MOST_MS
            track.play()
            while (!synth.silent) {
                if (!mine.live || SystemClock.elapsedRealtime() >= until) synth.release()
                synth.fill(out)
                if (track.write(out, 0, CHUNK, AudioTrack.WRITE_BLOCKING) < 0) break
            }
            track.stop()
        } finally {
            track.release()
        }
    }

    companion object {
        const val RATE = 44100

        /** About ten milliseconds, so a stop is heard at once. */
        private const val CHUNK = 441

        /** A forgotten tone stops by itself. */
        const val MOST_MS = 60_000L
    }
}
