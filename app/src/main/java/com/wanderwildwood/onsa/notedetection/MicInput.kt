package com.wanderwildwood.onsa.notedetection

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import com.wanderwildwood.onsa.BuildConfig
import kotlinx.coroutines.delay
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Where the tuner's sound comes from.
 *
 * A phone's ordinary mic source may pass through the maker's voice tuning (a high-pass, noise
 * suppression, automatic gain), none of which helps a tuner and some of which thins a low
 * string; the raw source skips it. The idea is from Slow Pixels' Tuner for the Light Phone III
 * (MIT).
 *
 * The raw source is NOT used. Measured on a Kompakt on 18 Dec 2026, the phone sounding its
 * own note at half volume and listening: both sources read every note to the hundredth of a
 * hertz (E2, D3, G3, E4), and the raw one was only quieter, the more so the lower the note
 * (E4 -33 against -21 dBFS, D3 -41 against -21; a quiet room -80 against -65). The tuner
 * drops anything under a fixed level (the Sensitivity setting), so raw would make it harder
 * of hearing for nothing gained. A release build opens the ordinary mic exactly as before; a
 * debug build opens the raw one only when asked ([SOURCE_NAME]), for the next phone.
 *
 * A debug build can also be fed a file in place of the mic, for an emulator, which has none
 * worth the name: raw mono 16-bit little-endian sound at the tuner's sample rate, in the
 * app's own files folder as [FEED_NAME]. It plays once at its real pace and is silence after.
 * A release build never looks for it.
 */
object MicInput {
    const val FEED_NAME = "test-feed.pcm"

    /** In a debug build, a file of this name holding "raw" asks for the raw source first, to compare the two. */
    const val SOURCE_NAME = "mic-source"

    /**
     * In a debug build, a file of this name keeps the mic open while the phone sounds a note,
     * so one phone can check its own tone and compare its two mic sources on a played note.
     */
    const val LISTEN_TO_TONE_NAME = "tone-keeps-mic"

    /** True in a debug build where a file called [name] sits in the app's files folder. */
    fun debugFlag(name: String): Boolean {
        if (!BuildConfig.DEBUG) return false
        return try { filesDir?.let { File(it, name).isFile } ?: false } catch (_: Exception) { false }
    }

    @Volatile private var lastHeardLog = 0L

    /** A debug build's log of the pitch the tuner settled on, at most twice a second. */
    fun logHeard(hz: Float) {
        if (!BuildConfig.DEBUG) return
        val now = System.nanoTime()
        if (now - lastHeardLog < 500_000_000L) return
        lastHeardLog = now
        Log.i(TAG, "heard=%.2f Hz".format(hz))
    }

    private val frames = ArrayList<String>()

    /** A debug build's log of every analysed frame: its energy in dB, its noise, the
     * share of its energy in the harmonics, its pitch, and the room floor; one line a second. */
    fun logFrame(energy: Float, noise: Float, harmonicShare: Float, hz: Float, floorDb: Float) {
        if (!BuildConfig.DEBUG) return
        synchronized(frames) {
            frames.add("%.0f/%.2f/%.2f/%.0f/%.0f".format(
                10f * kotlin.math.log10(energy.coerceAtLeast(1e-12f)), noise, harmonicShare, hz, floorDb))
            if (frames.size >= 10) {
                Log.i(TAG, "frames dB/noise/share/Hz/floor " + frames.joinToString(" "))
                frames.clear()
            }
        }
    }

    /** A debug build's log of the note the phone starts to sound. */
    fun logTone(hz: Float) {
        if (BuildConfig.DEBUG) Log.i(TAG, "tone=%.2f Hz".format(hz))
    }

    /** The app's files folder; set once at start, and only read in a debug build. */
    @Volatile var filesDir: File? = null

    /** The sources to try, best first. */
    internal fun sources(sdk: Int = Build.VERSION.SDK_INT, raw: Boolean = rawAskedFor()): List<Int> =
        if (sdk >= Build.VERSION_CODES.N && raw)
            listOf(MediaRecorder.AudioSource.UNPROCESSED, MediaRecorder.AudioSource.MIC)
        else
            listOf(MediaRecorder.AudioSource.MIC)

    private fun rawAskedFor(): Boolean {
        if (!BuildConfig.DEBUG) return false
        val file = filesDir?.let { File(it, SOURCE_NAME) } ?: return false
        return try { file.isFile && file.readText().trim() == "raw" } catch (_: Exception) { false }
    }

    /**
     * Opens the first source that initializes. The last one is returned as it is, working or
     * not, so the caller's own check on its state is what reports a mic that cannot be had.
     */
    @SuppressLint("MissingPermission")
    fun open(sampleRate: Int, bufferSize: Int): AudioRecord {
        val sources = sources()
        for ((i, source) in sources.withIndex()) {
            val record = try {
                AudioRecord(
                    source, sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize
                )
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: UnsupportedOperationException) {
                null
            }
            val last = i == sources.lastIndex
            if (record != null && (record.state == AudioRecord.STATE_INITIALIZED || last)) {
                if (BuildConfig.DEBUG) Log.i(TAG, "source=${name(source)} state=${record.state}")
                return record
            }
            record?.release()
        }
        // Only reached if the ordinary source threw: let it throw, as it did before.
        return AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, bufferSize
        )
    }

    private fun name(source: Int) = if (source == MediaRecorder.AudioSource.MIC) "mic" else "unprocessed"

    /** The debug feed, if this is a debug build and the file is there. */
    fun openFeed(sampleRate: Int): PcmFeed? {
        if (!BuildConfig.DEBUG) return null
        val file = filesDir?.let { File(it, FEED_NAME) } ?: return null
        if (!file.isFile) return null
        Log.i(TAG, "source=feed ${file.length()} bytes")
        return try { PcmFeed(BufferedInputStream(file.inputStream()), sampleRate) } catch (_: Exception) { null }
    }

    const val TAG = "TunerMic"
}

/** Raw 16-bit little-endian mono sound read at the pace it would have been heard. */
class PcmFeed(private val stream: InputStream, private val sampleRate: Int) {
    private var bytes = ByteArray(0)
    private var ended = false

    /** Fills [into] and returns how many samples that is: silence once the sound has run out. */
    fun fill(into: ShortArray): Int {
        if (bytes.size < into.size * 2) bytes = ByteArray(into.size * 2)
        var got = 0
        while (!ended && got < into.size * 2) {
            val n = stream.read(bytes, got, into.size * 2 - got)
            if (n < 0) ended = true else got += n
        }
        val whole = got / 2
        for (i in 0 until whole)
            into[i] = ((bytes[2 * i].toInt() and 0xff) or (bytes[2 * i + 1].toInt() shl 8)).toShort()
        for (i in whole until into.size) into[i] = 0
        return into.size
    }

    /** [fill], then a wait as long as the sound it gave lasts. */
    suspend fun read(into: ShortArray): Int {
        val n = fill(into)
        try {
            delay((1000L * n / sampleRate))
        } catch (e: kotlinx.coroutines.CancellationException) {
            // The tuner stopped while waiting: nothing after this would close the file.
            close()
            throw e
        }
        return n
    }

    fun close() { try { stream.close() } catch (_: Exception) { } }
}

/** A debug build's running account of how loud the input is, one line a second in the log. */
class LevelLog(private val sampleRate: Int) {
    private var sum = 0.0
    private var count = 0

    fun add(data: ShortArray, n: Int) {
        if (!BuildConfig.DEBUG) return
        for (i in 0 until n) { val v = data[i] / 32768.0; sum += v * v }
        count += n
        if (count >= sampleRate) {
            Log.i(MicInput.TAG, "level=%.1f dBFS".format(dbfs(sum, count)))
            sum = 0.0
            count = 0
        }
    }

    companion object {
        /** Root mean square against full scale, in decibels; -120 for silence. */
        fun dbfs(sumOfSquares: Double, count: Int): Double =
            if (count == 0 || sumOfSquares <= 0.0) -120.0 else (20 * log10(sqrt(sumOfSquares / count))).coerceAtLeast(-120.0)
    }
}
