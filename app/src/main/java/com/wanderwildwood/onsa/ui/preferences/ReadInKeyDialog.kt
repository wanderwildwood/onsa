package com.wanderwildwood.onsa.ui.preferences

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.notenames.ReadInKey
import com.wanderwildwood.onsa.ui.PagedColumn
import com.wanderwildwood.onsa.ui.theme.EInkAlertDialog

/** Room for the four keys. */
private val KEY_ROWS = 236.dp

/** Which key the chromatic tuner names notes in: concert pitch, or a transposing instrument's. */
@Composable
fun ReadInKeyDialog(
    initialKey: ReadInKey,
    onKeyChanged: (key: ReadInKey) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {}
) {
    var key by remember { mutableStateOf(initialKey) }

    EInkAlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            OutlinedButtonMMD(
                onClick = { onKeyChanged(key) },
                modifier = Modifier.fillMaxWidth(),
            ) { TextMMD(stringResource(id = R.string.done)) }
        },
        dismissButton = {
            OutlinedButtonMMD(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) { TextMMD(stringResource(id = R.string.abort)) }
        },
        title = { TextMMD(stringResource(id = R.string.read_in_key)) },
        text = {
            // Paged, not scrolled, and no taller than the screen leaves under the title and
            // over the two buttons, as the windowing dialog's list is.
            PagedColumn(modifier = Modifier.heightIn(max = minOf(KEY_ROWS, dialogListRoom())).selectableGroup()) {
                for (k in ReadInKey.entries) {
                    item {
                        RadioButtonLine(
                            selected = k == key,
                            stringRes = k.choiceResource,
                            onClick = { key = k }
                        )
                    }
                }
            }
        },
    )
}
