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
package com.wanderwildwood.onsa.ui.misc

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.onsa.ui.theme.TopAppBarMMD
import com.wanderwildwood.onsa.R
import com.wanderwildwood.onsa.musicalscale.MusicalScale2
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions
import com.wanderwildwood.onsa.ui.notes.NotePrintOptions2
import com.wanderwildwood.onsa.ui.theme.TunerTheme

private enum class NavigationIconState{
    Off, Arrow, Clear
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TunerScaffold(
    modifier: Modifier = Modifier,
    canNavigateUp: Boolean = true,
    onNavigateUpClicked: () -> Unit = {},
    showPreferenceButton: Boolean = true,
    onPreferenceButtonClicked: () -> Unit = {},
    title: String = stringResource(id = R.string.app_name),
    titleContent: (@Composable () -> Unit)? = null, // in place of the title's text
    defaultModeTools: @Composable (RowScope.() -> Unit) = {}, // tools extra to preference in non-action mode
    actionModeActive: Boolean = false,
    actionModeTitle: String = "",
    actionModeTools: @Composable (RowScope.() -> Unit) = {},
    onActionModeFinishedClicked: () -> Unit = {},
    showBottomBar: Boolean = true,
    onSharpFlatClicked: () -> Unit = {},
    onTemperamentClicked: () -> Unit = {},
    onReferenceNoteClicked: () -> Unit = {},
    onStretchTuningClicked: () -> Unit = {},
    musicalScale: MusicalScale2 = MusicalScale2.createTestEdo12(),
    notePrintOptions: NotePrintOptions2 = NotePrintOptions2(),
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionBarPosition: FabPosition = FabPosition.End,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBarMMD(
                title = {
                    if (actionModeActive)
                        TextMMD(actionModeTitle)
                    else if (titleContent != null)
                        titleContent()
                    else
                        TextMMD(title)
                },
                navigationIcon = {
                    val state = when {
                        actionModeActive -> NavigationIconState.Clear
                        canNavigateUp -> NavigationIconState.Arrow
                        else -> NavigationIconState.Off
                    }
                    when (state) {
                        NavigationIconState.Clear -> {
                            IconButton(onClick = onActionModeFinishedClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.close_24px),
                                    stringResource(R.string.cd_close)
                                )
                            }
                        }
                        NavigationIconState.Arrow -> {
                            IconButton(onClick = onNavigateUpClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.arrow_back_24px),
                                    stringResource(R.string.cd_back)
                                )
                            }

                        }
                        NavigationIconState.Off -> {}}
                },
                actions = {
                    if (actionModeActive) {
                        actionModeTools()
                    } else {
                        defaultModeTools()
                        if (showPreferenceButton) {
                            IconButton(onClick = onPreferenceButtonClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.settings_24px),
                                    contentDescription = stringResource(R.string.cd_settings),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                QuickSettingsBar(
                    musicalScale = musicalScale,
                    notePrintOptions = notePrintOptions,
                    onSharpFlatClicked = onSharpFlatClicked,
                    onTemperamentClicked = onTemperamentClicked,
                    onReferenceNoteClicked = onReferenceNoteClicked,
                    onStretchTuningClicked = onStretchTuningClicked
                )
            }
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionBarPosition,
        snackbarHost = snackbarHost
    ) { paddingValues ->
        content(paddingValues)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TunerScaffoldWithoutBottomBar(
    modifier: Modifier = Modifier,
    canNavigateUp: Boolean = true,
    onNavigateUpClicked: () -> Unit = {},
    showPreferenceButton: Boolean = true,
    onPreferenceButtonClicked: () -> Unit = {},
    title: String = stringResource(id = R.string.app_name),
    defaultModeTools: @Composable (RowScope.() -> Unit) = {}, // tools extra to preference in non-action mode
    actionModeActive: Boolean = false,
    actionModeTitle: String = "",
    actionModeTools: @Composable (RowScope.() -> Unit) = {},
    onActionModeFinishedClicked: () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionBarPosition: FabPosition = FabPosition.End,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBarMMD(
                title = {
                    if (actionModeActive)
                        TextMMD(actionModeTitle)
                    else
                        TextMMD(title)
                },
                navigationIcon = {
                    val state = when {
                        actionModeActive -> NavigationIconState.Clear
                        canNavigateUp -> NavigationIconState.Arrow
                        else -> NavigationIconState.Off
                    }
                    when (state) {
                        NavigationIconState.Clear -> {
                            IconButton(onClick = onActionModeFinishedClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.close_24px),
                                    stringResource(R.string.cd_close)
                                )
                            }
                        }
                        NavigationIconState.Arrow -> {
                            IconButton(onClick = onNavigateUpClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.arrow_back_24px),
                                    stringResource(R.string.cd_back)
                                )
                            }

                        }
                        NavigationIconState.Off -> {}}
                },
                actions = {
                    if (actionModeActive) {
                        actionModeTools()
                    } else {
                        defaultModeTools()
                        if (showPreferenceButton) {
                            IconButton(onClick = onPreferenceButtonClicked) {
                                Icon(
                                    painter = painterResource(R.drawable.settings_24px),
                                    contentDescription = stringResource(R.string.cd_settings),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            )
        },
        // 3 dp above the Scaffold's own 16, so the add button sits at the height of Messaging's
        // pencil, which rests on a 3 dp rule (23 Nov 2026).
        floatingActionButton = { Box(Modifier.padding(bottom = 3.dp)) { floatingActionButton() } },
        floatingActionButtonPosition = floatingActionBarPosition,
        snackbarHost = snackbarHost
    ) { paddingValues ->
        content(paddingValues)
    }
}


@Preview(widthDp = 300, heightDp = 500)
@Composable
private fun TunerScaffoldPreview() {
    TunerTheme {
        var actionMode by remember { mutableStateOf(false) }
        var showBottomBar by remember { mutableStateOf(true) }

        TunerScaffold(
            actionModeActive = actionMode,
            actionModeTools = {
                IconButton(onClick = { }) {
                    Icon(
                        painter = painterResource(R.drawable.edit_24px),
                        contentDescription = "edit"
                    )
                }
                IconButton(onClick = { }) {
                    Icon(
                        painter = painterResource(R.drawable.add_24px),
                        contentDescription = "build"
                    )
                }
            },
            actionModeTitle = "Edit",
            onActionModeFinishedClicked = { actionMode = false },
            showBottomBar = showBottomBar
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues)) {
                ButtonMMD(onClick = { actionMode = !actionMode }) {
                    TextMMD(
                        "EnableAction",
                    )
                }
                ButtonMMD(onClick = { showBottomBar = !showBottomBar }) {
                    TextMMD(
                        "Show bottom bar",
                    )
                }
            }
        }
    }
}
/** The door to the metronome, beside the cog in the tuner's top bar. */
@Composable
fun MetronomeButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.ic_metronome),
            contentDescription = stringResource(R.string.cd_metronome),
            modifier = Modifier.size(22.dp),
        )
    }
}
