package com.wanderwildwood.onsa.ui.tuning

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.notedetection.TuningState
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.ui.notes.Note
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.notes.asAnnotatedString
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.buildAnnotatedString
import kotlin.math.abs

/** The height of the big note, its octave raised beside it, for one unit of its font size. */
private const val NOTE_HEIGHT = 1.35f

/** How far the cents scale reaches each side of the center. */
private const val SCALE_CENTS = 50

/**
 * The reading in large type, for a phone on a music stand: the note aimed at, how many cents
 * off it is and which way to turn, and a scale from -50 to +50 cents with a dot where the
 * pitch sits. It grows to fill the space it is given. When the string dies away the last
 * reading stays, so it can still be read after the note has gone, and it is plainly an old one:
 * the panel has no gray to speak of (the theme's faint ink is the full ink), so the note loses
 * its bold, the dot on the scale turns hollow, and the line says "last heard".
 */
@Composable
fun TuningReadout(
    targetNote: MusicalNote,
    cents: Int?,
    tuningState: TuningState,
    toleranceInCents: Int,
    notePrintOptions: NotePrintOptions2,
    modifier: Modifier = Modifier,
    soundingNote: MusicalNote? = null,
    keyName: String? = null
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val faint = MaterialTheme.colorScheme.outline
    val heardNow = tuningState != TuningState.Unknown
    val color = if (heardNow && cents != null) ink else faint
    val old = !heardNow && cents != null
    val inTune = cents != null && abs(cents) <= toleranceInCents

    BoxWithConstraints(modifier = modifier) {
        val h = maxHeight
        val lineSize = (h.value * 0.12f).coerceIn(20f, 30f).sp
        val scaleHeight = (h * 0.16f).coerceIn(36.dp, 64.dp)
        val sounding = soundingNote != null && keyName != null
        val line = readoutLine(cents, inTune, old)
        val hint = stringResource(R.string.readout_tap_for_graph)
        // The words come first and the note takes what they leave: at a large text size, or in a
        // wide font that breaks the hint into two lines, the hint was cut off at the bottom.
        val measurer = rememberTextMeasurer()
        val textStyle = LocalTextStyle.current
        val density = LocalDensity.current
        val width = constraints.maxWidth
        fun heightOf(text: String, style: TextStyle) =
            measurer.measure(text, style, constraints = Constraints(maxWidth = width)).size.height
        val words = heightOf(line, textStyle.copy(fontSize = lineSize, fontWeight = FontWeight.Bold)) +
            if (sounding) heightOf(line, textStyle.copy(fontSize = lineSize * 0.8f))
            else heightOf(hint, MaterialTheme.typography.bodySmall)
        val noteSize = with(density) {
            val wanted = (h.value * 0.42f).coerceIn(40f, 120f).sp
            val room = (h.toPx() - words - scaleHeight.toPx()).coerceAtLeast(0f) / NOTE_HEIGHT
            if (wanted.toPx() <= room) wanted else room.coerceAtLeast(32.dp.toPx()).toSp()
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Note(
                targetNote,
                notePrintOptions = notePrintOptions,
                fontSize = noteSize,
                fontWeight = if (old) FontWeight.Normal else FontWeight.Bold,
                color = color
            )
            // A transposing instrument: [targetNote] is the written note, and what it sounds
            // is said under it, so nobody takes the big letter for concert pitch.
            if (soundingNote != null && keyName != null) {
                val resources = LocalResources.current
                val smallSize = lineSize * 0.8f
                val sounds = remember(soundingNote, keyName, notePrintOptions, smallSize, resources) {
                    buildAnnotatedString {
                        append(resources.getString(R.string.readout_written_in, keyName))
                        append(soundingNote.asAnnotatedString(
                            notePrintOptions, smallSize, null, withOctave = true, resources = resources
                        ))
                    }
                }
                TextMMD(text = sounds, fontSize = smallSize, color = color)
            }
            TextMMD(
                text = line,
                textAlign = TextAlign.Center,
                fontSize = lineSize,
                fontWeight = if (inTune && heardNow) FontWeight.Bold else null,
                color = color
            )
            CentsScale(
                cents = cents,
                hollow = old,
                toleranceInCents = toleranceInCents,
                ink = color,
                faint = faint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(scaleHeight)
                    .padding(horizontal = 8.dp)
            )
            // With the sounding note's line in, there is no room left for the hint: it gives way.
            if (!sounding) TextMMD(
                text = hint,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = faint
            )
        }
    }
}

@Composable
private fun readoutLine(cents: Int?, inTune: Boolean, old: Boolean): String = when {
    cents == null -> stringResource(R.string.readout_listening)
    old && inTune -> stringResource(R.string.readout_last_in_tune)
    old && cents < 0 -> stringResource(R.string.readout_last_flat, abs(cents))
    old -> stringResource(R.string.readout_last_sharp, cents)
    inTune -> stringResource(R.string.readout_in_tune, if (cents == 0) "0" else "%+d".format(cents))
    cents < 0 -> stringResource(R.string.readout_flat, abs(cents))
    else -> stringResource(R.string.readout_sharp, cents)
}

/** A row of ticks from -50 to +50 cents, the tolerance as a band around the center line, and
 * a dot for the pitch; past the end of the scale the dot becomes an arrow at that end. A
 * [hollow] dot or arrow is an old reading: only its outline is drawn. */
@Composable
private fun CentsScale(
    cents: Int?,
    hollow: Boolean,
    toleranceInCents: Int,
    ink: Color,
    faint: Color,
    modifier: Modifier = Modifier
) {
    val paper = MaterialTheme.colorScheme.surface
    Canvas(modifier = modifier) {
        val midY = size.height / 2
        val left = size.height / 2
        val right = size.width - size.height / 2
        fun x(c: Float) = left + (c + SCALE_CENTS) / (2f * SCALE_CENTS) * (right - left)

        val band = toleranceInCents.coerceIn(0, SCALE_CENTS).toFloat()
        if (band > 0f) {
            drawRect(
                faint.copy(alpha = 0.35f),
                topLeft = Offset(x(-band), 0f),
                size = Size(x(band) - x(-band), size.height)
            )
        }
        drawLine(ink, Offset(left, midY), Offset(right, midY), strokeWidth = 2.dp.toPx())
        for (c in -SCALE_CENTS..SCALE_CENTS step 10) {
            val tall = when {
                c == 0 -> size.height / 2
                c % 25 == 0 -> size.height / 3
                else -> size.height / 6
            }
            drawLine(
                ink, Offset(x(c.toFloat()), midY - tall), Offset(x(c.toFloat()), midY + tall),
                strokeWidth = if (c == 0) 3.dp.toPx() else 1.5.dp.toPx()
            )
        }
        for (c in listOf(-25, 25)) {
            drawLine(
                ink, Offset(x(c.toFloat()), midY - size.height / 3),
                Offset(x(c.toFloat()), midY + size.height / 3), strokeWidth = 1.5.dp.toPx()
            )
        }

        if (cents == null)
            return@Canvas
        val r = size.height * 0.28f
        val outline = Stroke(width = 2.5.dp.toPx())
        val ground = if (hollow) paper else ink
        if (abs(cents) <= SCALE_CENTS) {
            val at = Offset(x(cents.toFloat()), midY)
            drawCircle(ground, radius = r, center = at)
            if (hollow) drawCircle(ink, radius = r - outline.width / 2, center = at, style = outline)
        } else {
            val tipX = if (cents < 0) left - r * 0.6f else right + r * 0.6f
            val backX = if (cents < 0) tipX + 2 * r else tipX - 2 * r
            val arrow = Path().apply {
                moveTo(tipX, midY)
                lineTo(backX, midY - r)
                lineTo(backX, midY + r)
                close()
            }
            drawPath(arrow, ground)
            if (hollow) drawPath(arrow, ink, style = outline)
        }
    }
}
