package com.wanderwildwood.onsa.ui.tuning

import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.notenames.MusicalNote

/**
 * When the bell rings: once, when a note has been in tune for [SETTLED] looks in a row (they
 * come twice a second), so a string swept past its note on the way up does not ring. It rings
 * again only after another note has been played or this one has been heard out of tune; a
 * string that dies away and is plucked again, still in tune, says nothing.
 */
class ChimeGate {
    private var note: MusicalNote? = null
    private var inTune = 0
    private var rung = false

    /** Gives one look at the tuner; true when the bell should ring now. */
    fun offer(reading: ShownReading): Boolean {
        if (reading.tuningState == TuningState.Unknown) {
            inTune = 0
            return false
        }
        if (reading.targetNote != note) {
            note = reading.targetNote
            inTune = 0
            rung = false
        }
        if (reading.tuningState != TuningState.InTune) {
            inTune = 0
            rung = false
            return false
        }
        inTune++
        if (rung || inTune < SETTLED) return false
        rung = true
        return true
    }

    companion object {
        const val SETTLED = 2
    }
}
