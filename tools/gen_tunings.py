"""Writes MoreTunings.kt and the strings for it. Run from anywhere: python3 tools/gen_tunings.py <the repo root>"""
import re
import sys

root = sys.argv[1]
pkg = root + "/app/src/main/java/com/wanderwildwood/onsa/instruments/"
strings_xml = root + "/app/src/main/res/values/strings.xml"

# (name, notes). The name is the saved identifier and the English string.
NEW = {
    "guitar": [
        ("Guitar, 1½ steps down", "C#2 F#2 B2 E3 G#3 C#4"),
        ("Guitar, 2 steps down", "C2 F2 Bb2 Eb3 G3 C4"),
        ("Guitar, B standard", "B1 E2 A2 D3 F#3 B3"),
        ("Guitar, A standard", "A1 D2 G2 C3 E3 A3"),
        ("Guitar, half-step up", "F2 Bb2 Eb3 Ab3 C4 F4"),
        ("Guitar, double drop D", "D2 A2 D3 G3 B3 D4"),
        ("Guitar, drop D♭", "Db2 Ab2 Db3 Gb3 Bb3 Eb4"),
        ("Guitar, drop C", "C2 G2 C3 F3 A3 D4"),
        ("Guitar, drop B", "B1 F#2 B2 E3 G#3 C#4"),
        ("Guitar, drop B♭", "Bb1 F2 Bb2 Eb3 G3 C4"),
        ("Guitar, drop A", "A1 E2 A2 D3 F#3 B3"),
        ("Guitar, open A", "E2 A2 E3 A3 C#4 E4"),
        ("Guitar, open C", "C2 G2 C3 G3 C4 E4"),
        ("Guitar, open F", "C2 F2 C3 F3 A3 C4"),
        ("Guitar, open B", "B1 F#2 B2 F#3 B3 D#4"),
        ("Guitar, Dobro G", "G2 B2 D3 G3 B3 D4"),
        ("Guitar, open D minor", "D2 A2 D3 F3 A3 D4"),
        ("Guitar, open E minor", "E2 B2 E3 G3 B3 E4"),
        ("Guitar, open G minor", "D2 G2 D3 G3 Bb3 D4"),
        ("Guitar, open A minor", "E2 A2 E3 A3 C4 E4"),
        ("Guitar, open C minor", "C2 G2 C3 G3 C4 Eb4"),
        ("Guitar, DADDAD", "D2 A2 D3 D3 A3 D4"),
        ("Guitar, DADEAD", "D2 A2 D3 E3 A3 D4"),
        ("Guitar, Gsus4", "D2 G2 D3 G3 C4 D4"),
        ("Guitar, Csus2", "C2 G2 C3 G3 C4 D4"),
        ("Guitar, Orkney", "C2 G2 D3 G3 C4 D4"),
        ("Guitar, Open Page", "D2 G2 C3 G3 C4 D4"),
        ("Guitar, lute", "E2 A2 D3 F#3 B3 E4"),
        ("Guitar, Taro Patch", "D2 G2 D3 G3 B3 D4"),
        ("Guitar, G Wahine", "D2 G2 D3 F#3 B3 D4"),
        ("Guitar, D Wahine", "D2 A2 D3 F#3 A3 C#4"),
        ("Guitar, C Wahine", "C2 G2 D3 G3 B3 D4"),
        ("Guitar, F Wahine", "C2 F2 C3 G3 C4 E4"),
        ("Guitar, C Mauna Loa", "C2 G2 E3 G3 A3 E4"),
        ("Guitar, Old Mauna Loa", "C2 G2 C3 G3 A3 D4"),
        ("Guitar, Atta's C", "C2 G2 E3 G3 C4 E4"),
        ("Guitar, C6", "C2 G2 C3 G3 A3 E4"),
        ("Guitar, double slack F", "C2 F2 C3 E3 A3 C4"),
        ("Guitar, Nashville", "E3 A3 D4 G4 B3 E4"),
        ("Guitar, Iris", "B1 D2 D3 D3 D4 D4"),
        ("Guitar, Pink Moon", "C2 G2 C3 F3 C4 E4"),
        ("Guitar, Bron-Yr-Aur", "C2 A2 C3 G3 C4 E4"),
        ("Guitar, FACGCE", "F2 A2 C3 G3 C4 E4"),
        ("Guitar, Drake's drone", "B1 E2 B2 E3 B3 E4"),
        ("Guitar, Ostrich E", "E2 E2 E3 E3 E4 E4"),
        ("Guitar, Ostrich D", "D2 D2 D3 D3 D4 D4"),
        ("Guitar, all fourths", "E2 A2 D3 G3 C4 F4"),
        ("Guitar, new standard", "C2 G2 D3 A3 E4 G4"),
        ("Guitar, all fifths", "C2 G2 D3 A3 E4 B4"),
        ("Guitar, major thirds", "E2 G#2 C3 E3 G#3 C4"),
    ],
    "bass": [
        ("Bass, drop D", "D1 A1 D2 G2"),
        ("Bass, half-step down", "Eb1 Ab1 Db2 Gb2"),
        ("Bass, whole step down", "D1 G1 C2 F2"),
        ("6-string bass", "B0 E1 A1 D2 G2 C3"),
    ],
    "ukulele": [
        ("Ukulele, low G", "G3 C4 E4 A4"),
        ("Ukulele, baritone", "D3 G3 B3 E4"),
        ("Ukulele, D tuning", "A4 D4 F#4 B4"),
        ("Ukulele, slack key", "G4 C4 E4 G4"),
    ],
    "violin": [
        ("Violin, cross A", "A3 E4 A4 E5"),
        ("Violin, cross G", "G3 D4 G4 D5"),
        ("Violin, Calico", "A3 E4 A4 C#5"),
    ],
    "double_bass": [
        ("Double bass, solo", "F#1 B1 E2 A2"),
        ("Double bass, fifths", "C1 G1 D2 A2"),
        ("Double bass, five string", "B0 E1 A1 D2 G2"),
    ],
    "banjo": [
        ("Banjo, tenor", "C3 G3 D4 A4"),
        ("Banjo, plectrum", "C3 G3 B3 D4"),
    ],
    "mandolin": [
        ("Mandolin", "G3 D4 A4 E5"),
        ("Mandolin, cross G", "G3 D4 G4 D5"),
        ("Mandolin, open G", "G3 D4 G4 B4"),
        ("Mandolin, mandola", "C3 G3 D4 A4"),
        ("Mandolin, octave mandolin", "G2 D3 A3 E4"),
    ],
    "lap_steel": [
        ("Lap steel, C6", "C3 E3 G3 A3 C4 E4"),
        ("Lap steel, open E", "E2 B2 E3 G#3 B3 E4"),
        ("Lap steel, open D", "D2 A2 D3 F#3 A3 D4"),
        ("Lap steel, open G", "G2 B2 D3 G3 B3 D4"),
        ("Lap steel, open A", "A2 C#3 E3 A3 C#4 E4"),
        ("Lap steel, A6", "C#3 E3 F#3 A3 C#4 E4"),
        ("Lap steel, C6 eight string", "A2 C3 E3 G3 A3 C4 E4 G4"),
    ],
}
ICON = {"guitar": "guitar", "bass": "bass", "ukulele": "ukulele", "violin": "violin",
        "double_bass": "double_bass", "banjo": "banjo", "mandolin": "mandolin", "lap_steel": "lap_steel"}

# The guitar's families, by saved name, existing tunings among them.
FAMILIES = [
    ("standard_and_lower", "Standard and lower", [
        "6-string guitar", "Guitar, half-step down", "Guitar, D standard", "Guitar, 1½ steps down",
        "Guitar, 2 steps down", "Guitar, B standard", "Guitar, A standard", "Guitar, half-step up"]),
    ("drop", "Drop", [
        "Guitar, drop D", "Guitar, double drop D", "Guitar, drop D♭", "Guitar, drop C", "Guitar, drop B",
        "Guitar, drop B♭", "Guitar, drop A"]),
    ("open_major", "Open", [
        "Guitar, open G", "Guitar, open D", "Guitar, open E", "Guitar, open A", "Guitar, open C",
        "Guitar, open F", "Guitar, open B", "Guitar, Dobro G"]),
    ("open_minor", "Open minor", [
        "Guitar, open D minor", "Guitar, open E minor", "Guitar, open G minor", "Guitar, open A minor",
        "Guitar, open C minor"]),
    ("folk_and_modal", "Folk and modal", [
        "Guitar, DADGAD", "Guitar, DADDAD", "Guitar, DADEAD", "Guitar, Gsus4", "Guitar, Csus2",
        "Guitar, Orkney", "Guitar, Open Page", "Guitar, lute"]),
    ("slack_key", "Slack key", [
        "Guitar, Taro Patch", "Guitar, G Wahine", "Guitar, D Wahine", "Guitar, C Wahine", "Guitar, F Wahine",
        "Guitar, C Mauna Loa", "Guitar, Old Mauna Loa", "Guitar, Atta's C", "Guitar, C6",
        "Guitar, double slack F"]),
    ("odd_and_famous", "Odd and famous", [
        "Guitar, Nashville", "Guitar, Iris", "Guitar, Pink Moon", "Guitar, Bron-Yr-Aur", "Guitar, FACGCE",
        "Guitar, Drake's drone", "Guitar, Ostrich E", "Guitar, Ostrich D", "Guitar, all fourths",
        "Guitar, new standard", "Guitar, all fifths", "Guitar, major thirds"]),
]

EXISTING_GUITAR = {"6-string guitar", "Guitar, drop D", "Guitar, D standard", "Guitar, half-step down",
                   "Guitar, DADGAD", "Guitar, open D", "Guitar, open G", "Guitar, open E"}


def res_name(name):
    s = name.lower().replace("½", "_5").replace("♭", "_flat").replace("'", "")
    s = re.sub(r"[^a-z0-9]+", "_", s).strip("_")
    return "tuning_" + s


# Every family entry exists, once, and every guitar tuning is in a family.
in_families = [n for _, _, names in FAMILIES for n in names]
assert len(in_families) == len(set(in_families)), "a tuning is in two families"
all_guitar = EXISTING_GUITAR | {n for n, _ in NEW["guitar"]}
assert set(in_families) == all_guitar, (set(in_families) ^ all_guitar)
names = [n for g in NEW.values() for n, _ in g]
assert len(names) == len(set(names))
assert not (set(names) & EXISTING_GUITAR)
res = [res_name(n) for n in names]
assert len(res) == len(set(res)), "two names make the same resource"
for g in NEW.values():
    for n, notes in g:
        for t in notes.split():
            assert re.fullmatch(r"[A-G][#b]?[0-9]", t), (n, t)
            assert t[:2] not in ("Cb", "Fb", "E#", "B#"), (n, t)

kt = ['''/*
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
''']
for group, items in NEW.items():
    for name, notes in items:
        kt.append('    tuning("%s", R.string.%s, "%s", InstrumentIcon.%s, InstrumentGroup.%s)\n'
                  % (name, res_name(name), notes, ICON[group], group))
kt.append('''}

/**
 * A shelf of an instrument's tunings. An instrument with dozens of them shows its families on
 * its page, each opening a page of its own, so no list runs to ten screens. Written by name
 * into the route, so the constants are never renamed.
 */
enum class TuningFamily(val group: InstrumentGroup, @StringRes val nameResource: Int, val tunings: List<String>) {
''')
for i, (fid, fname, tunings) in enumerate(FAMILIES):
    kt.append('    %s(InstrumentGroup.guitar, R.string.tuning_family_%s, listOf(\n' % (fid, fid))
    for n in tunings:
        kt.append('        "%s",\n' % n)
    kt.append('    ))%s\n' % ("," if i < len(FAMILIES) - 1 else ";"))
kt.append('''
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
''')
open(pkg + "MoreTunings.kt", "w").write("".join(kt))

lines = ['    <!-- Tunings added 18 Dec 2026; written by gen_tunings.py with MoreTunings.kt. -->\n',
         '    <string name="instrument_mandolin">Mandolin</string>\n',
         '    <string name="instrument_lap_steel">Lap steel</string>\n',
         '    <string name="tuning_needs_lighter_strings">lighter strings ·\\u0020</string>\n']
for fid, fname, _ in FAMILIES:
    lines.append('    <string name="tuning_family_%s">%s</string>\n' % (fid, fname))
for n in names:
    lines.append('    <string name="%s">%s</string>\n' % (res_name(n), n.replace("'", "\\'")))
block = "".join(lines)
xml = open(strings_xml).read()
start = xml.find('    <!-- Tunings added 18 Dec 2026')
if start >= 0:
    end = xml.find('    <!-- end of the added tunings -->\n', start)
    xml = xml[:start] + xml[end + len('    <!-- end of the added tunings -->\n'):]
at = xml.rfind("</resources>")
xml = xml[:at] + block + '    <!-- end of the added tunings -->\n' + xml[at:]
open(strings_xml, "w").write(xml)
print(len(names), "tunings;", sum(len(t) for _, _, t in FAMILIES), "guitar in", len(FAMILIES), "families")
