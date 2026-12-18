package com.wanderwildwood.onsa.notedetection

import kotlin.math.log10

/**
 * The level of the room itself, so a hum or a fan is not taken for a note.
 *
 * The tuner's own gate is a fixed level (the Sensitivity setting), and at its default a quiet
 * room passes it: on a Kompakt on 18 Dec 2026, with nothing playing, a 52 to 59 Hz hum at about
 * -65 dBFS was named as a note and the list of notes jumped about. This keeps a floor that
 * follows a quieter room down quickly and climbs only slowly, and a sound is heard when it
 * stands [MARGIN_DB] above it. A plucked note dies away, so the floor never reaches it; a note
 * held without a break would take about a minute to be taken for the room.
 *
 * It must be fed the energy of the whole frame, not of the harmonics found in it: in that
 * quiet room the whole stayed within about 8 dB, while the harmonics' part leapt by 20 dB
 * each time the detector settled on the hum.
 *
 * The idea of a floor that follows the room is from Slow Pixels' Tuner for the Light Phone
 * (MIT, 2026); this is written for this tuner's own gate, none of its code is used.
 */
class RoomFloor(
    private val marginDb: Float = MARGIN_DB,
    private val risePerSecondDb: Float = RISE_DB_PER_SECOND,
    private val fallPerSecondDb: Float = FALL_DB_PER_SECOND,
    private val settleSeconds: Float = SETTLE_SECONDS
) {
    private var floorDb = Float.NaN
    private var firstSeconds = 0f
    private var lastSeconds = 0f
    private var lastAnswer = false

    /** The floor now, in dB of energy; NaN before the first sound. */
    val floor: Float get() = floorDb

    /**
     * True if a frame of this [energy] (1 is a full-scale sine's square), heard at [seconds] on
     * the tuner's clock, stands clear of the room. Asked twice about one moment, it answers the
     * same and counts it once. A frame of nothing at all (the zeros before the mic delivers) is
     * no sound and no room: it is not heard and the floor does not move.
     */
    fun hears(energy: Float, seconds: Float): Boolean {
        if (!(energy > LEAST_ENERGY)) return false
        val db = 10f * log10(energy)
        if (floorDb.isNaN()) {
            floorDb = db
            firstSeconds = seconds
            lastSeconds = seconds
            lastAnswer = false
            return false
        }
        if (seconds <= lastSeconds) return lastAnswer
        val passed = seconds - lastSeconds
        lastSeconds = seconds
        floorDb = if (db < floorDb)
            maxOf(db, floorDb - fallPerSecondDb * passed)
        else
            minOf(db, floorDb + risePerSecondDb * passed)
        // While it settles nothing is heard: the first instants of a hum would otherwise read
        // as a note.
        lastAnswer = seconds - firstSeconds >= settleSeconds && db >= floorDb + marginDb
        return lastAnswer
    }

    companion object {
        /** How far over the room a sound must stand. A quiet room's own level wanders by about
         * 8 dB from one second to the next; a note beside the phone stands 25 dB or more over it. */
        const val MARGIN_DB = 12f
        const val RISE_DB_PER_SECOND = 0.5f
        /** Not at once: one hollow frame must not drop the floor under the room. */
        const val FALL_DB_PER_SECOND = 20f
        const val SETTLE_SECONDS = 0.4f
        /** Under this (-100 dB) a frame is digital silence; no microphone is that quiet. */
        private const val LEAST_ENERGY = 1e-10f
    }
}
