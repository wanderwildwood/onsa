/*
 * The tunings added on 18 Dec 2026, and the families the guitar's are filed under.
 *
 * The lists follow the tables of Slow Pixels' Tuner for the Light Phone III (MIT, (c) 2026
 * Slow Pixels), which took its notes from Wikipedia's lists of guitar tunings, its pages on
 * new standard, Nashville and slack-key tuning, and Ragajunglism's string-by-string tables.
 *
 * Written by tools/gen_tunings.py from one table, so the names here, the strings in strings.xml and
 * the families cannot drift apart.
 */
package com.wanderwildwood.onsa.instruments

import androidx.annotation.StringRes
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.notenames.BaseNote
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.notenames.NoteModifier

/**
 * Reads "Eb2 Ab2 Db3" into notes. A sharp or flat is spelled as the default scale spells it,
 * sharp first with its flat as the enharmonic, because a selected string is looked up by
 * exact spelling: written plainly as E flat, a string would find no note.
 */
internal fun notesOf(text: String): Array<MusicalNote> = text.split(' ').map { t ->
    val letter = BaseNote.valueOf(t.substring(0, 1))
    val mark = t.getOrNull(1)?.takeIf { it == '#' || it == 'b' }
    val octave = t.substring(if (mark == null) 1 else 2).toInt()
    val letters = listOf(BaseNote.C, BaseNote.D, BaseNote.E, BaseNote.F, BaseNote.G, BaseNote.A, BaseNote.B)
    val at = letters.indexOf(letter)
    when (mark) {
        // No tuning here has a C flat or a B sharp, so the neighbour is always in the same octave.
        '#' -> MusicalNote(letter, NoteModifier.Sharp, octave,
            enharmonicBase = letters[at + 1], enharmonicModifier = NoteModifier.Flat)
        'b' -> MusicalNote(letters[at - 1], NoteModifier.Sharp, octave,
            enharmonicBase = letter, enharmonicModifier = NoteModifier.Flat)
        else -> MusicalNote(letter, NoteModifier.None, octave)
    }
}.toTypedArray()

private fun MutableList<Instrument>.tuning(
    name: String, @StringRes nameResource: Int, notes: String, icon: InstrumentIcon, group: InstrumentGroup
) {
    add(Instrument(
        name = name,
        nameResource = nameResource,
        strings = notesOf(notes),
        icon = icon,
        group = group,
        stableId = -1 - size.toLong()
    ))
}

/** Appended after everything that was there before, so that no existing stable id moves. */
internal fun MutableList<Instrument>.addMoreTunings() {
    tuning("Guitar, 1½ steps down", R.string.tuning_guitar_1_5_steps_down, "C#2 F#2 B2 E3 G#3 C#4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, 2 steps down", R.string.tuning_guitar_2_steps_down, "C2 F2 Bb2 Eb3 G3 C4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, B standard", R.string.tuning_guitar_b_standard, "B1 E2 A2 D3 F#3 B3", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, A standard", R.string.tuning_guitar_a_standard, "A1 D2 G2 C3 E3 A3", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, half-step up", R.string.tuning_guitar_half_step_up, "F2 Bb2 Eb3 Ab3 C4 F4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, double drop D", R.string.tuning_guitar_double_drop_d, "D2 A2 D3 G3 B3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, drop D♭", R.string.tuning_guitar_drop_d_flat, "Db2 Ab2 Db3 Gb3 Bb3 Eb4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, drop C", R.string.tuning_guitar_drop_c, "C2 G2 C3 F3 A3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, drop B", R.string.tuning_guitar_drop_b, "B1 F#2 B2 E3 G#3 C#4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, drop B♭", R.string.tuning_guitar_drop_b_flat, "Bb1 F2 Bb2 Eb3 G3 C4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, drop A", R.string.tuning_guitar_drop_a, "A1 E2 A2 D3 F#3 B3", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open A", R.string.tuning_guitar_open_a, "E2 A2 E3 A3 C#4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open C", R.string.tuning_guitar_open_c, "C2 G2 C3 G3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open F", R.string.tuning_guitar_open_f, "C2 F2 C3 F3 A3 C4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open B", R.string.tuning_guitar_open_b, "B1 F#2 B2 F#3 B3 D#4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Dobro G", R.string.tuning_guitar_dobro_g, "G2 B2 D3 G3 B3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open D minor", R.string.tuning_guitar_open_d_minor, "D2 A2 D3 F3 A3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open E minor", R.string.tuning_guitar_open_e_minor, "E2 B2 E3 G3 B3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open G minor", R.string.tuning_guitar_open_g_minor, "D2 G2 D3 G3 Bb3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open A minor", R.string.tuning_guitar_open_a_minor, "E2 A2 E3 A3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, open C minor", R.string.tuning_guitar_open_c_minor, "C2 G2 C3 G3 C4 Eb4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, DADDAD", R.string.tuning_guitar_daddad, "D2 A2 D3 D3 A3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, DADEAD", R.string.tuning_guitar_dadead, "D2 A2 D3 E3 A3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Gsus4", R.string.tuning_guitar_gsus4, "D2 G2 D3 G3 C4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Csus2", R.string.tuning_guitar_csus2, "C2 G2 C3 G3 C4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Orkney", R.string.tuning_guitar_orkney, "C2 G2 D3 G3 C4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Open Page", R.string.tuning_guitar_open_page, "D2 G2 C3 G3 C4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, lute", R.string.tuning_guitar_lute, "E2 A2 D3 F#3 B3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Taro Patch", R.string.tuning_guitar_taro_patch, "D2 G2 D3 G3 B3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, G Wahine", R.string.tuning_guitar_g_wahine, "D2 G2 D3 F#3 B3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, D Wahine", R.string.tuning_guitar_d_wahine, "D2 A2 D3 F#3 A3 C#4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, C Wahine", R.string.tuning_guitar_c_wahine, "C2 G2 D3 G3 B3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, F Wahine", R.string.tuning_guitar_f_wahine, "C2 F2 C3 G3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, C Mauna Loa", R.string.tuning_guitar_c_mauna_loa, "C2 G2 E3 G3 A3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Old Mauna Loa", R.string.tuning_guitar_old_mauna_loa, "C2 G2 C3 G3 A3 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Atta's C", R.string.tuning_guitar_attas_c, "C2 G2 E3 G3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, C6", R.string.tuning_guitar_c6, "C2 G2 C3 G3 A3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, double slack F", R.string.tuning_guitar_double_slack_f, "C2 F2 C3 E3 A3 C4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Nashville", R.string.tuning_guitar_nashville, "E3 A3 D4 G4 B3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Iris", R.string.tuning_guitar_iris, "B1 D2 D3 D3 D4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Pink Moon", R.string.tuning_guitar_pink_moon, "C2 G2 C3 F3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Bron-Yr-Aur", R.string.tuning_guitar_bron_yr_aur, "C2 A2 C3 G3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, FACGCE", R.string.tuning_guitar_facgce, "F2 A2 C3 G3 C4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Drake's drone", R.string.tuning_guitar_drakes_drone, "B1 E2 B2 E3 B3 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Ostrich E", R.string.tuning_guitar_ostrich_e, "E2 E2 E3 E3 E4 E4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, Ostrich D", R.string.tuning_guitar_ostrich_d, "D2 D2 D3 D3 D4 D4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, all fourths", R.string.tuning_guitar_all_fourths, "E2 A2 D3 G3 C4 F4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, new standard", R.string.tuning_guitar_new_standard, "C2 G2 D3 A3 E4 G4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, all fifths", R.string.tuning_guitar_all_fifths, "C2 G2 D3 A3 E4 B4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Guitar, major thirds", R.string.tuning_guitar_major_thirds, "E2 G#2 C3 E3 G#3 C4", InstrumentIcon.guitar, InstrumentGroup.guitar)
    tuning("Bass, drop D", R.string.tuning_bass_drop_d, "D1 A1 D2 G2", InstrumentIcon.bass, InstrumentGroup.bass)
    tuning("Bass, half-step down", R.string.tuning_bass_half_step_down, "Eb1 Ab1 Db2 Gb2", InstrumentIcon.bass, InstrumentGroup.bass)
    tuning("Bass, whole step down", R.string.tuning_bass_whole_step_down, "D1 G1 C2 F2", InstrumentIcon.bass, InstrumentGroup.bass)
    tuning("6-string bass", R.string.tuning_6_string_bass, "B0 E1 A1 D2 G2 C3", InstrumentIcon.bass, InstrumentGroup.bass)
    tuning("Ukulele, low G", R.string.tuning_ukulele_low_g, "G3 C4 E4 A4", InstrumentIcon.ukulele, InstrumentGroup.ukulele)
    tuning("Ukulele, baritone", R.string.tuning_ukulele_baritone, "D3 G3 B3 E4", InstrumentIcon.ukulele, InstrumentGroup.ukulele)
    tuning("Ukulele, D tuning", R.string.tuning_ukulele_d_tuning, "A4 D4 F#4 B4", InstrumentIcon.ukulele, InstrumentGroup.ukulele)
    tuning("Ukulele, slack key", R.string.tuning_ukulele_slack_key, "G4 C4 E4 G4", InstrumentIcon.ukulele, InstrumentGroup.ukulele)
    tuning("Violin, cross A", R.string.tuning_violin_cross_a, "A3 E4 A4 E5", InstrumentIcon.violin, InstrumentGroup.violin)
    tuning("Violin, cross G", R.string.tuning_violin_cross_g, "G3 D4 G4 D5", InstrumentIcon.violin, InstrumentGroup.violin)
    tuning("Violin, Calico", R.string.tuning_violin_calico, "A3 E4 A4 C#5", InstrumentIcon.violin, InstrumentGroup.violin)
    tuning("Double bass, solo", R.string.tuning_double_bass_solo, "F#1 B1 E2 A2", InstrumentIcon.double_bass, InstrumentGroup.double_bass)
    tuning("Double bass, fifths", R.string.tuning_double_bass_fifths, "C1 G1 D2 A2", InstrumentIcon.double_bass, InstrumentGroup.double_bass)
    tuning("Double bass, five string", R.string.tuning_double_bass_five_string, "B0 E1 A1 D2 G2", InstrumentIcon.double_bass, InstrumentGroup.double_bass)
    tuning("Banjo, tenor", R.string.tuning_banjo_tenor, "C3 G3 D4 A4", InstrumentIcon.banjo, InstrumentGroup.banjo)
    tuning("Banjo, plectrum", R.string.tuning_banjo_plectrum, "C3 G3 B3 D4", InstrumentIcon.banjo, InstrumentGroup.banjo)
    tuning("Mandolin", R.string.tuning_mandolin, "G3 D4 A4 E5", InstrumentIcon.mandolin, InstrumentGroup.mandolin)
    tuning("Mandolin, cross G", R.string.tuning_mandolin_cross_g, "G3 D4 G4 D5", InstrumentIcon.mandolin, InstrumentGroup.mandolin)
    tuning("Mandolin, open G", R.string.tuning_mandolin_open_g, "G3 D4 G4 B4", InstrumentIcon.mandolin, InstrumentGroup.mandolin)
    tuning("Mandolin, mandola", R.string.tuning_mandolin_mandola, "C3 G3 D4 A4", InstrumentIcon.mandolin, InstrumentGroup.mandolin)
    tuning("Mandolin, octave mandolin", R.string.tuning_mandolin_octave_mandolin, "G2 D3 A3 E4", InstrumentIcon.mandolin, InstrumentGroup.mandolin)
    tuning("Lap steel, C6", R.string.tuning_lap_steel_c6, "C3 E3 G3 A3 C4 E4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, open E", R.string.tuning_lap_steel_open_e, "E2 B2 E3 G#3 B3 E4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, open D", R.string.tuning_lap_steel_open_d, "D2 A2 D3 F#3 A3 D4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, open G", R.string.tuning_lap_steel_open_g, "G2 B2 D3 G3 B3 D4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, open A", R.string.tuning_lap_steel_open_a, "A2 C#3 E3 A3 C#4 E4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, A6", R.string.tuning_lap_steel_a6, "C#3 E3 F#3 A3 C#4 E4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
    tuning("Lap steel, C6 eight string", R.string.tuning_lap_steel_c6_eight_string, "A2 C3 E3 G3 A3 C4 E4 G4", InstrumentIcon.lap_steel, InstrumentGroup.lap_steel)
}

/**
 * A shelf of an instrument's tunings. An instrument with dozens of them shows its families on
 * its page, each opening a page of its own, so no list runs to ten screens. Written by name
 * into the route, so the constants are never renamed.
 */
enum class TuningFamily(val group: InstrumentGroup, @StringRes val nameResource: Int, val tunings: List<String>) {
    standard_and_lower(InstrumentGroup.guitar, R.string.tuning_family_standard_and_lower, listOf(
        "6-string guitar",
        "Guitar, half-step down",
        "Guitar, D standard",
        "Guitar, 1½ steps down",
        "Guitar, 2 steps down",
        "Guitar, B standard",
        "Guitar, A standard",
        "Guitar, half-step up",
    )),
    drop(InstrumentGroup.guitar, R.string.tuning_family_drop, listOf(
        "Guitar, drop D",
        "Guitar, double drop D",
        "Guitar, drop D♭",
        "Guitar, drop C",
        "Guitar, drop B",
        "Guitar, drop B♭",
        "Guitar, drop A",
    )),
    open_major(InstrumentGroup.guitar, R.string.tuning_family_open_major, listOf(
        "Guitar, open G",
        "Guitar, open D",
        "Guitar, open E",
        "Guitar, open A",
        "Guitar, open C",
        "Guitar, open F",
        "Guitar, open B",
        "Guitar, Dobro G",
    )),
    open_minor(InstrumentGroup.guitar, R.string.tuning_family_open_minor, listOf(
        "Guitar, open D minor",
        "Guitar, open E minor",
        "Guitar, open G minor",
        "Guitar, open A minor",
        "Guitar, open C minor",
    )),
    folk_and_modal(InstrumentGroup.guitar, R.string.tuning_family_folk_and_modal, listOf(
        "Guitar, DADGAD",
        "Guitar, DADDAD",
        "Guitar, DADEAD",
        "Guitar, Gsus4",
        "Guitar, Csus2",
        "Guitar, Orkney",
        "Guitar, Open Page",
        "Guitar, lute",
    )),
    slack_key(InstrumentGroup.guitar, R.string.tuning_family_slack_key, listOf(
        "Guitar, Taro Patch",
        "Guitar, G Wahine",
        "Guitar, D Wahine",
        "Guitar, C Wahine",
        "Guitar, F Wahine",
        "Guitar, C Mauna Loa",
        "Guitar, Old Mauna Loa",
        "Guitar, Atta's C",
        "Guitar, C6",
        "Guitar, double slack F",
    )),
    odd_and_famous(InstrumentGroup.guitar, R.string.tuning_family_odd_and_famous, listOf(
        "Guitar, Nashville",
        "Guitar, Iris",
        "Guitar, Pink Moon",
        "Guitar, Bron-Yr-Aur",
        "Guitar, FACGCE",
        "Guitar, Drake's drone",
        "Guitar, Ostrich E",
        "Guitar, Ostrich D",
        "Guitar, all fourths",
        "Guitar, new standard",
        "Guitar, all fifths",
        "Guitar, major thirds",
    ));

    /** This family's built-in tunings, in its own order. */
    fun tuningsIn(database: List<Instrument> = instrumentDatabase): List<Instrument> =
        tunings.mapNotNull { name -> database.firstOrNull { it.isPredefined() && it.getNameString(null) == name } }

    fun holds(instrument: Instrument?): Boolean =
        instrument != null && instrument.isPredefined() && instrument.getNameString(null) in tunings
}

/** The families [group]'s built-in tunings are filed under, or none for an instrument with few. */
fun familiesOf(group: InstrumentGroup): List<TuningFamily> = TuningFamily.entries.filter { it.group == group }

fun String.toTuningFamily(): TuningFamily? = TuningFamily.entries.firstOrNull { it.name == this.trim() }

/** A guitar's strings in standard tuning, as semitones, lowest first. */
private val STANDARD_GUITAR = intArrayOf(40, 45, 50, 55, 59, 64)
private val SEMITONE = mapOf(
    BaseNote.C to 0, BaseNote.D to 2, BaseNote.E to 4, BaseNote.F to 5, BaseNote.G to 7, BaseNote.A to 9, BaseNote.B to 11
)

/**
 * True for a built-in guitar tuning that takes a string more than a whole step above where
 * it sits in standard. An ordinary set can snap doing that, so the list says so.
 */
fun Instrument.needsLighterStrings(): Boolean {
    if (!isPredefined() || group != InstrumentGroup.guitar || strings.size != 6) return false
    return strings.indices.any { i ->
        val note = strings[i]
        val step = SEMITONE[note.base] ?: return false
        val sharp = when (note.modifier) { NoteModifier.Sharp -> 1; NoteModifier.None -> 0; else -> return false }
        12 * (note.octave + 1) + step + sharp - STANDARD_GUITAR[i] > 2
    }
}
