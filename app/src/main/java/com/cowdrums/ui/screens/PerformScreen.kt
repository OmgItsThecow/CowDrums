package com.cowdrums.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cowdrums.model.BuiltInKit
import com.cowdrums.model.DrumInstrument
import com.cowdrums.model.GmDrumCatalog
import com.cowdrums.model.NoteRepeatRate
import com.cowdrums.model.PadConfig
import com.cowdrums.model.PadGridLayout
import com.cowdrums.model.PatternSlot
import com.cowdrums.model.SoundSource
import com.cowdrums.ui.components.PadContextMenuDialog
import com.cowdrums.ui.theme.CowColors
import com.cowdrums.viewmodel.DrumMachineUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Minimalist drum pad screen modeled directly after SF Drum Machine:
 * - < 8. ROOM > kit switcher bar
 * - Compact tool strip (Clear, A/B/FILL, /16, Metronome, Rec dot, Grid Layout, Edit Pads)
 * - Configurable dark charcoal pad grid (4x3, 3x4, 2x4, 2x2, 1x1, etc.) with Spellchord draw-phase highlight
 */
@Composable
fun PerformScreen(
    state: DrumMachineUiState,
    stepFlow: StateFlow<Int>,
    padFlashEvents: SharedFlow<DrumInstrument>,
    onTriggerPad: (DrumInstrument, Float) -> Unit,
    onSelectSlot: (PatternSlot) -> Unit,
    onTriggerFill: () -> Unit,
    onToggleMetronome: () -> Unit,
    onToggleLiveRecord: () -> Unit,
    onClearSlot: () -> Unit,
    onPrevKit: () -> Unit,
    onNextKit: () -> Unit,
    onOpenKitPicker: () -> Unit,
    onSelectPadGridLayout: (PadGridLayout) -> Unit,
    onStepPadGridPage: (Int) -> Unit,
    onSelectPadGmSound: (DrumInstrument, Int) -> Unit,
    onSelectPadKitOverride: (DrumInstrument, BuiltInKit) -> Unit,
    onSelectPadSound: (DrumInstrument, BuiltInKit, Int) -> Unit,
    onSetPadVolume: (DrumInstrument, Float) -> Unit,
    onPickCustomWavForPad: (DrumInstrument) -> Unit,
    onResetPadSound: (DrumInstrument) -> Unit,
    onSetPadChokeGroup: (DrumInstrument, Int) -> Unit,
    onStartMidiLearn: (DrumInstrument) -> Unit,
    onCancelMidiLearn: () -> Unit,
    onResetPadMidiNote: (DrumInstrument) -> Unit,
    onSetPadNoteRepeat: (DrumInstrument, NoteRepeatRate) -> Unit,
    onClearPadRow: (DrumInstrument) -> Unit,
    onFillPadEveryN: (DrumInstrument, Int) -> Unit,
    onHumanizePadRow: (DrumInstrument) -> Unit
) {
    var contextMenuPad by remember { mutableStateOf<DrumInstrument?>(null) }
    var editPadsMode by remember { mutableStateOf(false) }
    var showLayoutMenu by remember { mutableStateOf(false) }
    val activePattern = state.activePreset.patternFor(state.playingSlot)
    val latestPattern by rememberUpdatedState(activePattern)
    val latestIsPlaying by rememberUpdatedState(state.isPlaying)

    val padAnimMap = remember {
        DrumInstrument.ALL.associateWith { Animatable(0f) }
    }
    val flashScope = rememberCoroutineScope()
    val padJobs = remember { HashMap<DrumInstrument, Job>(16) }

    fun triggerPadFlash(inst: DrumInstrument) {
        val anim = padAnimMap[inst] ?: return
        padJobs[inst]?.cancel()
        padJobs[inst] = flashScope.launch {
            anim.snapTo(1f)
            anim.animateTo(0f, animationSpec = tween(durationMillis = 85, easing = FastOutLinearInEasing))
        }
    }

    LaunchedEffect(padFlashEvents) {
        padFlashEvents.collect { inst ->
            triggerPadFlash(inst)
        }
    }

    LaunchedEffect(stepFlow) {
        stepFlow.collect { step ->
            if (latestIsPlaying && step >= 0) {
                val pat = latestPattern
                for (inst in DrumInstrument.ALL) {
                    if (pat.velocityAt(inst, step) > 0) {
                        triggerPadFlash(inst)
                    }
                }
            }
        }
    }
    val kitTitle = when (val src = state.soundSource) {
        is SoundSource.BuiltIn -> "${src.kit.sf2Preset}. ${src.kit.displayName.uppercase()}"
        is SoundSource.SoundFont -> "${src.preset}. ${src.presetName.uppercase()}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CowColors.BgDark)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Framed Kit Switcher + Tool Strip container (exact SF Drum Machine layout)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CowColors.SurfaceCard)
                .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(8.dp))
        ) {
            // <  8. ROOM  > Kit Switcher Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPrevKit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Kit",
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = kitTitle,
                    color = CowColors.AccentOrange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenKitPicker() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                IconButton(onClick = onNextKit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Kit",
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)

            // Minimal Tool Strip: Trash | A | B | FILL | /16 | Metronome | Rec Dot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onClearSlot, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear",
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                MinimalSlotChip(
                    label = "A",
                    active = state.playingSlot == PatternSlot.MAIN_A && !state.fillActive,
                    onClick = { onSelectSlot(PatternSlot.MAIN_A) }
                )
                MinimalSlotChip(
                    label = "B",
                    active = state.playingSlot == PatternSlot.VAR_B && !state.fillActive,
                    onClick = { onSelectSlot(PatternSlot.VAR_B) }
                )
                MinimalSlotChip(
                    label = "FILL",
                    active = state.fillActive,
                    onClick = onTriggerFill
                )

                Text(
                    text = "/${activePattern.stepCount}",
                    color = CowColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                IconButton(onClick = onToggleMetronome, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Metronome",
                        tint = if (state.metronomeEnabled) CowColors.AccentOrange else CowColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Minimal Record Dot
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { onToggleLiveRecord() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(if (state.liveRecordEnabled) CowColors.AccentRed else CowColors.TextSecondary)
                    )
                }

                // Grid Layout Picker (4x3, 3x4, 2x4, 2x2, 1x1, etc.)
                Box {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CowColors.SurfaceElevated)
                            .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                            .clickable { showLayoutMenu = true }
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = state.padGridLayout.label,
                            color = CowColors.AccentGreen,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    DropdownMenu(
                        expanded = showLayoutMenu,
                        onDismissRequest = { showLayoutMenu = false },
                        containerColor = CowColors.SurfaceElevated
                    ) {
                        PadGridLayout.entries.forEach { layoutOption ->
                            val selected = layoutOption == state.padGridLayout
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${layoutOption.label}  (${layoutOption.perPage} ${if (layoutOption.perPage == 1) "pad" else "pads"})",
                                        color = if (selected) CowColors.AccentGreen else CowColors.TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    showLayoutMenu = false
                                    onSelectPadGridLayout(layoutOption)
                                }
                            )
                        }
                    }
                }

                // Intentional Pad Edit Mode toggle
                IconButton(
                    onClick = { editPadsMode = !editPadsMode },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (editPadsMode) CowColors.AccentGreen else Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Edit Pad Options",
                        tint = if (editPadsMode) CowColors.OnAccent else CowColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        val padOrder = listOf(
            DrumInstrument.KICK, DrumInstrument.SNARE, DrumInstrument.CHH, DrumInstrument.OHH,
            DrumInstrument.HIGH_TOM, DrumInstrument.MID_TOM, DrumInstrument.LOW_TOM, DrumInstrument.RIDE,
            DrumInstrument.RIM, DrumInstrument.CLAP, DrumInstrument.CRASH, DrumInstrument.PERC
        )

        val layout = state.padGridLayout
        val perPage = layout.perPage.coerceAtLeast(1)
        val totalPages = ((padOrder.size + perPage - 1) / perPage).coerceAtLeast(1)
        val safePage = state.padGridPage.coerceIn(0, totalPages - 1)
        val visiblePads = padOrder.drop(safePage * perPage).take(perPage)

        if (totalPages > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CowColors.SurfaceCard)
                    .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onStepPadGridPage(-1) },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Pad Bank",
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "BANK ${safePage + 1} / $totalPages  (${visiblePads.firstOrNull()?.displayName ?: ""}${if (visiblePads.size > 1) " – ${visiblePads.last().displayName}" else ""})",
                    color = CowColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(
                    onClick = { onStepPadGridPage(1) },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Pad Bank",
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        val iconSize = when {
            perPage <= 2 -> 56.dp
            perPage <= 4 -> 46.dp
            perPage <= 8 -> 38.dp
            else -> 32.dp
        }
        val labelSize = when {
            perPage <= 2 -> 17.sp
            perPage <= 4 -> 14.sp
            perPage <= 8 -> 13.sp
            else -> 12.sp
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val rowsList = visiblePads.chunked(layout.cols)
            rowsList.forEach { rowPads ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rowPads.forEach { inst ->
                        val cfg = state.padConfigs[inst] ?: PadConfig(
                            chokeGroup = inst.chokeGroup,
                            midiInputNote = inst.gmNote
                        )
                        MinimalDrumPad(
                            instrument = inst,
                            config = cfg,
                            bpm = state.bpm,
                            flashAnim = padAnimMap.getValue(inst),
                            isMidiLearning = state.midiLearnInstrument == inst,
                            iconSize = iconSize,
                            labelSize = labelSize,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            onHit = { vel ->
                                if (editPadsMode) {
                                    editPadsMode = false
                                    contextMenuPad = inst
                                } else {
                                    onTriggerPad(inst, vel)
                                }
                            },
                            onOpenMenu = { contextMenuPad = inst }
                        )
                    }
                    repeat((layout.cols - rowPads.size).coerceAtLeast(0)) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    val menuInst = contextMenuPad
    if (menuInst != null) {
        val cfg = state.padConfigs[menuInst] ?: PadConfig(
            chokeGroup = menuInst.chokeGroup,
            midiInputNote = menuInst.gmNote
        )
        val activeKit = (state.soundSource as? SoundSource.BuiltIn)?.kit
        val padVolume = state.mixer[menuInst]?.volume ?: 0.85f
        PadContextMenuDialog(
            instrument = menuInst,
            config = cfg,
            activeKit = activeKit,
            volume = padVolume,
            activeSlot = state.selectedSlot,
            isMidiLearning = state.midiLearnInstrument == menuInst,
            onDismiss = {
                if (state.midiLearnInstrument == menuInst) onCancelMidiLearn()
                contextMenuPad = null
            },
            onAudition = { onTriggerPad(menuInst, 0.92f) },
            onVolumeChange = { vol -> onSetPadVolume(menuInst, vol) },
            onSelectPadSound = { kit, gm -> onSelectPadSound(menuInst, kit, gm) },
            onSelectGmSound = { gm -> onSelectPadGmSound(menuInst, gm) },
            onSelectKitOverride = { kit -> onSelectPadKitOverride(menuInst, kit) },
            onPickCustomWav = { onPickCustomWavForPad(menuInst) },
            onResetPadSound = { onResetPadSound(menuInst) },
            onSetChokeGroup = { grp -> onSetPadChokeGroup(menuInst, grp) },
            onToggleMidiLearn = {
                if (state.midiLearnInstrument == menuInst) onCancelMidiLearn()
                else onStartMidiLearn(menuInst)
            },
            onResetMidiNote = { onResetPadMidiNote(menuInst) },
            onSetNoteRepeat = { rate -> onSetPadNoteRepeat(menuInst, rate) },
            onClearPadRow = { onClearPadRow(menuInst) },
            onFillPadEveryN = { n -> onFillPadEveryN(menuInst, n) },
            onHumanizePadRow = { onHumanizePadRow(menuInst) }
        )
    }
}

@Composable
private fun MinimalSlotChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) CowColors.AccentGreen else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (active) CowColors.OnAccent else CowColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun MinimalDrumPad(
    instrument: DrumInstrument,
    config: PadConfig,
    bpm: Int,
    flashAnim: Animatable<Float, AnimationVector1D>,
    isMidiLearning: Boolean,
    iconSize: Dp = 34.dp,
    labelSize: TextUnit = 12.sp,
    modifier: Modifier = Modifier,
    onHit: (Float) -> Unit,
    onOpenMenu: () -> Unit
) {
    val label = when (instrument) {
        DrumInstrument.KICK -> "BD"
        DrumInstrument.SNARE -> "SN"
        DrumInstrument.CHH -> "HH"
        DrumInstrument.OHH -> "OH"
        DrumInstrument.HIGH_TOM -> "HT"
        DrumInstrument.MID_TOM -> "LMT"
        DrumInstrument.LOW_TOM -> "HFT"
        DrumInstrument.RIDE -> "RD"
        DrumInstrument.RIM -> "RM"
        DrumInstrument.CLAP -> "CL"
        DrumInstrument.CRASH -> "CR"
        DrumInstrument.PERC -> "CB"
    }

    val subtitle = when {
        isMidiLearning -> "MIDI LEARN..."
        config.customWavName != null -> config.customWavName
        config.kitOverride != null -> config.kitOverride.displayName
        config.soundGmNote != null && config.soundGmNote != instrument.gmNote -> GmDrumCatalog.nameFor(config.soundGmNote)
        else -> null
    }

    val scope = rememberCoroutineScope()
    val latestRepeat by rememberUpdatedState(config.noteRepeat)
    val latestBpm by rememberUpdatedState(bpm)
    val latestOnHit by rememberUpdatedState(onHit)
    val latestOnOpenMenu by rememberUpdatedState(onOpenMenu)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .drawBehind {
                val cornerRadius = 6.dp.toPx()
                val corner = CornerRadius(cornerRadius, cornerRadius)
                val flash = flashAnim.value
                drawRoundRect(
                    color = if (isMidiLearning) {
                        CowColors.AccentGreen.copy(alpha = 0.18f)
                    } else {
                        CowColors.SurfaceCard
                    },
                    cornerRadius = corner
                )
                if (flash > 0.01f && !isMidiLearning) {
                    drawRoundRect(
                        color = CowColors.AccentGreen.copy(alpha = 0.14f * flash),
                        cornerRadius = corner
                    )
                }
                val borderColor = when {
                    isMidiLearning -> CowColors.AccentGreen
                    flash > 0.01f -> CowColors.AccentGreen.copy(alpha = 0.25f + 0.75f * flash)
                    else -> CowColors.BorderSubtle
                }
                val strokeWidth = if (isMidiLearning || flash > 0.05f) 1.5.dp.toPx() else 1.dp.toPx()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = corner,
                    style = Stroke(width = strokeWidth)
                )
            }
            .pointerInput(instrument) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val isRightClick = currentEvent.buttons.isSecondaryPressed
                    if (isRightClick) {
                        down.consume()
                        latestOnOpenMenu()
                        waitForUpOrCancellation()
                    } else {
                        val relY = (down.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val vel = 0.50f + relY * 0.50f
                        latestOnHit(vel)

                        val rate = latestRepeat
                        val repeatJob = if (rate != NoteRepeatRate.OFF) {
                            scope.launch {
                                val intervalMs = ((60_000.0 / latestBpm.coerceIn(40, 240)) / rate.beatsDivisor)
                                    .toLong().coerceAtLeast(35L)
                                while (true) {
                                    delay(intervalMs)
                                    latestOnHit(vel)
                                }
                            }
                        } else null

                        waitForUpOrCancellation()
                        repeatJob?.cancel()
                    }
                }
            }
    ) {
        // Subtle top-left status pill (Note Repeat or custom indicator)
        if (config.noteRepeat != NoteRepeatRate.OFF || config.hasCustomSound) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (config.hasCustomSound) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(CowColors.AccentGreen)
                    )
                }
                if (config.noteRepeat != NoteRepeatRate.OFF) {
                    Text(
                        text = config.noteRepeat.label,
                        color = CowColors.AccentGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 6.dp)
        ) {
            DrumLineIcon(
                instrument = instrument,
                tint = if (isMidiLearning) CowColors.AccentGreen else CowColors.TextPrimary,
                modifier = Modifier.size(iconSize)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                color = if (isMidiLearning) CowColors.AccentGreen else CowColors.TextSecondary,
                fontSize = labelSize,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = CowColors.AccentGreen,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Crisp minimalist white line-art drum icons matching SF Drum Machine's hardware look.
 */
@Composable
private fun DrumLineIcon(
    instrument: DrumInstrument,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx())

        when (instrument) {
            DrumInstrument.KICK -> {
                // Bass drum circle + beater + two legs
                val r = w * 0.34f
                val cx = w * 0.5f
                val cy = h * 0.48f
                drawCircle(tint, radius = r, center = Offset(cx, cy), style = stroke)
                drawLine(tint, Offset(cx, cy + r), Offset(cx, cy + r * 0.15f), strokeWidth = 1.8.dp.toPx())
                drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(cx, cy + r * 0.1f))
                drawLine(tint, Offset(cx - r * 0.7f, cy + r * 0.7f), Offset(cx - r * 1.05f, cy + r * 1.1f), strokeWidth = 1.6.dp.toPx())
                drawLine(tint, Offset(cx + r * 0.7f, cy + r * 0.7f), Offset(cx + r * 1.05f, cy + r * 1.1f), strokeWidth = 1.6.dp.toPx())
            }
            DrumInstrument.SNARE -> {
                // Snare cylinder with top oval & lugs
                val left = w * 0.16f
                val right = w * 0.84f
                val top = h * 0.34f
                val bot = h * 0.68f
                drawOval(tint, Offset(left, top - h * 0.08f), Size(right - left, h * 0.18f), style = stroke)
                drawLine(tint, Offset(left, top), Offset(left, bot), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(right, top), Offset(right, bot), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(left, bot), Offset(right, bot), strokeWidth = 1.8.dp.toPx())
                for (i in 1..4) {
                    val x = left + (right - left) * (i / 5f)
                    drawLine(tint, Offset(x, top + h * 0.10f), Offset(x, bot), strokeWidth = 1.1.dp.toPx())
                }
            }
            DrumInstrument.CHH -> {
                // Closed Hi-Hat stand
                val cx = w * 0.5f
                drawLine(tint, Offset(cx, h * 0.22f), Offset(cx, h * 0.85f), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.84f, h * 0.44f), strokeWidth = 2.0.dp.toPx())
                drawLine(tint, Offset(w * 0.32f, h * 0.39f), Offset(w * 0.68f, h * 0.39f), strokeWidth = 1.4.dp.toPx())
            }
            DrumInstrument.OHH -> {
                // Open Hi-Hat (two separated cymbals on stand)
                val cx = w * 0.5f
                drawLine(tint, Offset(cx, h * 0.20f), Offset(cx, h * 0.85f), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(w * 0.16f, h * 0.37f), Offset(w * 0.84f, h * 0.37f), strokeWidth = 2.0.dp.toPx())
                drawLine(tint, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), strokeWidth = 2.0.dp.toPx())
            }
            DrumInstrument.HIGH_TOM, DrumInstrument.MID_TOM, DrumInstrument.LOW_TOM -> {
                val scale = when (instrument) {
                    DrumInstrument.HIGH_TOM -> 0.55f
                    DrumInstrument.MID_TOM -> 0.72f
                    else -> 0.82f
                }
                val halfW = (w * 0.40f) * scale
                val cx = w * 0.5f
                val top = h * 0.34f
                val bot = top + h * 0.34f * scale
                drawOval(tint, Offset(cx - halfW, top - h * 0.06f), Size(halfW * 2, h * 0.12f), style = stroke)
                drawLine(tint, Offset(cx - halfW, top), Offset(cx - halfW, bot), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(cx + halfW, top), Offset(cx + halfW, bot), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(cx - halfW, bot), Offset(cx + halfW, bot), strokeWidth = 1.8.dp.toPx())
                if (instrument == DrumInstrument.LOW_TOM) {
                    drawLine(tint, Offset(cx - halfW * 0.8f, bot), Offset(cx - halfW, bot + h * 0.14f), strokeWidth = 1.5.dp.toPx())
                    drawLine(tint, Offset(cx + halfW * 0.8f, bot), Offset(cx + halfW, bot + h * 0.14f), strokeWidth = 1.5.dp.toPx())
                }
            }
            DrumInstrument.RIDE, DrumInstrument.CRASH -> {
                // Tilted cymbal disc + bell
                drawOval(tint, Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.44f), style = stroke)
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            }
            DrumInstrument.RIM -> {
                // Crossed drumsticks
                drawLine(tint, Offset(w * 0.22f, h * 0.76f), Offset(w * 0.78f, h * 0.24f), strokeWidth = 2.0.dp.toPx())
                drawLine(tint, Offset(w * 0.22f, h * 0.24f), Offset(w * 0.78f, h * 0.76f), strokeWidth = 2.0.dp.toPx())
            }
            DrumInstrument.CLAP -> {
                // Concentric clap waves
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.30f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            }
            DrumInstrument.PERC -> {
                // Cowbell trapezoid
                drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.64f, h * 0.24f), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(w * 0.64f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = 1.8.dp.toPx())
                drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.76f, h * 0.76f), strokeWidth = 1.8.dp.toPx())
            }
        }
    }
}
