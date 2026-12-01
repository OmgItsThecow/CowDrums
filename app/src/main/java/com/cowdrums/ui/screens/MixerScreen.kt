package com.cowdrums.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cowdrums.i18n.AppStrings
import com.cowdrums.model.ChannelMix
import com.cowdrums.model.DrumInstrument
import com.cowdrums.model.MidiControlBinding
import com.cowdrums.model.MidiControllerProfiles
import com.cowdrums.model.MixerEffectParam
import com.cowdrums.ui.theme.CowColors
import com.cowdrums.viewmodel.DrumMachineUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun MixerScreen(
    state: DrumMachineUiState,
    midiActivityFlow: StateFlow<String?> = MutableStateFlow(null),
    onUpdateChannel: (DrumInstrument, (ChannelMix) -> ChannelMix) -> Unit,
    onAudition: (DrumInstrument) -> Unit,
    onResetMixer: () -> Unit,
    onOpenKitPicker: () -> Unit,
    onUpdateEffect: (MixerEffectParam, Float) -> Unit = { _, _ -> },
    onToggleFxBypass: () -> Unit = {},
    onResetEffects: () -> Unit = {},
    onStartFxMidiLearn: (MixerEffectParam) -> Unit = {},
    onCancelFxMidiLearn: () -> Unit = {},
    onClearFxMidiBinding: (MixerEffectParam) -> Unit = {},
    onOpenMidiDialog: () -> Unit = {}
) {
    val activeProfile = MidiControllerProfiles.findById(state.selectedMidiProfileId)
        ?: MidiControllerProfiles.ALL.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CowColors.BgDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (AppStrings.isEs) "Mezclador y Rack de Efectos" else "Drum Mixer & Master FX",
                    color = CowColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = AppStrings.sourceLabel(state.soundSource.label),
                    color = CowColors.AccentCyan,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onOpenKitPicker() }
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CowColors.SurfaceCard)
                    .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .clickable {
                        onResetMixer()
                        onResetEffects()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = CowColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.reset, color = CowColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            // ==================== MASTER FX RACK (MIDI MAPPABLE) ====================
            item(key = "master_fx_rack") {
                MasterFxRackCard(
                    state = state,
                    midiActivityFlow = midiActivityFlow,
                    profileTitle = "${activeProfile.brand} ${activeProfile.model}",
                    hardwareSummary = if (AppStrings.isEs) activeProfile.hardwareSummaryEs else activeProfile.hardwareSummaryEn,
                    onUpdateEffect = onUpdateEffect,
                    onToggleBypass = onToggleFxBypass,
                    onResetEffects = onResetEffects,
                    onStartMidiLearn = onStartFxMidiLearn,
                    onCancelMidiLearn = onCancelFxMidiLearn,
                    onClearMidiBinding = onClearFxMidiBinding,
                    onOpenMidiDialog = onOpenMidiDialog
                )
            }

            // Section divider before 12 Drum Channels
            item(key = "channels_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (AppStrings.isEs) "CANALES DE BATERÍA (12)" else "DRUM CHANNELS (12)",
                        color = CowColors.TextMuted,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (AppStrings.isEs) "Toca el nombre para escuchar" else "Tap name to audition",
                        color = CowColors.TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            items(DrumInstrument.ALL, key = { it.name }) { inst ->
                val mix = state.mixer[inst] ?: ChannelMix()
                MixerChannelCard(
                    instrument = inst,
                    mix = mix,
                    onAudition = { onAudition(inst) },
                    onVolumeChange = { v -> onUpdateChannel(inst) { it.copy(volume = v) } },
                    onPanChange = { p -> onUpdateChannel(inst) { it.copy(pan = p) } },
                    onPitchDelta = { d ->
                        onUpdateChannel(inst) { it.copy(pitchSemitones = (it.pitchSemitones + d).coerceIn(-12f, 12f)) }
                    },
                    onToggleMute = { onUpdateChannel(inst) { it.copy(muted = !it.muted) } },
                    onToggleSolo = { onUpdateChannel(inst) { it.copy(solo = !it.solo) } }
                )
            }
        }
    }
}

@Composable
private fun MasterFxRackCard(
    state: DrumMachineUiState,
    midiActivityFlow: StateFlow<String?>,
    profileTitle: String,
    hardwareSummary: String,
    onUpdateEffect: (MixerEffectParam, Float) -> Unit,
    onToggleBypass: () -> Unit,
    onResetEffects: () -> Unit,
    onStartMidiLearn: (MixerEffectParam) -> Unit,
    onCancelMidiLearn: () -> Unit,
    onClearMidiBinding: (MixerEffectParam) -> Unit,
    onOpenMidiDialog: () -> Unit
) {
    val fx = state.mixerEffects
    val bypassed = fx.bypass

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CowColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (state.midiLearnFxParam != null) CowColors.AccentOrange else CowColors.BorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Rack Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.Default.Tune,
                    contentDescription = null,
                    tint = if (bypassed) CowColors.TextMuted else CowColors.AccentOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (AppStrings.isEs) "RACK DE EFECTOS MASTER (MIDI)" else "MASTER FX RACK (MIDI)",
                    color = CowColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (bypassed) CowColors.AccentRed.copy(alpha = 0.25f) else CowColors.AccentOrange)
                        .border(
                            1.dp,
                            if (bypassed) CowColors.AccentRed else CowColors.AccentOrange,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onToggleBypass() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (bypassed) "BYPASS" else "FX ON",
                        color = if (bypassed) CowColors.AccentRed else CowColors.OnAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CowColors.SurfacePanel)
                        .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { onResetEffects() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (AppStrings.isEs) "0 FX" else "RESET FX",
                        color = CowColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Active MIDI Controller Hardware Layout Banner (tap to switch controller profile!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(CowColors.SurfacePanel)
                .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(6.dp))
                .clickable { onOpenMidiDialog() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (AppStrings.isEs) "Perfil MIDI: $profileTitle" else "MIDI Layout: $profileTitle",
                    color = CowColors.AccentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (AppStrings.isEs) "CAMBIAR" else "CHANGE",
                    color = CowColors.AccentOrange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = hardwareSummary,
                color = CowColors.TextMuted,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            MidiActivityBadge(midiActivityFlow)
        }

        HorizontalDivider(color = CowColors.BorderSubtle, thickness = 1.dp)

        // All 8 Master Effects with individual MIDI Learn pills
        MixerEffectParam.entries.forEach { param ->
            val value = fx.valueOf(param)
            val binding = state.fxMidiBindings[param]
            val isLearning = state.midiLearnFxParam == param
            FxParameterRow(
                param = param,
                value = value,
                binding = binding,
                isLearning = isLearning,
                bypassed = bypassed,
                onValueChange = { onUpdateEffect(param, it) },
                onToggleLearn = {
                    if (isLearning) onCancelMidiLearn() else onStartMidiLearn(param)
                },
                onClearBinding = { onClearMidiBinding(param) }
            )
        }
    }
}

@Composable
private fun FxParameterRow(
    param: MixerEffectParam,
    value: Float,
    binding: MidiControlBinding?,
    isLearning: Boolean,
    bypassed: Boolean,
    onValueChange: (Float) -> Unit,
    onToggleLearn: () -> Unit,
    onClearBinding: () -> Unit
) {
    val label = if (AppStrings.isEs) param.labelEs else param.labelEn
    val formattedVal = when (param) {
        MixerEffectParam.FILTER_CUTOFF -> {
            if (value >= 0.99f) if (AppStrings.isEs) "ABIERTO" else "OPEN"
            else {
                val hz = (140.0 * 128.0.pow(value.toDouble())).roundToInt()
                if (hz >= 1000) "${"%.1f".format(hz / 1000.0)} kHz" else "$hz Hz"
            }
        }
        MixerEffectParam.MASTER_VOLUME -> "${(value * 118f).roundToInt()}%"
        else -> "${(value * 100f).roundToInt()}%"
    }

    val accentColor = when (param) {
        MixerEffectParam.FILTER_CUTOFF, MixerEffectParam.FILTER_RESONANCE -> CowColors.AccentCyan
        MixerEffectParam.REVERB_MIX, MixerEffectParam.DELAY_MIX, MixerEffectParam.DELAY_FEEDBACK -> CowColors.AccentOrange
        MixerEffectParam.DRIVE -> CowColors.AccentCoral
        MixerEffectParam.COMP_PUNCH -> CowColors.AccentAmber
        MixerEffectParam.MASTER_VOLUME -> Color(0xFF66BB6A)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = if (bypassed) CowColors.TextMuted else CowColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formattedVal,
                    color = if (bypassed) CowColors.TextMuted else accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // MIDI Learn / Bound Hardware Control Pill
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val badgeText = when {
                    isLearning -> if (AppStrings.isEs) "MUEVE PERILLA..." else "MOVE KNOB..."
                    binding != null && binding.isAssigned -> {
                        if (binding.hardwareLabel.isNotBlank() && !binding.hardwareLabel.equals(binding.shortTag(), ignoreCase = true)) {
                            "${binding.hardwareLabel} · ${binding.shortTag()}"
                        } else {
                            binding.shortTag()
                        }
                    }
                    else -> "MIDI LEARN"
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            when {
                                isLearning -> CowColors.AccentOrange
                                binding != null && binding.isAssigned -> CowColors.SurfacePanel
                                else -> CowColors.BgDark
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isLearning -> CowColors.AccentOrange
                                binding != null && binding.isAssigned -> CowColors.AccentCyan.copy(alpha = 0.55f)
                                else -> CowColors.BorderSubtle
                            },
                            RoundedCornerShape(5.dp)
                        )
                        .clickable { onToggleLearn() }
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = when {
                            isLearning -> CowColors.OnAccent
                            binding != null && binding.isAssigned -> CowColors.AccentGreen
                            else -> CowColors.TextMuted
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (binding != null && binding.isAssigned && !isLearning) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CowColors.SurfacePanel)
                            .clickable { onClearBinding() }
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear MIDI CC",
                            tint = CowColors.TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = if (bypassed) CowColors.TextMuted else accentColor,
                activeTrackColor = if (bypassed) CowColors.TextMuted else accentColor,
                inactiveTrackColor = CowColors.SurfaceElevated
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
        )
    }
}

@Composable
private fun MixerChannelCard(
    instrument: DrumInstrument,
    mix: ChannelMix,
    onAudition: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onPanChange: (Float) -> Unit,
    onPitchDelta: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onToggleSolo: () -> Unit
) {
    val accent = CowColors.AccentOrange

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CowColors.SurfaceCard)
            .border(1.dp, CowColors.BorderSubtle, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Tap name to audition drum sound
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onAudition() }
                    .padding(vertical = 2.dp, horizontal = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = instrument.displayName,
                    color = CowColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "GM ${instrument.gmNote}",
                    color = CowColors.TextMuted,
                    fontSize = 10.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Pitch stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CowColors.SurfacePanel)
                ) {
                    IconButton(onClick = { onPitchDelta(-1f) }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "Pitch down", tint = CowColors.TextSecondary, modifier = Modifier.size(13.dp))
                    }
                    val st = mix.pitchSemitones.roundToInt()
                    Text(
                        text = "${if (st > 0) "+" else ""}${st}st",
                        color = if (st != 0) CowColors.AccentCyan else CowColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onPitchDelta(1f) }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Pitch up", tint = CowColors.TextSecondary, modifier = Modifier.size(13.dp))
                    }
                }

                // Mute
                SmallToggleBadge("M", mix.muted, CowColors.AccentCoral, onToggleMute)
                // Solo
                SmallToggleBadge("S", mix.solo, CowColors.AccentAmber, onToggleSolo)
            }
        }

        // Volume Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "VOL ${(mix.volume * 100).roundToInt()}%",
                color = CowColors.TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.width(58.dp)
            )
            Slider(
                value = mix.volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1.25f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = CowColors.SurfaceElevated
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
            )
            Spacer(Modifier.width(8.dp))
            val panLabel = when {
                mix.pan < -0.05f -> "L${(-mix.pan * 100).roundToInt()}"
                mix.pan > 0.05f -> "R${(mix.pan * 100).roundToInt()}"
                else -> "C"
            }
            Text(
                text = "PAN $panLabel",
                color = CowColors.TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.width(50.dp)
            )
            Slider(
                value = mix.pan,
                onValueChange = onPanChange,
                valueRange = -1f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = CowColors.AccentCyan,
                    activeTrackColor = CowColors.AccentCyan,
                    inactiveTrackColor = CowColors.SurfaceElevated
                ),
                modifier = Modifier
                    .width(90.dp)
                    .height(28.dp)
            )
        }
    }
}

@Composable
private fun SmallToggleBadge(label: String, active: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) color else CowColors.SurfacePanel)
            .border(1.dp, if (active) color else CowColors.BorderSubtle, RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (active) CowColors.OnAccent else CowColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun MidiActivityBadge(midiActivityFlow: StateFlow<String?>) {
    val activity by midiActivityFlow.collectAsState()
    if (activity != null) {
        Text(
            text = "${AppStrings.lastMidiInput}: $activity",
            color = CowColors.AccentGreen,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
