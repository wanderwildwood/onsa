/*
* Copyright 2024 Michael Moessner
*
* This file is part of Tuner.
*
* Tuner is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* Tuner is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with Tuner.  If not, see <http://www.gnu.org/licenses/>.
*/
package com.wanderwildwood.onsa.ui.notes

import com.wanderwildwood.onsa.ui.theme.HouseTypeFloor
import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.takeOrElse
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.notenames.BaseNote
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.notenames.NoteModifier
import kotlin.math.max
import androidx.compose.ui.platform.LocalResources

private val modifierPostfixStrings = mapOf(
    NoteModifier.None to "",
    NoteModifier.Sharp to "\uE10C",
    NoteModifier.SharpUp to "\uE10C",
    NoteModifier.SharpUpUp to "\uE10C",
    NoteModifier.SharpUpUpUp to "\uE10C",
    NoteModifier.SharpDown to "\uE10C",
    NoteModifier.SharpDownDown to "\uE10C",
    NoteModifier.SharpDownDownDown to "\uE10C",
    NoteModifier.SharpSharp to "\uE111",
    NoteModifier.SharpSharpUp to "\uE111",
    NoteModifier.SharpSharpUpUp to "\uE111",
    NoteModifier.SharpSharpUpUpUp to "\uE111",
    NoteModifier.SharpSharpDown to "\uE111",
    NoteModifier.SharpSharpDownDown to "\uE111",
    NoteModifier.SharpSharpDownDownDown to "\uE111",
    NoteModifier.SharpSharpSharp to "\uE112",
    NoteModifier.SharpSharpSharpUp to "\uE112",
    NoteModifier.SharpSharpSharpUpUp to "\uE112",
    NoteModifier.SharpSharpSharpUpUpUp to "\uE112",
    NoteModifier.SharpSharpSharpDown to "\uE112",
    NoteModifier.SharpSharpSharpDownDown to "\uE112",
    NoteModifier.SharpSharpSharpDownDownDown to "\uE112",
    NoteModifier.Flat to "\uE100",
    NoteModifier.FlatUp to "\uE100",
    NoteModifier.FlatUpUp to "\uE100",
    NoteModifier.FlatUpUpUp to "\uE100",
    NoteModifier.FlatDown to "\uE100",
    NoteModifier.FlatDownDown to "\uE100",
    NoteModifier.FlatDownDownDown to "\uE100",
    NoteModifier.FlatFlat to "\uE105",
    NoteModifier.FlatFlatUp to "\uE105",
    NoteModifier.FlatFlatUpUp to "\uE105",
    NoteModifier.FlatFlatUpUpUp to "\uE105",
    NoteModifier.FlatFlatDown to "\uE105",
    NoteModifier.FlatFlatDownDown to "\uE105",
    NoteModifier.FlatFlatDownDownDown to "\uE105",
    NoteModifier.FlatFlatFlat to "\uE106",
    NoteModifier.FlatFlatFlatUp to "\uE106",
    NoteModifier.FlatFlatFlatUpUp to "\uE106",
    NoteModifier.FlatFlatFlatUpUpUp to "\uE106",
    NoteModifier.FlatFlatFlatDown to "\uE106",
    NoteModifier.FlatFlatFlatDownDown to "\uE106",
    NoteModifier.FlatFlatFlatDownDownDown to "\uE106",
    NoteModifier.NaturalUp to "",
    NoteModifier.NaturalUpUp to "",
    NoteModifier.NaturalUpUpUp to "",
    NoteModifier.NaturalDown to "",
    NoteModifier.NaturalDownDown to "",
    NoteModifier.NaturalDownDownDown to "",
)

private val modifierPrefixStrings = mapOf(
    NoteModifier.None to "",
    NoteModifier.Sharp to "",
    NoteModifier.SharpUp to "\uE116",
    NoteModifier.SharpUpUp to "\uE117",
    NoteModifier.SharpUpUpUp to "\uE118",
    NoteModifier.SharpDown to "\uE113",
    NoteModifier.SharpDownDown to "\uE114",
    NoteModifier.SharpDownDownDown to "\uE115",
    NoteModifier.SharpSharp to "",
    NoteModifier.SharpSharpUp to "\uE116",
    NoteModifier.SharpSharpUpUp to "\uE117",
    NoteModifier.SharpSharpUpUpUp to "\uE118",
    NoteModifier.SharpSharpDown to "\uE113",
    NoteModifier.SharpSharpDownDown to "\uE114",
    NoteModifier.SharpSharpDownDownDown to "\uE115",
    NoteModifier.SharpSharpSharp to "",
    NoteModifier.SharpSharpSharpUp to "\uE116",
    NoteModifier.SharpSharpSharpUpUp to "\uE117",
    NoteModifier.SharpSharpSharpUpUpUp to "\uE118",
    NoteModifier.SharpSharpSharpDown to "\uE113",
    NoteModifier.SharpSharpSharpDownDown to "\uE114",
    NoteModifier.SharpSharpSharpDownDownDown to "\uE115",
    NoteModifier.Flat to "",
    NoteModifier.FlatUp to "\uE116",
    NoteModifier.FlatUpUp to "\uE117",
    NoteModifier.FlatUpUpUp to "\uE118",
    NoteModifier.FlatDown to "\uE113",
    NoteModifier.FlatDownDown to "\uE114",
    NoteModifier.FlatDownDownDown to "\uE115",
    NoteModifier.FlatFlat to "",
    NoteModifier.FlatFlatUp to "\uE116",
    NoteModifier.FlatFlatUpUp to "\uE117",
    NoteModifier.FlatFlatUpUpUp to "\uE118",
    NoteModifier.FlatFlatDown to "\uE113",
    NoteModifier.FlatFlatDownDown to "\uE114",
    NoteModifier.FlatFlatDownDownDown to "\uE115",
    NoteModifier.FlatFlatFlat to "",
    NoteModifier.FlatFlatFlatUp to "\uE116",
    NoteModifier.FlatFlatFlatUpUp to "\uE117",
    NoteModifier.FlatFlatFlatUpUpUp to "\uE118",
    NoteModifier.FlatFlatFlatDown to "\uE113",
    NoteModifier.FlatFlatFlatDownDown to "\uE114",
    NoteModifier.FlatFlatFlatDownDownDown to "\uE115",
    NoteModifier.NaturalUp to "\uE116",
    NoteModifier.NaturalUpUp to "\uE117",
    NoteModifier.NaturalUpUpUp to "\uE118",
    NoteModifier.NaturalDown to "\uE113",
    NoteModifier.NaturalDownDown to "\uE114",
    NoteModifier.NaturalDownDownDown to "\uE115",
)

/** Stem of note name, which is the including enharmonic info but no octave info.
 * @param baseNote Base note.
 * @param modifier Note modifier.
 */
data class NoteNameStem(
    val baseNote: BaseNote,
    val modifier: NoteModifier = NoteModifier.None
) {
    constructor(note: MusicalNote, useEnharmonic: Boolean) : this(
        if (useEnharmonic) note.enharmonicBase else note.base,
        if (useEnharmonic) note.enharmonicModifier else note.modifier
    )
}

private data class ResolvedNoteProperties(
    val baseName: CharSequence,
    val modifier: NoteModifier,
    val octave: Int
)

private fun resolveNoteProperties(
    note: MusicalNote,
    notePrintOptions: NotePrintOptions2,
    resources: Resources
): ResolvedNoteProperties {
    return if (
        (notePrintOptions.enharmonicVariant == 0 && note.base != BaseNote.None) ||
        (notePrintOptions.enharmonicVariant == 1 && note.enharmonicBase == BaseNote.None)
        ) {
        resolveNoteProperties(note, resources = resources, useEnharmonic = false
        ) { notePrintOptions.resourceId(it) }
    } else {
        resolveNoteProperties(note, resources = resources, useEnharmonic = true
        ) { notePrintOptions.resourceId(it) }
    }
}

private fun resolveNoteProperties(
    note: MusicalNote,
    resources: Resources,
    useEnharmonic: Boolean,
    resourceIdOfStem: (NoteNameStem) -> Int?
): ResolvedNoteProperties {
    // check if we can directly resolve the note
    val stem = NoteNameStem(note, useEnharmonic)
    val noteName = resourceIdOfStem(stem)?.let {resources.getText(it)}
    val octaveOffset = if (useEnharmonic) note.enharmonicOctaveOffset else note.octaveOffset

    if (noteName != null && noteName != "" && noteName != "-") {
        return ResolvedNoteProperties(
            baseName = noteName,
            modifier = NoteModifier.None,
            octave = if (note.octave == Int.MAX_VALUE) Int.MAX_VALUE else note.octave + octaveOffset
        )
    }

    // try to resolve note by base name + modifier
    val stemBase = NoteNameStem(
        if (useEnharmonic) note.enharmonicBase else note.base,
        NoteModifier.None
    )
    val noteNameBase = resourceIdOfStem(stemBase)?.let { resources.getText(it) }
    if (noteNameBase != null && noteNameBase != "" && noteNameBase != "-") {
        return ResolvedNoteProperties(
            baseName = noteNameBase,
            modifier = if (useEnharmonic) note.enharmonicModifier else note.modifier,
            octave = if (note.octave == Int.MAX_VALUE) Int.MAX_VALUE else note.octave + octaveOffset
        )
    }
    return ResolvedNoteProperties(
        "O",
        if (useEnharmonic) note.enharmonicModifier else note.modifier,
        note.octave + octaveOffset
    )
}

private val musicalSymbolFont = FontFamily(Font(R.font.gonville))

/** The octave's size beside its letter, unless a caller asks for another. */
private const val OCTAVE_SCALE = 0.7f

private fun createAnnotatedStringOfNote(
    properties: ResolvedNoteProperties,
    notePrintOptions: NotePrintOptions2,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    withOctave: Boolean,
    octaveScale: Float = OCTAVE_SCALE
): AnnotatedString {
    // A smaller number is raised further, so its top stays level with the letter's.
    val raise = if (octaveScale == OCTAVE_SCALE) 0.5f else 0.76f * (1f - octaveScale) / octaveScale
    return buildAnnotatedString {
        if (properties.modifier != NoteModifier.None && modifierPrefixStrings[properties.modifier] != "") {
            withStyle(
                SpanStyle(
                    fontFamily = musicalSymbolFont,
                    fontSize = fontSize,
                    fontWeight = fontWeight
                )
            ) {
                append(modifierPrefixStrings[properties.modifier])
                append("\u200a")
            }
        }

        withStyle(
            SpanStyle(
                fontSize = fontSize,
                fontWeight = fontWeight
            )
        ) {
            val showOctaveLowercase = withOctave && properties.octave >= 3 && (
                    when (notePrintOptions.octaveNotation) {
                        OctaveNotation.Helmholtz, OctaveNotation.HelmholtzNumbered -> true
                        OctaveNotation.Scientific -> false
                    }
                    )
            append(
                //if (notePrintOptions.helmholtzNotation && withOctave && properties.octave >= 3)
                if (showOctaveLowercase)
                    properties.baseName.toString().lowercase()
                else
                    properties.baseName
            )
        }

        // postfix with spaces (\u200a is a narrow space)
        if (properties.modifier != NoteModifier.None && modifierPostfixStrings[properties.modifier] != "") {
            withStyle(
                SpanStyle(
                    fontFamily = musicalSymbolFont,
                    fontSize = fontSize,
                    fontWeight = fontWeight
                )
            ) {
                append("\u200a")
                append(modifierPostfixStrings[properties.modifier])
                if (withOctave && properties.octave != Int.MAX_VALUE)
                    append("\u200a")
            }
        } else {
            // append a zero-width space, such that the symbol-typeface is used
            // this ensures, that the total text height is the same unregarding if a note has a modifier
            // or not.
            withStyle(
                SpanStyle(
                    fontFamily = musicalSymbolFont,
                    fontSize = fontSize,
                    fontWeight = fontWeight
                )
            ) {
                append("\u200b")
            }
        }

        if (withOctave && properties.octave != Int.MAX_VALUE) {
            when (notePrintOptions.octaveNotation) {
                OctaveNotation.Helmholtz -> {
                    when {
                        properties.octave <= -1 -> {
                            withStyle(SpanStyle(fontSize = fontSize * octaveScale)) {
                                withStyle(SpanStyle(baselineShift = BaselineShift(-0.2f))) {
                                    append((-properties.octave + 2).toString())
                                }
                            }
                        }

                        properties.octave == 0 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append(",,")
                            }
                        }

                        properties.octave == 1 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append(",")
                            }
                        }

                        properties.octave == 2 || properties.octave == 3 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append("")
                            }
                        }

                        properties.octave == 4 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append("'")
                            }
                        }

                        properties.octave == 5 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append("''")
                            }
                        }

                        else -> {  // -> octave >= 6
                            withStyle(SpanStyle(fontSize = fontSize * octaveScale, fontWeight = fontWeight)) {
                                withStyle(SpanStyle(baselineShift = BaselineShift(raise))) {
                                    append((properties.octave - 3).toString())
                                }
                            }
                        }
                    }
                }
                OctaveNotation.HelmholtzNumbered -> {
                    when {
                        properties.octave == 2 || properties.octave == 3 -> {
                            withStyle(SpanStyle(fontSize = fontSize, fontWeight = fontWeight)) {
                                append("")
                            }
                        }
                        properties.octave <= 1 -> {
                            withStyle(SpanStyle(fontSize = fontSize * octaveScale, fontWeight = fontWeight)) {
                                withStyle(SpanStyle(baselineShift = BaselineShift(-0.2f))) {
                                    append((-properties.octave + 2).toString())
                                }
                            }
                        }
                        else -> { // i.e. octave >= 4
                            withStyle(SpanStyle(fontSize = fontSize * octaveScale, fontWeight = fontWeight)) {
                                withStyle(SpanStyle(baselineShift = BaselineShift(raise))) {
                                    append((properties.octave - 3).toString())
                                }
                            }
                        }
                    }
                }
                OctaveNotation.Scientific -> {
                    withStyle(SpanStyle(fontSize = fontSize * octaveScale, fontWeight = fontWeight)) {
                        withStyle(SpanStyle(baselineShift = BaselineShift(raise))) {
                            append(properties.octave.toString())
                        }
                    }
                }
            }
        }
    }
}

fun MusicalNote.asAnnotatedString(
    notePrintOptions: NotePrintOptions2,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    withOctave: Boolean,
    resources: Resources
) : AnnotatedString {
    val properties = resolveNoteProperties(
        this,
        notePrintOptions,
        resources
    )
    return createAnnotatedStringOfNote(properties, notePrintOptions, fontSize, fontWeight, withOctave)
}

/** Note.
 * @param musicalNote Note which should be printed.
 * @param modifier Modifier.
 * @param notePrintOptions Options of how to print the note.
 * @param withOctave True to print with octave index, false to print without octave index.
 * @param fontSize Font size or Unspecified to get it from the context.
 */
@Composable
fun Note(
    musicalNote: MusicalNote,
    modifier: Modifier = Modifier,
    notePrintOptions: NotePrintOptions2 = NotePrintOptions2(),
    withOctave: Boolean = true,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    style: TextStyle? = null,
    octaveScale: Float = OCTAVE_SCALE
) {
    val resources = LocalResources.current
    val fontSizeResolved = fontSize.takeOrElse {
        (style?.fontSize ?: TextUnit.Unspecified).takeOrElse {
            LocalTextStyle.current.fontSize.takeOrElse { HouseTypeFloor }
        }
    }
    val fontWeightResolved = fontWeight ?: style?.fontWeight
    val colorResolved = color.takeOrElse {
        style?.color ?: Color.Unspecified
    }

    val properties = remember(musicalNote, notePrintOptions, resources) {
        resolveNoteProperties(
            note = musicalNote,
            notePrintOptions = notePrintOptions,
            resources = resources
        )
    }

    val noteAsString = remember(musicalNote, notePrintOptions, fontSizeResolved, fontWeightResolved, withOctave, octaveScale) {
        createAnnotatedStringOfNote(properties, notePrintOptions, fontSizeResolved, fontWeightResolved, withOctave, octaveScale)
    }

    TextMMD(text = noteAsString, modifier = modifier, color = colorResolved)
}

/** Note with enharmonic if it exists (prints something like e.g. C#/Db).
 * @param musicalNote Note which should be printed.
 * @param modifier Modifier.
 * @param notePrintOptions Options of how to print the note.
 * @param withOctave True to print with octave index, false to print without octave index.
 * @param fontSize Font size or Unspecified to get it from the context.
 */
@Composable
fun NoteWithEnharmonic(
    musicalNote: MusicalNote,
    modifier: Modifier = Modifier,
    notePrintOptions: NotePrintOptions2 = NotePrintOptions2(),
    withOctave: Boolean = true,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    style: TextStyle? = null
) {
    val resources = LocalResources.current
    val fontSizeResolved = fontSize.takeOrElse {
        (style?.fontSize ?: TextUnit.Unspecified).takeOrElse {
            LocalTextStyle.current.fontSize.takeOrElse { HouseTypeFloor }
        }
    }
    val fontWeightResolved = fontWeight ?: style?.fontWeight
    val colorResolved = color.takeOrElse {
        style?.color ?: Color.Unspecified
    }

    val properties = remember(musicalNote, notePrintOptions, resources) {
        if (musicalNote.base != BaseNote.None) {
            resolveNoteProperties(
                note = musicalNote,
                resources = resources,
                useEnharmonic = false
            ) { notePrintOptions.resourceId(it) }
        } else {
            null
        }
    }
    val propertiesEnharmonic = remember(musicalNote, notePrintOptions, resources) {
        if (musicalNote.base != BaseNote.None) {
            resolveNoteProperties(
                note = musicalNote,
                resources = resources,
                useEnharmonic = true
            ) { notePrintOptions.resourceId(it) }
        } else {
            null
        }
    }

    val noteAsString = remember(properties, notePrintOptions, fontSizeResolved, fontWeightResolved, withOctave) {
        properties?.let {
            createAnnotatedStringOfNote(
                it,
                notePrintOptions,
                fontSizeResolved,
                fontWeightResolved,
                withOctave
            )
        }
    }

    val noteAsStringEnharmonic = remember(propertiesEnharmonic, notePrintOptions, fontSizeResolved, fontWeightResolved, withOctave) {
        propertiesEnharmonic?.let {
            createAnnotatedStringOfNote(
                it,
                notePrintOptions,
                fontSizeResolved,
                fontWeightResolved,
                withOctave
            )
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        val printDefault = musicalNote.base != BaseNote.None && noteAsString != null
        val printEnharmonic = (
                musicalNote.enharmonicBase != BaseNote.None &&
                        noteAsStringEnharmonic != null &&
                        properties != propertiesEnharmonic
        )
        if (printDefault) {
            TextMMD(text = noteAsString!!, color = colorResolved)
        }
        if (printDefault && printEnharmonic) {
            TextMMD(
                text = "/",
                Modifier.padding(horizontal = 4.dp),
                fontWeight = fontWeight,
                fontSize = fontSize,
                style = style ?: LocalTextStyle.current
            )
        }
        if (printEnharmonic) {
            TextMMD(text = noteAsStringEnharmonic!!, color = colorResolved)
        }
    }
}

/** Compute the size of the biggest note within a scale.
 * @param notes Notes within one octave of the notes to print.
 * @param notePrintOptions Options which tell how to print notes.
 * @param fontSize Font size.
 * @param octaveRange Range of possible octaves or null if not octaves should be printed.
 * @param measurer Instance to measure text. This is normally created via
 *   rememberTextMeasurer()
 * @param resources Resources which we need to obtain text resources (use e.g.
 *   LocalContext.current.resources)
 * @return Size of largest note.
 */
fun computeMaxNoteSize(
    notes: Array<MusicalNote>,
    notePrintOptions: NotePrintOptions2,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    octaveRange: IntRange?,
    measurer:TextMeasurer,
    resources: Resources
): IntSize {
//    Log.v("Tuner", "Note.computeMaxNoteSize, $measurer")

    // find the widest note when ignoring the octave index
    val widestNoteNoOctave = notes.maxByOrNull { musicalNote ->
        val properties = resolveNoteProperties(
            note = musicalNote,
            notePrintOptions = notePrintOptions,
            resources = resources
        )
        val noteString = createAnnotatedStringOfNote(
            properties, notePrintOptions, fontSize, fontWeight, false
        )
        measurer.measure(noteString).size.width
    } ?: return IntSize.Zero

    val octaveOfWidestNote = octaveRange?.maxByOrNull { octave ->
        val properties = resolveNoteProperties(
            note = widestNoteNoOctave.copy(octave = octave),
            notePrintOptions = notePrintOptions,
            resources = resources
        )
        val noteString = createAnnotatedStringOfNote(
            properties, notePrintOptions, fontSize, fontWeight, true
        )
        measurer.measure(noteString).size.width
    } ?: Int.MAX_VALUE

    val properties = resolveNoteProperties(
        note = widestNoteNoOctave.copy(octave = octaveOfWidestNote),
        notePrintOptions = notePrintOptions,
        resources = resources
    )
    val noteString = createAnnotatedStringOfNote(
        properties, notePrintOptions, fontSize, fontWeight, withOctave = (octaveOfWidestNote != Int.MAX_VALUE)
    )
    val measuredWidestNote = measurer.measure(noteString)

    return measuredWidestNote.size
}

/** Compute and remember the size of the biggest note within a scale.
 * @param notes Notes within one octave.
 * @param notePrintOptions Options which tell how to print notes.
 * @param fontSize Font size.
 * @param octaveRange Range of possible octaves or null if not octaves should be printed.
 * @param textMeasurer Text measurer used to measure text.
 * @return Size of largest note.
 */
@Composable
fun rememberMaxNoteSize(
    notes: Array<MusicalNote>,
    notePrintOptions: NotePrintOptions2,
    fontSize: TextUnit,
    octaveRange: IntRange?,
    fontWeight: FontWeight? = null,
    textMeasurer: TextMeasurer = rememberTextMeasurer()
): DpSize {
    val resources = LocalResources.current
    val density = LocalDensity.current
    return remember(notes, notePrintOptions, fontSize, octaveRange, textMeasurer, resources, density) {
        val sizePx1 = computeMaxNoteSize(
            notes, notePrintOptions.copy(enharmonicVariant = 0),
            fontSize, fontWeight, octaveRange, textMeasurer, resources
        )
        val sizePx2 = computeMaxNoteSize(
            notes, notePrintOptions.copy(enharmonicVariant = 1),
            fontSize, fontWeight, octaveRange, textMeasurer, resources
        )
        val sizePx = IntSize(
            max(sizePx1.width, sizePx2.width),
            max(sizePx1.height, sizePx2.height)
        )
        DpSize(with(density) { sizePx.width.toDp() }, with(density) { sizePx.height.toDp() }
        )
    }
}

@Preview(showBackground = true, widthDp = 500, heightDp = 1200)
@Composable
private fun NotePreview() {
    val fontSize = 100.sp
    val fontWeight = null // FontWeight.Bold
    val notePrintOptions = remember {
        NotePrintOptions2(
            enharmonicVariant = 0,
            octaveNotation = OctaveNotation.Scientific,
            notationType = NotationType.International
        )
    }
    val maxLabelSize = rememberMaxNoteSize(
        notes = arrayOf(MusicalNote(BaseNote.A, NoteModifier.None)),
        notePrintOptions = notePrintOptions,
        fontSize = fontSize,
        fontWeight = fontWeight,
        octaveRange = 0 .. 12
    )

    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
    ){
//        Box(
//            modifier = Modifier.size(maxLabelSize).background(MaterialTheme.colorScheme.surfaceVariant),
//        ) {
        Note(
            MusicalNote(BaseNote.A, NoteModifier.NaturalUp, octave = -1),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
            Note(
                MusicalNote(BaseNote.A, NoteModifier.NaturalUp, octave = 0),
                withOctave = true,
                notePrintOptions = notePrintOptions,
                fontSize = fontSize,
                fontWeight = fontWeight,
                //style = MaterialTheme.typography.displayLarge
            )
        Note(
            MusicalNote(BaseNote.A, NoteModifier.FlatDown, octave = 1),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
        Note(
            MusicalNote(BaseNote.A, NoteModifier.FlatDownDown, octave = 2),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
        Note(
            MusicalNote(BaseNote.A, NoteModifier.SharpUp, octave = 3),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
        Note(
            MusicalNote(BaseNote.A, NoteModifier.SharpSharpSharpUpUp, octave = 4),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
        Note(
            MusicalNote(BaseNote.A, NoteModifier.SharpSharpUpUpUp, octave = 5),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
        NoteWithEnharmonic(
            MusicalNote(BaseNote.A, NoteModifier.FlatFlatDownDownDown, octave = 6),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )

        NoteWithEnharmonic(
            MusicalNote(
                BaseNote.A, NoteModifier.FlatFlatFlatDownDown,
                enharmonicBase = BaseNote.G,
                enharmonicModifier = NoteModifier.FlatDown,
                octave = 7
            ),
            withOctave = true,
            notePrintOptions = notePrintOptions,
            fontSize = fontSize,
            fontWeight = fontWeight,
            //style = MaterialTheme.typography.displayLarge
        )
//        }
    }
}