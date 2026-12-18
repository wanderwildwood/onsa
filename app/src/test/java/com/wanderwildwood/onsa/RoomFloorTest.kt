package com.wanderwildwood.onsa

import com.wanderwildwood.onsa.notedetection.RoomFloor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class RoomFloorTest {
    private fun energy(db: Float) = 10f.pow(db / 10f)
    private val step = 0.05f

    /** Feeds [seconds] of one level from [from] on; returns how many of the moments were heard. */
    private fun feed(floor: RoomFloor, db: Float, from: Float, seconds: Float): Int {
        var heard = 0
        var t = from
        while (t < from + seconds - 1e-4f) {
            if (floor.hears(energy(db), t)) heard++
            t += step
        }
        return heard
    }

    @Test
    fun aSteadyHumIsNeverHeard() {
        val floor = RoomFloor()
        assertEquals(0, feed(floor, -65f, 0f, 30f))
    }

    @Test
    fun aRoomThatWandersIsNotHeard() {
        val floor = RoomFloor()
        var heard = 0
        for (i in 0 until 600) {
            val db = -66f + listOf(0f, 3f, 8f, 1f, 5f)[i % 5]
            if (floor.hears(energy(db), i * step)) heard++
        }
        assertEquals(0, heard)
    }

    @Test
    fun aNoteOverTheRoomIsHeardAtOnce() {
        val floor = RoomFloor()
        feed(floor, -65f, 0f, 3f)
        assertTrue(floor.hears(energy(-35f), 3f))
    }

    @Test
    fun aNoteHeldForTenSecondsIsStillHeard() {
        val floor = RoomFloor()
        feed(floor, -65f, 0f, 3f)
        assertEquals(200, feed(floor, -30f, 3f, 10f))
    }

    @Test
    fun aNoteHeldWithoutEndBecomesTheRoomOnlyAfterAboutAMinute() {
        val floor = RoomFloor()
        feed(floor, -65f, 0f, 3f)
        feed(floor, -30f, 3f, 40f)
        assertTrue(floor.hears(energy(-30f), 43f))
        feed(floor, -30f, 43.05f, 40f)
        assertFalse(floor.hears(energy(-30f), 83.1f))
    }

    @Test
    fun theFloorFollowsARoomThatGoesQuietWithinTwoSeconds() {
        val floor = RoomFloor()
        feed(floor, -40f, 0f, 5f)
        assertFalse(floor.hears(energy(-45f), 5f))
        feed(floor, -70f, 5.05f, 2f)
        assertTrue(floor.hears(energy(-45f), 7.1f))
    }

    @Test
    fun oneHollowFrameDoesNotDropTheFloorUnderTheRoom() {
        val floor = RoomFloor()
        feed(floor, -60f, 0f, 5f)
        floor.hears(energy(-90f), 5f)
        assertFalse(floor.hears(energy(-55f), 5.05f))
    }

    @Test
    fun nothingIsHeardWhileItSettles() {
        val floor = RoomFloor()
        assertFalse(floor.hears(energy(-65f), 0f))
        assertFalse(floor.hears(energy(-20f), 0.1f))
        assertFalse(floor.hears(energy(-20f), 0.2f))
    }

    @Test
    fun aNoteAlreadySoundingAtTheStartIsHeardOnceTheRoomHasBeenHeard() {
        val floor = RoomFloor()
        feed(floor, -30f, 0f, 2f)
        feed(floor, -65f, 2f, 2f)
        assertTrue(floor.hears(energy(-30f), 4f))
    }

    @Test
    fun askedTwiceAboutOneMomentItAnswersTheSameAndCountsItOnce() {
        val floor = RoomFloor()
        feed(floor, -65f, 0f, 3f)
        val first = floor.hears(energy(-35f), 3f)
        val level = floor.floor
        assertEquals(first, floor.hears(energy(-35f), 3f))
        assertEquals(level, floor.floor, 0f)
    }

    @Test
    fun theZerosBeforeTheMicDeliversAreNeitherSoundNorRoom() {
        val floor = RoomFloor()
        assertEquals(0, (0 until 40).count { floor.hears(0f, it * step) })
        assertTrue(floor.floor.isNaN())
        assertEquals(0, feed(floor, -65f, 2f, 10f))
        assertEquals(-65f, floor.floor, 0.01f)
    }
}
