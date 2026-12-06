package com.cowdrums.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cowdrums.model.BuiltInKit
import com.cowdrums.model.DrumInstrument
import com.cowdrums.model.GmDrumCatalog
import com.cowdrums.model.NoteRepeatRate
import com.cowdrums.model.PadConfig
import com.cowdrums.model.PatternSlot
import com.cowdrums.ui.theme.CowColors
import kotlin.math.roundToInt

private data class PadSoundOption(
    val kit: BuiltInKit,
    val gmNote: Int,
    val label: String
)

private fun categoryGmNotesFor(instrument: DrumInstrument): List<Int> = when (instrument) {
    DrumInstrument.KICK -> listOf(36, 35)
    DrumInstrument.SNARE -> listOf(38, 40, 37)
    DrumInstrument.RIM -> listOf(37, 38, 40)
    DrumInstrument.CLAP -> listOf(39, 38, 40)
    DrumInstrument.CHH -> listOf(42, 44)
    DrumInstrument.OHH -> listOf(46, 42, 44)
    DrumInstrument.LOW_TOM -> listOf(45, 41, 43)
    DrumInstrument.MID_TOM -> listOf(47, 48, 45)
    DrumInstrument.HIGH_TOM -> listOf(50, 48, 47)
    DrumInstrument.CRASH -> listOf(49, 57, 55, 52)
    DrumInstrument.RIDE -> listOf(51, 59, 53)
    DrumInstrument.PERC -> listOf(56, 54, 75, 60, 61, 62, 63, 64, 65, 66, 69, 70, 81)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PadContextMenuDialog(
    instrument: DrumInstrument,
    config: PadConfig,
    activeKit: BuiltInKit?,
    volume: Float,
    activeSlot: PatternSlot,
    isMidiLearning: Boolean,
    onDismiss: () -> Unit,
    onAudition: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSelectPadSound: (BuiltInKit, Int) -> Unit,
    onSelectGmSound: (Int) -> Unit,
    onSelectKitOverride: (BuiltInKit) -> Unit,
    onPickCustomWav: () -> Unit,
    onResetPadSound: () -> Unit,
    onSetChokeGroup: (Int) -> Unit,
    onToggleMidiLearn: () -> Unit,
    onResetMidiNote: () -> Unit,
    onSetNoteRepeat: (NoteRepeatRate) -> Unit,
    onClearPadRow: () -> Unit,
    onFillPadEveryN: (Int) -> Unit,
    onHumanizePadRow: () -> Unit
) {
    var showSoundDropdown by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(false) }

    // All sounds for this instrument across ALL built-in kits (no kit filtering)
    val categoryNotes = remember(instrument) { categoryGmNotesFor(instrument) }
    val allCategoryOptions = remember(instrument) {
        buildList {
            for (kit in BuiltInKit.entries) {
                for (gm in categoryNotes) {
                    add(
                        PadSoundOption(
                            kit = kit,
                            gmNote = gm,
                            label = "${gm}. ${GmDrumCatalog.nameFor(gm)} · ${kit.displayName}"
                        )
                    )
                }
            }
        }
    }

    val currentNote = config.soundGmNote ?: instrument.gmNote
    val currentSoundLabel = when {
        config.customWavName != null -> "WAV: ${config.customWavName}"
        config.kitOverride != null -> "${currentNote}. ${GmDrumCatalog.nameFor(currentNote)} (${config.kitOverride.displayName})"
        else -> "${currentNote}. ${GmDrumCatalog.nameFor(currentNote)}"
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CowColors.SurfacePanel,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(10.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header: Pad title + Audition + Reset + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${instrument.displayName} settings",
                        color = CowColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onAudition, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Preview",
                            tint = CowColors.AccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onResetPadSound, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Reset Default",
                            tint = CowColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = CowColors.TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Main row: Sound dropdown (all matching sounds across all kits) + Volume slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1.15f)) {
                        Text(
                            text = "Sound",
                            color = CowColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CowColors.SurfaceCard)
                                    .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                                    .clickable { showSoundDropdown = true }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentSoundLabel,
                                    color = CowColors.TextPrimary,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = CowColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showSoundDropdown,
                                onDismissRequest = { showSoundDropdown = false },
                                modifier = Modifier
                                    .background(CowColors.SurfacePanel)
                                    .heightIn(max = 360.dp)
                            ) {
                                allCategoryOptions.forEach { opt ->
                                    val selected = config.customWavName == null &&
                                        (config.kitOverride ?: activeKit) == opt.kit &&
                                        currentNote == opt.gmNote
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = opt.label,
                                                color = if (selected) CowColors.AccentGreen else CowColors.TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showSoundDropdown = false
                                            onSelectPadSound(opt.kit, opt.gmNote)
                                        }
                                    )
                                }
                                HorizontalDivider(color = CowColors.BorderSubtle)
                                GmDrumCatalog.ALL
                                    .filter { it.note !in categoryNotes }
                                    .forEach { gm ->
                                        val selected = config.customWavName == null &&
                                            config.kitOverride == null &&
                                            currentNote == gm.note
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${gm.note}. ${gm.name}",
                                                    color = if (selected) CowColors.AccentGreen else CowColors.TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            onClick = {
                                                showSoundDropdown = false
                                                onSelectGmSound(gm.note)
                                            }
                                        )
                                    }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Velocity",
                                color = CowColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(volume * 100).roundToInt()}%",
                                color = CowColors.AccentGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Slider(
                            value = volume.coerceIn(0f, 1.4f),
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1.4f,
                            colors = SliderDefaults.colors(
                                thumbColor = CowColors.AccentGreen,
                                activeTrackColor = CowColors.AccentGreen,
                                inactiveTrackColor = CowColors.BorderSubtle
                            )
                        )
                    }
                }

                // Collapsible Advanced section (Custom WAV, Choke, MIDI, Note Repeat, Pattern)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showAdvanced = !showAdvanced }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Advanced (WAV, MIDI, Choke, Pattern)",
                        color = CowColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = if (showAdvanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (showAdvanced) {
                    HorizontalDivider(color = CowColors.BorderSubtle)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Load Custom WAV
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CowColors.SurfaceCard)
                                .border(1.dp, CowColors.AccentGreen, RoundedCornerShape(6.dp))
                                .clickable { onPickCustomWav() }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = CowColors.AccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = com.cowdrums.i18n.AppStrings.loadCustomWav,
                                color = CowColors.AccentGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Choke Group
                        Text(
                            text = "Choke Group",
                            color = CowColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0 to "None", 1 to "Grp 1", 2 to "Grp 2", 3 to "Grp 3").forEach { (grp, label) ->
                                OptionChip(
                                    label = label,
                                    selected = config.chokeGroup == grp,
                                    onClick = { onSetChokeGroup(grp) }
                                )
                            }
                        }

                        // MIDI Learn & Note Repeat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OptionChip(
                                label = if (isMidiLearning) "Tap MIDI..." else "MIDI: ${config.midiInputNote}",
                                selected = isMidiLearning,
                                onClick = onToggleMidiLearn
                            )
                            OptionChip(
                                label = "Reset MIDI",
                                selected = false,
                                onClick = onResetMidiNote
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NoteRepeatRate.entries.forEach { rate ->
                                OptionChip(
                                    label = rate.label,
                                    selected = config.noteRepeat == rate,
                                    onClick = { onSetNoteRepeat(rate) }
                                )
                            }
                        }

                        // Pattern Actions for active slot
                        Text(
                            text = "Pattern (${activeSlot.label})",
                            color = CowColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OptionChip(label = "Every 4", selected = false) { onFillPadEveryN(4); onDismiss() }
                            OptionChip(label = "Every 2", selected = false) { onFillPadEveryN(2); onDismiss() }
                            OptionChip(label = "Humanize", selected = false) { onHumanizePadRow(); onDismiss() }
                            OptionChip(label = "Clear Row", selected = false) { onClearPadRow(); onDismiss() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) CowColors.AccentGreen else CowColors.SurfaceCard)
            .border(
                1.dp,
                if (selected) CowColors.AccentGreen else CowColors.BorderSubtle,
                RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) CowColors.OnAccent else CowColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
