package com.wanderwildwood.onsa.ui.tuning

import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.ui.instruments.StringWithInfo

/**
 * Which strings carry the "tuned" tick after [reading] has been shown: a string keeps the tick
 * its last reading earned, gains it when that reading is in tune, and loses it when it is not.
 * A reading with nothing heard changes nothing.
 *
 * The string is the one picked by hand ([selectedKey]), or else the only one with the note
 * aimed at; where two strings share a note (a twelve-string's pairs) and none is picked, the
 * tuner cannot know which was played, and no tick moves.
 *
 * The idea of marking the strings that are done is from Slow Pixels' Tuner for the Light Phone
 * (MIT, 2026); none of its code is used.
 */
fun tunedAfter(
    tuned: Set<Int>,
    reading: ShownReading,
    selectedKey: Int?,
    strings: List<StringWithInfo>?
): Set<Int> {
    if (strings == null || reading.cents == null) return tuned
    val key = if (selectedKey != null) {
        strings.find { it.key == selectedKey }?.key
    } else {
        strings.filter { it.note == reading.targetNote }.singleOrNull()?.key
    } ?: return tuned
    return when (reading.tuningState) {
        TuningState.InTune -> tuned + key
        TuningState.Unknown -> tuned
        else -> tuned - key
    }
}
