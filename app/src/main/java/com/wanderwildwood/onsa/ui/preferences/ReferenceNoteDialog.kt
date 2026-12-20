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
package com.wanderwildwood.onsa.ui.preferences

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.wanderwildwood.onsa.ui.PagedColumn
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.text_field.TextFieldMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.preferences.PreferenceResources
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.ui.misc.rememberNumberFormatter
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.notes.NoteSelector
import com.wanderwildwood.onsa.ui.theme.EInkAlertDialog
import com.wanderwildwood.onsa.ui.theme.TunerTheme
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.ParsePosition
import kotlin.math.ceil
import kotlin.math.floor

/** Parse a string, which is allowed to have white spaces.
 * @param string String to be parsed.
 * @return String as float of null if failed.
 */
private fun DecimalFormat.toFloatOrNull(string: String): Float? {
    return try {
        val trimmed = string.trim()
        val position = ParsePosition(0)
        val result = this.parse(trimmed, position)?.toFloat()
        if (position.index == trimmed.length)
            result
        else
            null
    } catch (ex: Exception) {
        null
    }
}

/** Range which the reference frequency of a note may have, scaled from the pitch the note has in
 * standard tuning (A = 440 Hz): A allows 350 to 500 Hz. Low enough for French Baroque (A = 392) and
 * the lower early-music pitches below it, high enough for Venetian and Chorton (around 466).
 * @param standardFrequency Frequency of the note when the default reference note has 440 Hz.
 * @return Allowed frequencies, both ends included.
 */
fun referenceFrequencyRange(standardFrequency: Float): ClosedFloatingPointRange<Float> {
    return (standardFrequency * 350f / 440f)..(standardFrequency * 500f / 440f)
}

/** Interface for frequency detector as used by the RereferenceNoteDialog. */
interface ReferenceNoteDialogFrequencyDetector {
    /** The currently detected frequency or 0f if no frequency is detected yet. */
    val detectedFrequency: FloatState
    /** Start detecting frequencies. */
    fun startFrequencyDetection()
    /** Pause detecting frequencies. */
    fun stopFrequencyDetection()
}

/** Dialog for setting reference notes.
 * @param initialState Musical scale from where we take the initial state when opening the dialog.
 * @param onReferenceNoteChange Callback when the reference note is changed. This is called, when
 *   "confirm" is clicked.
 * @param notePrintOptions How to print the notes.
 * @param frequencyDetector Frequency detector which is used, when the reference frequency should
 *   be detected.
 * @param modifier Modifier.
 * @param warning A warning message which is printed on the dialog or null if no warning message
 *   should be printed. This is e.g. meant if a note scale is changed and we need to reset the
 *   reference note with a valid note, here we can show a message, that we need to reset the note.
 * @param onDismiss Callback when "dismiss" is clicked.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ReferenceNoteDialog(
    initialState: MusicalScale2,
    onReferenceNoteChange: (modifiedState: MusicalScale2) -> Unit,
    notePrintOptions: NotePrintOptions2,
    frequencyDetector: ReferenceNoteDialogFrequencyDetector,
    modifier: Modifier = Modifier,
    warning: String? = null,
    onDismiss: () -> Unit = {}
) {
    var selectedNoteIndex by rememberSaveable { mutableIntStateOf(
        (initialState.getNoteIndex2(initialState.referenceNote) - initialState.noteIndexBegin)
            .coerceIn(0, initialState.noteIndexEnd - initialState.noteIndexBegin - 1)
    ) }
    val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        LocalConfiguration.current.locales[0]
    } else {
        LocalConfiguration.current.locale
    }
    val decimalFormat = rememberNumberFormatter()
    var frequencyAsString by rememberSaveable {
        mutableStateOf(decimalFormat.format(initialState.referenceFrequency))
    }
    val numberFormat = remember(locale) {
        NumberFormat.getNumberInstance(locale) as DecimalFormat
    }
    val validFrequencyString by remember { derivedStateOf {
        numberFormat.toFloatOrNull(frequencyAsString) != null
    }}
    val validFrequencyPositive by remember { derivedStateOf {
        (numberFormat.toFloatOrNull(frequencyAsString) ?: 1.0f) > 0.0f
    }}
    // What the selected note is in standard tuning, seen from the note scale which we got.
    val allowedRange by remember(initialState) { derivedStateOf {
        val defaultNote = initialState.temperament.noteNames(initialState.rootNote).defaultReferenceNote
        val defaultIndex = initialState.getNoteIndex2(defaultNote)
        val selectedFrequency = initialState.getNoteFrequency(selectedNoteIndex + initialState.noteIndexBegin)
        val defaultFrequency = if (defaultIndex in initialState.noteIndexBegin until initialState.noteIndexEnd)
            initialState.getNoteFrequency(defaultIndex)
        else
            0f
        if (defaultFrequency > 0f && selectedFrequency > 0f)
            referenceFrequencyRange(440f * selectedFrequency / defaultFrequency)
        else
            referenceFrequencyRange(440f)
    }}
    val validFrequencyInRange by remember { derivedStateOf {
        val value = numberFormat.toFloatOrNull(frequencyAsString)
        value == null || value <= 0f || value in allowedRange
    }}
    val frequencyOk = validFrequencyString && validFrequencyPositive && validFrequencyInRange
    val confirm = {
        val note = initialState.getNote(selectedNoteIndex + initialState.noteIndexBegin)
        onReferenceNoteChange(
            initialState.copy(
                _referenceNote = note,
                referenceFrequency = numberFormat.toFloatOrNull(frequencyAsString)
                    ?: initialState.referenceFrequency
            )
        )
    }
    var frequencyDetectorStarted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val permission = rememberPermissionState(permission = Manifest.permission.RECORD_AUDIO)
    val permissionGranted by remember { derivedStateOf { permission.status.isGranted }}

    LifecycleResumeEffect(permissionGranted) {
        if (frequencyDetectorStarted && permissionGranted)
           frequencyDetector.startFrequencyDetection()
        onPauseOrDispose { frequencyDetector.stopFrequencyDetection() }
    }

    EInkAlertDialog(
        onDismissRequest = onDismiss,
        // Done sits right under the frequency field (below), so the keyboard cannot cover it.
        confirmButton = {},
        dismissButton = {
            OutlinedButtonMMD(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) { TextMMD(stringResource(id = R.string.abort)) }
        },
        title = {
            TextMMD(stringResource(id = R.string.reference_frequency))
        },
        text = {
            // Paged, not scrolled: a page turns on whole rows. The list is as tall as its rows when
            // they all fit (the page bar then stays away), and no taller than the screen leaves.
            val listState = rememberLazyListState()
            val room = dialogListRoom()
            val density = LocalDensity.current
            val fitted by remember(listState) { derivedStateOf {
                val info = listState.layoutInfo
                rowsHeight(
                    info.visibleItemsInfo.map { RowExtent(it.index, it.offset, it.size) },
                    rowCount = info.totalItemsCount - 1, // the last item is the list's own blank tail
                    viewportEnd = info.viewportEndOffset,
                )
            }}
            val listHeight = fitted?.let { with(density) { it.toDp() } }?.coerceAtMost(room) ?: room
            PagedColumn(modifier = Modifier.height(listHeight), state = listState) {
                // Only when there is one: an empty first row (no height) is skipped by the list, which
                // then thinks it is past its first page and shows a Previous arrow that does nothing.
                warning?.let {
                    item {
                        TextMMD(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
                item {
                    NoteSelector(
                        selectedIndex = selectedNoteIndex,
                        musicalScale = initialState,
                        notePrintOptions = notePrintOptions,
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        onIndexChanged = { selectedNoteIndex = it }
                    )
                }
                item {
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }
                item {
                    TextFieldMMD(
                        value = frequencyAsString,
                        onValueChange = { frequencyAsString = it },
                        label = { TextMMD(stringResource(id = R.string.frequency))},
                        suffix = { TextMMD(stringResource(id = R.string.hertz_str, ""))},
                        isError = !frequencyOk,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            if (frequencyOk) {
                                focusManager.clearFocus()
                                confirm()
                            }
                        }),
                        modifier = Modifier.fillMaxWidth(),
                        supportingText = if (!validFrequencyString) {
                            { TextMMD(stringResource(R.string.input_is_no_number))}
                        } else if (!validFrequencyPositive) {
                            { TextMMD(stringResource(R.string.value_must_be_larger_zero))}
                        } else if (!validFrequencyInRange) {
                            { TextMMD(stringResource(
                                R.string.frequency_out_of_range,
                                decimalFormat.format(ceil(allowedRange.start)),
                                decimalFormat.format(floor(allowedRange.endInclusive))
                            ))}
                        } else {
                            null
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButtonMMD(
                        onClick = confirm,
                        enabled = frequencyOk,
                        modifier = Modifier.fillMaxWidth(),
                    ) { TextMMD(stringResource(id = R.string.done)) }
                }
                if (permissionGranted) item {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (frequencyDetectorStarted) {
                        Row {
                            OutlinedButtonMMD(
                                onClick = {
                                    frequencyAsString = "%.2f".format(locale, frequencyDetector.detectedFrequency.floatValue)
                                },
                                modifier = Modifier.weight(1f),
                                enabled = frequencyDetector.detectedFrequency.floatValue != 0f
                            ) {
                                TextMMD(stringResource(
                                    R.string.hertz_str,
                                    "%.2f".format(locale, frequencyDetector.detectedFrequency.floatValue))
                                )
                            }
                            IconButton(
                                onClick = {
                                    frequencyDetectorStarted = false
                                    frequencyDetector.stopFrequencyDetection()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.close_24px),
                                    contentDescription = stringResource(R.string.cd_stop_frequency_detection)
                                )
                            }
                        }
                    } else {
                        OutlinedButtonMMD(
                            onClick = {
                                if (!frequencyDetectorStarted) {
                                    frequencyDetectorStarted = true
                                    frequencyDetector.startFrequencyDetection()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextMMD(stringResource(R.string.detect_frequency))
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                item {
                    OutlinedButtonMMD(
                        onClick = {
                            val note = initialState.temperament.noteNames(initialState.rootNote).defaultReferenceNote
                            selectedNoteIndex = (initialState.getNoteIndex2(note) - initialState.noteIndexBegin)
                                .coerceIn(0, initialState.noteIndexEnd - initialState.noteIndexBegin - 1)
                            frequencyAsString = decimalFormat.format(PreferenceResources.ReferenceFrequencyDefault)
                        },
                        modifier = Modifier.fillMaxWidth()
                        ) {
                        TextMMD(stringResource(id = R.string.set_default))
                    }
                }
            }
        },
    )
}

/** A row of a list as laid out: its index, where it starts and how tall it is, in pixels. */
internal data class RowExtent(val index: Int, val offset: Int, val size: Int)

/**
 * The height of rows 0 until [rowCount] when every one of them is laid out whole above
 * [viewportEnd]; null when some are not (the list then needs all the room it has).
 */
internal fun rowsHeight(rows: List<RowExtent>, rowCount: Int, viewportEnd: Int): Int? {
    if (rowCount <= 0) return null
    val real = rows.filter { it.index < rowCount }
    if (real.size != rowCount || real.first().index != 0 || real.first().offset < 0) return null
    val end = real.last().offset + real.last().size
    return if (end <= viewportEnd) end else null
}

private class TestReferenceNoteDialogFrequencyDetector : ReferenceNoteDialogFrequencyDetector {
    private val _detectedFrequency = mutableFloatStateOf(443.0f)
    override val detectedFrequency: FloatState get() = _detectedFrequency
    override fun startFrequencyDetection() {}
    override fun stopFrequencyDetection() {}
}

@Preview(widthDp = 300, heightDp = 500)
@Composable
private fun ReferenceNoteDialogTest() {
    TunerTheme {
        val state = remember { MusicalScale2.createTestEdo12() }
        val notePrintOptions = remember { NotePrintOptions2() }
        ReferenceNoteDialog(
            state,
            notePrintOptions = notePrintOptions,
            frequencyDetector = TestReferenceNoteDialogFrequencyDetector(),
            onReferenceNoteChange = { }
        )
    }
}
