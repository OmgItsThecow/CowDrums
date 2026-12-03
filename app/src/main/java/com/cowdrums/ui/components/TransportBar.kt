package com.cowdrums.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cowdrums.model.SoundSource
import com.cowdrums.ui.theme.CowColors
import com.cowdrums.viewmodel.DrumMachineUiState

/**
 * Clean single-row top bar matching SF Drum Machine's minimal dark hardware aesthetic:
 * [Title] | [Play/Stop] [BPM] [SoundFont] [Bluetooth MIDI] [Mixer] [Menu]
 */
@Composable
fun TransportBar(
    title: String,
    showBackArrow: Boolean,
    onBackClick: () -> Unit,
    state: DrumMachineUiState,
    onTogglePlay: () -> Unit,
    onBpmChange: (Int) -> Unit,
    onTapTempo: () -> Unit,
    onSwingChange: (Float) -> Unit,
    onOpenKitPicker: () -> Unit,
    onOpenMidiDialog: () -> Unit,
    onToggleMixer: () -> Unit,
    mixerOpen: Boolean,
    onExportWav: () -> Unit,
    onExportMidi: () -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    var showBpmDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    val hasMidiConnected = state.connectedMidiDevices.isNotEmpty()
    val hasUpdate = state.availableUpdate != null

    Surface(
        color = CowColors.SurfacePanel,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackArrow) {
                    IconButton(onClick = onBackClick, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CowColors.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }

                // Title (Preset / Mode)
                Text(
                    text = title,
                    color = CowColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (state.lowRamDegradation) {
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CowColors.AccentGreen.copy(alpha = 0.18f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ECO",
                            color = CowColors.AccentGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Subtle vertical divider (signature SF Drum Machine detail)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(1.dp)
                        .height(30.dp)
                        .background(CowColors.BorderSubtle)
                )

                // Play / Stop Triangle
                IconButton(onClick = onTogglePlay, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "Stop" else "Play",
                        tint = if (state.isPlaying) CowColors.AccentOrange else CowColors.TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // BPM stacked label (tap to open BPM / Tap Tempo / Swing dialog)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showBpmDialog = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "BPM",
                        color = CowColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 11.sp
                    )
                    Text(
                        text = "${state.bpm}",
                        color = CowColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 15.sp
                    )
                }

                // SoundFont label ("Default" or loaded .sf2 name)
                val sfLabel = when (val src = state.soundSource) {
                    is SoundSource.BuiltIn -> "Default"
                    is SoundSource.SoundFont -> src.displayName
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenKitPicker() }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (state.isLoadingSound) "..." else sfLabel,
                        color = CowColors.TextPrimary,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bluetooth / USB MIDI icon
                IconButton(onClick = onOpenMidiDialog, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth & USB MIDI",
                        tint = if (hasMidiConnected) CowColors.AccentOrange else CowColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Mixer icon
                IconButton(onClick = onToggleMixer, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Mixer",
                        tint = if (mixerOpen) CowColors.AccentOrange else CowColors.TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                // Overflow Menu (Check Updates, Bluetooth MIDI, Export WAV, Export MIDI, Load SF2)
                Box {
                    IconButton(onClick = { showOverflowMenu = true }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = if (hasUpdate) CowColors.AccentOrange else CowColors.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        containerColor = CowColors.SurfaceElevated
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (hasUpdate) "${com.cowdrums.i18n.AppStrings.updateAvailable} (v${state.availableUpdate?.version})"
                                    else "${com.cowdrums.i18n.AppStrings.checkUpdates} (v${state.currentVersion})",
                                    color = if (hasUpdate) CowColors.AccentOrange else CowColors.TextPrimary,
                                    fontWeight = if (hasUpdate) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onCheckUpdates()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(com.cowdrums.i18n.AppStrings.languageMenu, color = CowColors.TextPrimary) },
                            onClick = {
                                showOverflowMenu = false
                                onToggleLanguage()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(com.cowdrums.i18n.AppStrings.btUsbMidi, color = CowColors.AccentOrange, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showOverflowMenu = false
                                onOpenMidiDialog()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(com.cowdrums.i18n.AppStrings.chooseKit, color = CowColors.TextPrimary) },
                            onClick = {
                                showOverflowMenu = false
                                onOpenKitPicker()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(com.cowdrums.i18n.AppStrings.exportWav, color = CowColors.TextPrimary) },
                            onClick = {
                                showOverflowMenu = false
                                onExportWav()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(com.cowdrums.i18n.AppStrings.exportMidi, color = CowColors.TextPrimary) },
                            onClick = {
                                showOverflowMenu = false
                                onExportMidi()
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)
        }
    }

    if (showBpmDialog) {
        AlertDialog(
            onDismissRequest = { showBpmDialog = false },
            containerColor = CowColors.SurfacePanel,
            title = {
                Text(
                    text = com.cowdrums.i18n.AppStrings.tempoAndSwing,
                    color = CowColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onBpmChange(state.bpm - 1) }) {
                            Icon(Icons.Default.Remove, contentDescription = "-1", tint = CowColors.TextPrimary)
                        }
                        Text(
                            text = "${state.bpm} BPM",
                            color = CowColors.AccentOrange,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        IconButton(onClick = { onBpmChange(state.bpm + 1) }) {
                            Icon(Icons.Default.Add, contentDescription = "+1", tint = CowColors.TextPrimary)
                        }
                    }

                    Slider(
                        value = state.bpm.toFloat(),
                        onValueChange = { onBpmChange(it.toInt()) },
                        valueRange = 40f..240f,
                        colors = SliderDefaults.colors(
                            thumbColor = CowColors.AccentOrange,
                            activeTrackColor = CowColors.AccentOrange,
                            inactiveTrackColor = CowColors.BorderSubtle
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Swing: ${(state.swing * 100).toInt()}%", color = CowColors.TextSecondary, fontSize = 13.sp)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CowColors.AccentOrange)
                                .clickable { onTapTempo() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(com.cowdrums.i18n.AppStrings.tapTempo, color = CowColors.OnAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Slider(
                        value = state.swing,
                        onValueChange = onSwingChange,
                        valueRange = 0f..0.70f,
                        colors = SliderDefaults.colors(
                            thumbColor = CowColors.AccentOrange,
                            activeTrackColor = CowColors.AccentOrange,
                            inactiveTrackColor = CowColors.BorderSubtle
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBpmDialog = false }) {
                    Text(com.cowdrums.i18n.AppStrings.done, color = CowColors.AccentOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
