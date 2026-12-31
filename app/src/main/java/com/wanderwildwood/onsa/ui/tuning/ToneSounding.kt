package com.wanderwildwood.onsa.ui.tuning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.notenames.MusicalNote
import com.wanderwildwood.onsa.ui.notes.Note
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2

/**
 * In the readout's place while the phone is sounding a note to tune against: the note, and
 * that a tap stops it. The tuner is not listening meanwhile, so nothing here reads a pitch.
 */
@Composable
fun ToneSounding(
    note: MusicalNote,
    notePrintOptions: NotePrintOptions2,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val h = maxHeight
        val noteSize = (h.value * 0.42f).coerceIn(40f, 120f).sp
        val lineSize = (h.value * 0.12f).coerceIn(20f, 30f).sp
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Note(
                note,
                notePrintOptions = notePrintOptions,
                fontSize = noteSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                octaveScale = 0.42f
            )
            TextMMD(text = stringResource(R.string.tone_sounding), fontSize = lineSize, fontWeight = FontWeight.Bold)
            TextMMD(
                text = stringResource(R.string.tone_tap_to_stop),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
