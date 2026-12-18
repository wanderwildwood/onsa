package com.wanderwildwood.onsa

import android.media.MediaRecorder
import com.wanderwildwood.onsa.notedetection.LevelLog
import com.wanderwildwood.onsa.notedetection.MicInput
import com.wanderwildwood.onsa.notedetection.PcmFeed
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

/** The raw mic comes first where there is one, and a debug feed reads as the mic would. */
class MicInputTest {
    @Test
    fun theRawMicIsAskedForFirstAndTheOrdinaryOneIsTheFallback() {
        assertEquals(
            listOf(MediaRecorder.AudioSource.UNPROCESSED, MediaRecorder.AudioSource.MIC),
            MicInput.sources(sdk = 31, ordinaryOnly = false)
        )
    }

    @Test
    fun aPhoneFromBeforeTheRawMicExistedAsksOnlyForTheOrdinaryOne() {
        assertEquals(listOf(MediaRecorder.AudioSource.MIC), MicInput.sources(sdk = 23, ordinaryOnly = false))
    }

    @Test
    fun theOrdinaryMicCanBeForcedToCompareTheTwo() {
        assertEquals(listOf(MediaRecorder.AudioSource.MIC), MicInput.sources(sdk = 31, ordinaryOnly = true))
    }

    @Test
    fun aFeedReadsLittleEndianSamplesThenSilence() {
        // 1, -2, 32767, -32768, and half a sample left over.
        val bytes = byteArrayOf(1, 0, -2, -1, -1, 127, 0, -128, 5)
        val feed = PcmFeed(ByteArrayInputStream(bytes), 44100)
        val first = ShortArray(3)
        assertEquals(3, feed.fill(first))
        assertArrayEquals(shortArrayOf(1, -2, 32767), first)
        val second = ShortArray(3)
        assertEquals(3, feed.fill(second))
        assertArrayEquals(shortArrayOf(-32768, 0, 0), second)
        val third = ShortArray(2) { 9 }
        assertEquals(2, feed.fill(third))
        assertArrayEquals(shortArrayOf(0, 0), third)
    }

    @Test
    fun levelsAreInDecibelsBelowFullScale() {
        // A full-scale square wave is 0 dBFS; a tenth of it is -20; nothing is the floor.
        assertEquals(0.0, LevelLog.dbfs(100.0, 100), 1e-9)
        assertEquals(-20.0, LevelLog.dbfs(1.0, 100), 1e-9)
        assertEquals(-120.0, LevelLog.dbfs(0.0, 100), 1e-9)
        assertEquals(-120.0, LevelLog.dbfs(0.0, 0), 1e-9)
    }
}
