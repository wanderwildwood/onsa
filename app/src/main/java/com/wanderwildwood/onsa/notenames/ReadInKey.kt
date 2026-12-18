package com.wanderwildwood.onsa.notenames

import androidx.annotation.StringRes
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.musicalscale.MusicalScale2

/**
 * The key a transposing instrument reads in. A clarinet's written C sounds a B flat, so its
 * player wants the tuner to say C when it hears B flat: the written note is [semitones] above
 * the sounding one. Only the chromatic tuner's big readout follows it, with the sounding note
 * printed underneath; strings, the note list and the graph stay at sounding pitch.
 *
 * The idea, and the four keys, are from Slow Pixels' Tuner for the Light Phone III (MIT).
 *
 * Saved by [semitones], so the constants may be renamed but their numbers never change.
 */
enum class ReadInKey(val semitones: Int, @StringRes val nameResource: Int, @StringRes val choiceResource: Int) {
    C(0, R.string.key_c, R.string.key_c_choice),
    B_FLAT(2, R.string.key_b_flat, R.string.key_b_flat_choice),
    E_FLAT(9, R.string.key_e_flat, R.string.key_e_flat_choice),
    F(7, R.string.key_f, R.string.key_f_choice);

    companion object {
        fun of(semitones: Int) = entries.firstOrNull { it.semitones == semitones } ?: C
    }
}

/**
 * [sounding] as a player in [key] reads it, or null where there is nothing to change: concert
 * pitch, a scale that does not have twelve notes to the octave (a semitone means nothing
 * there), or a note whose written one falls off the end of the scale.
 */
fun MusicalScale2.writtenNote(sounding: MusicalNote, key: ReadInKey): MusicalNote? {
    if (key.semitones == 0 || numberOfNotesPerOctave != 12) return null
    val index = getNoteIndex2(sounding)
    if (index == Int.MAX_VALUE) return null
    val written = index + key.semitones
    if (written < noteIndexBegin || written >= noteIndexEnd) return null
    return getNote(written)
}
