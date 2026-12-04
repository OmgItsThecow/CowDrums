package com.cowdrums.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cowdrums.model.BassPreset
import com.cowdrums.ui.theme.CowColors
import com.cowdrums.viewmodel.DrumMachineUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

/**
 * Bass keyboard & preset section modeled directly after SF Drum Machine:
 * - Framed charcoal header: < C01 > Octave | < 32. ACOUSTIC BASS > Bass Preset (tap for full list)
 * - Tool strip: Trash (clear bassline), /16, Metronome, Rec dot
 * - Octave View Position & Bass Volume sliders
 * - Clean playable 3-octave piano keyboard (C1..B3) with live bassline recording
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BassScreen(
    state: DrumMachineUiState,
    stepFlow: StateFlow<Int>,
    onTriggerBassNote: (Int, Float) -> Unit,
    onReleaseBassNote: (Int) -> Unit,
    onSelectBassPreset: (BassPreset) -> Unit,
    onStepBassPreset: (Int) -> Unit,
    onStepBassOctave: (Int) -> Unit,
    onBassVolumeChange: (Float) -> Unit,
    onClearBass: () -> Unit,
    onToggleMetronome: () -> Unit,
    onToggleLiveRecord: () -> Unit
) {
    var showBassPresetSheet by remember { mutableStateOf(false) }
    var lastPressedMidi by remember { mutableStateOf<Int?>(null) }

    // 3 full bass octaves: C1..B3 (MIDI 24..59) = 21 white keys, showing 8 white keys per view
    val visibleWhiteCount = 8
    val totalWhiteCount = 21
    val maxStartWhite = totalWhiteCount - visibleWhiteCount // 13
    val keyScrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var keyScrollFraction by remember { mutableStateOf(0f) }

    // Keep keyboard scroll synced when user taps < C01 > octave arrows
    LaunchedEffect(state.bassOctave, keyScrollState.maxValue) {
        val targetWhite = ((state.bassOctave - 1) * 7).coerceIn(0, maxStartWhite)
        val frac = targetWhite.toFloat() / maxStartWhite.toFloat()
        keyScrollFraction = frac
        if (keyScrollState.maxValue > 0) {
            keyScrollState.scrollTo((frac * keyScrollState.maxValue).roundToInt())
        }
    }

    LaunchedEffect(lastPressedMidi) {
        if (lastPressedMidi != null) {
            delay(140)
            lastPressedMidi = null
        }
    }

    val activePattern = state.activePreset.patternFor(state.playingSlot)
    val currentStepState = stepFlow.collectAsState()
    val seqPlayingMidiState = remember(activePattern, state.isPlaying) {
        derivedStateOf {
            val s = currentStepState.value
            if (state.isPlaying && s >= 0) activePattern.bassNotes[s] else null
        }
    }

    // Build all 21 white keys (C1..B3) and 15 black keys
    val octaveWhites = listOf(0 to "C", 2 to "D", 4 to "E", 5 to "F", 7 to "G", 9 to "A", 11 to "B")
    val octaveBlacks = listOf(
        Triple(1, "C#", 0.68f),
        Triple(3, "Eb", 1.72f),
        Triple(6, "F#", 3.66f),
        Triple(8, "Ab", 4.68f),
        Triple(10, "Bb", 5.72f)
    )
    val allWhiteKeys = remember {
        buildList {
            for (oct in 1..3) {
                val octBase = 12 * (oct + 1)
                octaveWhites.forEach { (semi, name) ->
                    val label = if (semi == 0) "C$oct" else name
                    add(Triple(octBase + semi, label, "$name$oct"))
                }
            }
        }
    }
    val allBlackKeys = remember {
        buildList {
            for (oct in 1..3) {
                val octBase = 12 * (oct + 1)
                val whiteOffset = (oct - 1) * 7
                octaveBlacks.forEach { (semi, name, posInOct) ->
                    add(Triple(octBase + semi, name, whiteOffset + posInOct))
                }
            }
        }
    }

    val liveFraction = if (keyScrollState.maxValue > 0) {
        (keyScrollState.value.toFloat() / keyScrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else keyScrollFraction
    val startWhiteIdx = (liveFraction * maxStartWhite).roundToInt().coerceIn(0, maxStartWhite)
    val endWhiteIdx = (startWhiteIdx + visibleWhiteCount - 1).coerceIn(0, totalWhiteCount - 1)
    val visibleRangeText = "${allWhiteKeys[startWhiteIdx].third}–${allWhiteKeys[endWhiteIdx].third}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CowColors.BgDark)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Framed SF Drum Machine Bass Control Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CowColors.SurfaceCard)
                .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(8.dp))
        ) {
            // Row 1: < C01 >  |  < 32. ACOUSTIC BASS >
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Octave quick-jump selector
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onStepBassOctave(-1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Octave Down", tint = CowColors.TextSecondary)
                    }
                    Text(
                        text = "C0${state.bassOctave}",
                        color = CowColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(onClick = { onStepBassOctave(1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Octave Up", tint = CowColors.TextSecondary)
                    }
                }

                // Bass preset selector
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onStepBassPreset(-1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Bass", tint = CowColors.TextSecondary)
                    }
                    Text(
                        text = "${state.bassPreset.gmProgram}. ${state.bassPreset.displayName}",
                        color = CowColors.AccentOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showBassPresetSheet = true }
                            .padding(vertical = 6.dp)
                    )
                    IconButton(onClick = { onStepBassPreset(1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Bass", tint = CowColors.TextSecondary)
                    }
                }
            }

            HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)

            // Row 2: Tool strip (Trash | /16 | Metronome | Rec Dot)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onClearBass, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Bassline", tint = CowColors.TextSecondary, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "/${activePattern.stepCount}",
                    color = CowColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                IconButton(onClick = onToggleMetronome, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Default.GraphicEq,
                        contentDescription = "Metronome",
                        tint = if (state.metronomeEnabled) CowColors.AccentOrange else CowColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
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
            }

            HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)

            // Row 3: Keyboard Range / Octave Scroll Slider (SF Drum Machine style — pans C1..B3!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${com.cowdrums.i18n.AppStrings.bassRangeLabel} $visibleRangeText",
                    color = CowColors.AccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(86.dp)
                )
                Slider(
                    value = liveFraction,
                    onValueChange = { frac ->
                        keyScrollFraction = frac
                        if (keyScrollState.maxValue > 0) {
                            val targetPx = (frac * keyScrollState.maxValue).roundToInt()
                            coroutineScope.launch { keyScrollState.scrollTo(targetPx) }
                        }
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CowColors.AccentOrange,
                        activeTrackColor = CowColors.AccentOrange,
                        inactiveTrackColor = CowColors.BorderSubtle
                    )
                )
            }

            HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)

            // Row 4: Dedicated Bass Volume Slider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.width(86.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = CowColors.TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${com.cowdrums.i18n.AppStrings.bassVolLabel} ${(state.bassVolume * 100).roundToInt()}%",
                        color = CowColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Slider(
                    value = state.bassVolume,
                    onValueChange = onBassVolumeChange,
                    valueRange = 0f..1.25f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CowColors.TextPrimary,
                        activeTrackColor = CowColors.AccentCyan,
                        inactiveTrackColor = CowColors.BorderSubtle
                    )
                )
            }
        }

        // Playable 3-Octave Scrollable Piano Keyboard (C1..B3) controlled by the Range Slider
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(CowColors.SurfaceCard)
        ) {
            val whiteKeyWidth = maxWidth / visibleWhiteCount
            val totalKeyboardWidth = whiteKeyWidth * totalWhiteCount
            val blackKeyWidth = whiteKeyWidth * 0.64f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(keyScrollState)
            ) {
                Box(
                    modifier = Modifier
                        .width(totalKeyboardWidth)
                        .fillMaxHeight()
                ) {
                    // White keys row (21 keys: C1..B3)
                    Row(modifier = Modifier.fillMaxSize()) {
                        allWhiteKeys.forEach { (midi, label, _) ->
                            BassWhiteKey(
                                midi = midi,
                                label = label,
                                isPressed = lastPressedMidi == midi,
                                seqPlayingMidiState = seqPlayingMidiState,
                                modifier = Modifier
                                    .width(whiteKeyWidth)
                                    .fillMaxHeight(),
                                onPress = { velocity ->
                                    lastPressedMidi = midi
                                    onTriggerBassNote(midi, velocity)
                                },
                                onRelease = {
                                    if (lastPressedMidi == midi) lastPressedMidi = null
                                    onReleaseBassNote(midi)
                                }
                            )
                        }
                    }

                    // Black keys overlay (15 keys across C1..B3)
                    allBlackKeys.forEach { (midi, label, posUnits) ->
                        BassBlackKey(
                            midi = midi,
                            label = label,
                            isPressed = lastPressedMidi == midi,
                            seqPlayingMidiState = seqPlayingMidiState,
                            modifier = Modifier
                                .offset(x = whiteKeyWidth * posUnits)
                                .width(blackKeyWidth)
                                .fillMaxHeight(0.58f),
                            onPress = { velocity ->
                                lastPressedMidi = midi
                                onTriggerBassNote(midi, velocity)
                            },
                            onRelease = {
                                if (lastPressedMidi == midi) lastPressedMidi = null
                                onReleaseBassNote(midi)
                            }
                        )
                    }
                }
            }
        }

        // Recorded bassline hint
        val noteCount = activePattern.bassNotes.size
        Text(
            text = if (state.liveRecordEnabled) {
                com.cowdrums.i18n.AppStrings.bassRecOnHint(noteCount)
            } else {
                com.cowdrums.i18n.AppStrings.bassJamHint(noteCount)
            },
            color = CowColors.TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        )
    }

    // Flat SF Drum Machine style Bass Preset Picker Sheet ("32. ACOUSTIC BASS    SF:1 BANK:0")
    if (showBassPresetSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBassPresetSheet = false },
            sheetState = sheetState,
            containerColor = CowColors.SurfacePanel
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = com.cowdrums.i18n.AppStrings.bassPresetsTitle,
                    color = CowColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = CowColors.BorderSubtle)
                LazyColumn {
                    items(BassPreset.entries, key = { it.name }) { bp ->
                        val selected = bp == state.bassPreset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selected) CowColors.SurfaceCard else CowColors.SurfacePanel)
                                .clickable {
                                    onSelectBassPreset(bp)
                                    showBassPresetSheet = false
                                }
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${bp.gmProgram}. ${bp.displayName}",
                                color = if (selected) CowColors.AccentOrange else CowColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Text(
                                text = "SF:1   BANK:${bp.bank}",
                                color = CowColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        HorizontalDivider(color = CowColors.BorderSubtle)
                    }
                }
            }
        }
    }
}

@Composable
private fun BassWhiteKey(
    midi: Int,
    label: String,
    isPressed: Boolean,
    seqPlayingMidiState: State<Int?>,
    modifier: Modifier,
    onPress: (Float) -> Unit,
    onRelease: () -> Unit
) {
    val lit = isPressed || seqPlayingMidiState.value == midi
    Box(
        modifier = modifier
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
            .background(
                if (lit) CowColors.AccentGreen.copy(alpha = 0.88f)
                else Color(0xFFECEFF1)
            )
            .pointerInput(midi) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val h = size.height.coerceAtLeast(1)
                    val yFrac = (down.position.y / h.toFloat()).coerceIn(0f, 1f)
                    val velocity = 0.65f + 0.35f * yFrac
                    onPress(velocity)
                    waitForUpOrCancellation()
                    onRelease()
                }
            }
            .padding(bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = label,
            color = if (lit) CowColors.OnAccent else if (label.startsWith("C")) CowColors.AccentGreenDim else CowColors.BgDark,
            fontSize = 14.sp,
            fontWeight = if (label.startsWith("C")) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun BassBlackKey(
    midi: Int,
    label: String,
    isPressed: Boolean,
    seqPlayingMidiState: State<Int?>,
    modifier: Modifier,
    onPress: (Float) -> Unit,
    onRelease: () -> Unit
) {
    val lit = isPressed || seqPlayingMidiState.value == midi
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
            .background(
                if (lit) {
                    Brush.verticalGradient(listOf(CowColors.AccentGreen, CowColors.AccentGreenDim))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF2B2F34), Color(0xFF0A0C0E)))
                }
            )
            .border(
                1.dp,
                Color(0xFF000000),
                RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp)
            )
            .pointerInput(midi) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val h = size.height.coerceAtLeast(1)
                    val yFrac = (down.position.y / h.toFloat()).coerceIn(0f, 1f)
                    val velocity = 0.65f + 0.35f * yFrac
                    onPress(velocity)
                    waitForUpOrCancellation()
                    onRelease()
                }
            }
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = label,
            color = if (lit) CowColors.OnAccent else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
