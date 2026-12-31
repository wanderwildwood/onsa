package com.wanderwildwood.onsa.ui.tuning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.notenames.ReadInKey
import com.wanderwildwood.onsa.notenames.writtenNote
import com.wanderwildwood.onsa.temperaments.Temperament3EDO
import com.wanderwildwood.onsa.ui.instruments.StringWithInfo
import com.wanderwildwood.onsa.ui.misc.rememberNumberFormatter
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.notes.asAnnotatedString

/** The page's title is the instrument itself: a tap opens the list of them. */
@Composable
fun InstrumentTitle(name: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.instruments), onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextMMD(name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Icon(
            painterResource(R.drawable.ic_open_list),
            contentDescription = null,
            modifier = Modifier.padding(start = 6.dp).size(20.dp)
        )
    }
}

/** How the strings' circles are laid out: [perRow] of them in each of [rows], [size] across. */
data class CircleLayout(val rows: Int, val perRow: Int, val size: Dp)

private val GAP = 8.dp
private val MOST = 52.dp
private val LEAST = 40.dp

/** What a row takes under its circles, for the check marks. */
private val MARK = 18.dp

/**
 * Circles for [count] strings in the space there is, the rows as even as they come: one row for
 * a guitar, two of six for a twelve-string. Null when they would not fit at a size a finger can
 * hit; the strings are then a list that scrolls.
 */
fun circleLayout(count: Int, width: Dp, height: Dp): CircleLayout? {
    if (count <= 0) return null
    val fit = ((width + GAP) / (LEAST + GAP)).toInt()
    if (fit < 1) return null
    val rows = (count + fit - 1) / fit
    val perRow = (count + rows - 1) / rows
    val across = min(MOST, (width - GAP * (perRow - 1)) / perRow)
    val down = min(MOST, height / rows - MARK)
    val size = min(across, down)
    return if (size < LEAST) null else CircleLayout(rows, perRow, size)
}

/** Every string as a circle, laid out by [circleLayout]; a check stands under one last heard in tune. */
@Composable
fun StringCircles(
    strings: List<StringWithInfo>,
    layout: CircleLayout,
    targetNote: MusicalNote?,
    selectedKey: Int?,
    tunedKeys: Set<Int>,
    notePrintOptions: NotePrintOptions2,
    onClick: (key: Int, note: MusicalNote) -> Unit,
    onLongClick: (key: Int, note: MusicalNote) -> Unit,
    modifier: Modifier = Modifier
) {
    val names = strings.map { it.note }
    val fontSize = rememberNameSize(names, notePrintOptions, layout.size)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        strings.chunked(layout.perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                row.forEach { string ->
                    val aimedAt = if (selectedKey != null) string.key == selectedKey else string.note == targetNote
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NoteCircle(
                            note = string.note,
                            filled = aimedAt,
                            locked = string.key == selectedKey,
                            tuned = string.key in tunedKeys,
                            size = layout.size,
                            fontSize = fontSize,
                            notePrintOptions = notePrintOptions,
                            onClick = { onClick(string.key, string.note) },
                            onLongClick = { onLongClick(string.key, string.note) }
                        )
                        Box(Modifier.height(MARK).width(layout.size), contentAlignment = Alignment.Center) {
                            if (string.key in tunedKeys) CheckMark()
                        }
                    }
                }
            }
        }
    }
}

/**
 * The chromatic row: the note aimed at between the two beside it. A tap on a note listens for
 * it alone; while one is held that way the same note an octave down and up stands at the ends,
 * so any note is a few taps away, to aim at or (held down) to hear.
 */
@Composable
fun NeighborNotes(
    musicalScale: MusicalScale2,
    note: MusicalNote,
    heard: Boolean,
    selectedKey: Int?,
    readInKey: ReadInKey,
    notePrintOptions: NotePrintOptions2,
    onClick: (key: Int, note: MusicalNote) -> Unit,
    onLongClick: (key: Int, note: MusicalNote) -> Unit,
    modifier: Modifier = Modifier
) {
    val index = musicalScale.getNoteIndex2(note)
    if (index == Int.MAX_VALUE) return
    val locked = selectedKey != null
    val octave = musicalScale.numberOfNotesPerOctave
    val size = 60.dp
    val ink = MaterialTheme.colorScheme.onSurface

    @Composable
    fun Beside(at: Int, withOctave: Boolean) {
        val inScale = at >= musicalScale.noteIndexBegin && at < musicalScale.noteIndexEnd
        val n = if (inScale) musicalScale.getNote(at) else null
        val shown = n?.let { musicalScale.writtenNote(it, readInKey) ?: it }
        val key = at - musicalScale.noteIndexBegin
        val style = MaterialTheme.typography.titleLarge
        Box(
            modifier = Modifier
                .defaultMinSize(48.dp, 48.dp)
                .then(
                    if (n == null) Modifier
                    else Modifier.combinedClickable(
                        role = Role.Button,
                        onLongClick = { onLongClick(key, n) },
                        onClick = { onClick(key, n) }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (shown != null) {
                val fontSize = if (withOctave) style.fontSize * 0.8f else style.fontSize
                TextMMD(
                    text = shown.asAnnotatedString(
                        notePrintOptions, fontSize, null, withOctave = withOctave, resources = LocalResources.current
                    ),
                    fontSize = fontSize,
                    maxLines = 1
                )
            }
        }
    }

    @Composable
    fun Line(modifier: Modifier) =
        Spacer(modifier.height(1.5.dp).background(ink))

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (locked) Beside(index - octave, true)
        Spacer(Modifier.weight(if (locked) 0.5f else 1f))
        Beside(index - 1, false)
        Line(Modifier.weight(0.6f))
        val shown = musicalScale.writtenNote(note, readInKey) ?: note
        NoteCircle(
            note = shown,
            filled = heard || locked,
            locked = locked,
            tuned = false,
            size = size,
            fontSize = rememberNameSize(listOf(shown), notePrintOptions, size),
            notePrintOptions = notePrintOptions,
            onClick = {
                onClick(selectedKey ?: (index - musicalScale.noteIndexBegin), note)
            },
            onLongClick = { onLongClick(index - musicalScale.noteIndexBegin, note) }
        )
        Line(Modifier.weight(0.6f))
        Beside(index + 1, false)
        Spacer(Modifier.weight(if (locked) 0.5f else 1f))
        if (locked) Beside(index + octave, true)
    }
}

/** A note in a circle: black for the one aimed at, with a ring round it when it was picked by hand. */
@Composable
private fun NoteCircle(
    note: MusicalNote,
    filled: Boolean,
    locked: Boolean,
    tuned: Boolean,
    size: Dp,
    fontSize: TextUnit,
    notePrintOptions: NotePrintOptions2,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val paper = MaterialTheme.colorScheme.surface
    val says = listOfNotNull(
        if (locked) stringResource(R.string.cd_locked) else null,
        if (tuned) stringResource(R.string.string_tuned) else null
    ).joinToString(", ")
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .combinedClickable(role = Role.Button, onLongClick = onLongClick, onClick = onClick)
            .semantics {
                selected = filled
                if (says.isNotEmpty()) stateDescription = says
            }
            .border(1.5.dp, ink, CircleShape)
            .padding(if (locked) 4.dp else 0.dp)
            .background(if (filled) ink else paper.copy(alpha = 0f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        TextMMD(
            text = note.asAnnotatedString(
                notePrintOptions, fontSize, if (filled) FontWeight.Bold else null,
                withOctave = false, resources = LocalResources.current
            ),
            fontSize = fontSize,
            fontWeight = if (filled) FontWeight.Bold else null,
            color = if (filled) paper else ink,
            maxLines = 1
        )
    }
}

/** One size for every name in a set of circles: large, or as small as the longest one asks (Sol♯). */
@Composable
private fun rememberNameSize(notes: List<MusicalNote>, notePrintOptions: NotePrintOptions2, circle: Dp): TextUnit {
    val measurer = rememberTextMeasurer()
    val resources = LocalResources.current
    val density = LocalDensity.current
    val style = MaterialTheme.typography.titleLarge
    return remember(notes, notePrintOptions, circle, density, style, resources) {
        with(density) {
            val wanted = (circle * 0.42f).toSp()
            val room = (circle * 0.72f).toPx()
            val widest = notes.maxOfOrNull {
                measurer.measure(
                    it.asAnnotatedString(notePrintOptions, wanted, FontWeight.Bold, withOctave = false, resources = resources),
                    style.copy(fontSize = wanted, fontWeight = FontWeight.Bold)
                ).size.width
            } ?: 0
            if (widest <= room) wanted else wanted * (room / widest)
        }
    }
}

@Composable
private fun CheckMark() {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(14.dp, 10.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.5f)
            lineTo(size.width * 0.38f, size.height * 0.9f)
            lineTo(size.width * 0.95f, size.height * 0.08f)
        }
        drawPath(path, ink, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** While one note is held as the target: which, and how to let it go. A tap here does it too. */
@Composable
fun LockedLine(
    note: MusicalNote,
    isChromatic: Boolean,
    notePrintOptions: NotePrintOptions2,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = MaterialTheme.typography.bodyMedium
    val resources = LocalResources.current
    val text: AnnotatedString = buildAnnotatedString {
        append(resources.getString(R.string.locked_only))
        append(note.asAnnotatedString(notePrintOptions, style.fontSize, null, withOctave = true, resources = resources))
        append(resources.getString(if (isChromatic) R.string.locked_free_note else R.string.locked_free_string))
    }
    Box(modifier.heightIn(min = 40.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        TextMMD(text, style = style, textAlign = TextAlign.Center)
    }
}

/**
 * What the notes are measured by, only where it is not the usual A4 = 440 Hz in equal
 * temperament: a reader who changed one sees it here, and a tap opens it.
 */
@Composable
fun ScaleLine(
    musicalScale: MusicalScale2,
    notePrintOptions: NotePrintOptions2,
    onReferenceNoteClicked: () -> Unit,
    onTemperamentClicked: () -> Unit,
    onStretchTuningClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val decimalFormat = rememberNumberFormatter()
    val style = MaterialTheme.typography.bodyMedium
    val temperament = musicalScale.temperament
    val parts = buildList<Pair<AnnotatedString, () -> Unit>> {
        if (musicalScale.referenceFrequency != 440f) add(buildAnnotatedString {
            append(musicalScale.referenceNote.asAnnotatedString(
                notePrintOptions, style.fontSize, null, withOctave = true, resources = resources))
            append(" = ")
            append(resources.getString(R.string.hertz_str, decimalFormat.format(musicalScale.referenceFrequency)))
        } to onReferenceNoteClicked)
        if (!(temperament is Temperament3EDO && temperament.size == 12))
            add(AnnotatedString(temperament.abbreviation.value(context).ifEmpty { temperament.name.value(context) }) to
                onTemperamentClicked)
        if (musicalScale.stretchTuning.size > 0)
            add(AnnotatedString(musicalScale.stretchTuning.name.value(context)) to onStretchTuningClicked)
    }
    if (parts.isEmpty()) return
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)) {
        parts.forEach { (text, onClick) ->
            Box(Modifier.heightIn(min = 40.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
                TextMMD(text, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
