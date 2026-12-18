package com.wanderwildwood.onsa.ui.instruments

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.FloatingActionButtonMMD
import com.wanderwildwood.onsa.ui.PagedColumn
import com.mudita.mmd.components.snackbar.SnackbarHostMMD
import com.mudita.mmd.components.snackbar.SnackbarHostStateMMD
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.instruments.Instrument
import com.wanderwildwood.onsa.instruments.InstrumentGroup
import com.wanderwildwood.onsa.instruments.TuningFamily
import com.wanderwildwood.onsa.instruments.needsLighterStrings
import androidx.compose.ui.res.pluralStringResource
import com.wanderwildwood.onsa.ui.common.EditableListItem
import com.wanderwildwood.onsa.ui.common.ListItemTask
import com.wanderwildwood.onsa.ui.misc.TunerScaffoldWithoutBottomBar
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import kotlinx.collections.immutable.ImmutableList

/**
 * One instrument's tunings: the built-in ones first, in their usual order, then the reader's.
 *
 * Opened from the instrument's row in the instrument list. Tapping a tuning tunes to it. The
 * reader's own tunings can be edited, copied and deleted from here, the built-in ones copied,
 * and the + starts a new tuning already filed under this instrument.
 *
 * An instrument with dozens of built-in tunings (the guitar) shows their [families] first, a
 * row each that opens that family's page, and then the reader's own tunings; [tunings] then
 * holds only the reader's. A family's page is this same page with the family's name for a
 * [title] and no + ([canCreate]), since a new tuning is filed under the instrument, not a family.
 */
@Composable
fun InstrumentGroupPage(
    group: InstrumentGroup,
    tunings: ImmutableList<Instrument>,
    activeInstrument: Instrument?,
    modifier: Modifier = Modifier,
    title: String? = null,
    families: List<TuningFamily> = emptyList(),
    canCreate: Boolean = true,
    onFamilyClicked: (family: TuningFamily) -> Unit = {},
    notePrintOptions: NotePrintOptions2 = NotePrintOptions2(),
    onTuningClicked: (tuning: Instrument) -> Unit = {},
    onEditTuningClicked: (tuning: Instrument, copy: Boolean) -> Unit = { _, _ -> },
    onDeleteTuningClicked: (tuning: Instrument) -> Unit = {},
    onCreateNewTuningClicked: () -> Unit = {},
    onNavigateUpClicked: () -> Unit = {},
    snackbarHostState: SnackbarHostStateMMD = remember { SnackbarHostStateMMD() }
) {
    val context = LocalContext.current
    val maxExpectedHeightForFab = 72.dp

    TunerScaffoldWithoutBottomBar(
        modifier = modifier,
        title = title ?: stringResource(id = group.nameResource),
        onNavigateUpClicked = onNavigateUpClicked,
        showPreferenceButton = false,
        floatingActionButton = {
            if (canCreate) FloatingActionButtonMMD(onClick = onCreateNewTuningClicked) {
                Icon(
                    painter = painterResource(R.drawable.add_24px),
                    contentDescription = stringResource(R.string.cd_create_new_instrument)
                )
            }
        },
        snackbarHost = { SnackbarHostMMD(hostState = snackbarHostState) }
    ) { paddingValues ->
        val layoutDirection = LocalLayoutDirection.current
        PagedColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(paddingValues)
                // The page ends above the floating button, so it never covers the last row or its menu.
                .padding(bottom = maxExpectedHeightForFab),
            contentPadding = PaddingValues(
                start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection),
                top = paddingValues.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding()
            ),
            showCutRow = true,
        ) {
            items(families, key = { it.name }) { family ->
                EditableListItem(
                    title = {
                        TextMMD(
                            stringResource(family.nameResource),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    description = {
                        val count = family.tunings.size
                        TextMMD(
                            pluralStringResource(R.plurals.instrument_num_tunings, count, count),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            ImageVector.vectorResource(id = group.icon.resourceId),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    modifier = Modifier.clickable { onFamilyClicked(family) },
                    // Marked while the tuning in use is one of its own, as an instrument's row is.
                    isActive = family.holds(activeInstrument),
                    readOnly = true,
                    isCopyable = false,
                    hasInfo = false
                )
            }
            items(tunings, key = { it.stableId }) { tuning ->
                EditableListItem(
                    title = {
                        TextMMD(
                            tuning.getTuningNameString(context),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    description = {
                        val style = LocalTextStyle.current
                        val stringsString = remember(context, style, tuning, notePrintOptions) {
                            tuning.getStringsString(
                                context = context,
                                notePrintOptions = notePrintOptions,
                                fontSize = style.fontSize,
                                fontWeight = style.fontWeight,
                                separator = Instrument.NOTES_SEPARATOR_IN_LISTS
                            )
                        }
                        // The warning comes first. Six sharp notes, or the warning and six notes,
                        // are wider than the row: those take a second line, so nothing is cut.
                        val warning = stringResource(R.string.tuning_needs_lighter_strings)
                        val line = remember(stringsString, tuning, warning) {
                            val whole = if (tuning.needsLighterStrings())
                                buildAnnotatedString { append(warning); append(stringsString) }
                            else stringsString
                            // A note carries a zero-width or a hair space before its octave,
                            // and a line may break there: in a list the break belongs between
                            // two notes. Each stand-in is one character, so the styles still fit.
                            AnnotatedString(
                                whole.text.replace('\u200B', '\u2060').replace('\u200A', '\u202F'),
                                whole.spanStyles,
                                whole.paragraphStyles
                            )
                        }
                        TextMMD(line, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    },
                    icon = {
                        Icon(
                            ImageVector.vectorResource(id = tuning.icon.resourceId),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    modifier = Modifier.clickable { onTuningClicked(tuning) },
                    onOptionsClicked = {
                        when (it) {
                            ListItemTask.Edit -> onEditTuningClicked(tuning, false)
                            ListItemTask.Copy -> onEditTuningClicked(tuning, true)
                            ListItemTask.Delete -> onDeleteTuningClicked(tuning)
                            ListItemTask.Info -> {}
                        }
                    },
                    isActive = activeInstrument?.stableId == tuning.stableId,
                    readOnly = tuning.isPredefined(),
                    isCopyable = true,
                    hasInfo = false
                )
            }
        }
    }
}
