package com.cowdrums.model

enum class MidiTransportAction {
    PLAY_PAUSE,
    START,
    STOP,
    RECORD,
    REWIND,
    FORWARD,
    CYCLE,
    METRONOME
}

object MidiTransportDecoder {
    fun decodeRealtime(statusByte: Int): MidiTransportAction? = when (statusByte) {
        0xFA -> MidiTransportAction.START
        0xFB -> MidiTransportAction.PLAY_PAUSE
        0xFC -> MidiTransportAction.STOP
        else -> null
    }

    fun decodeMmcSysEx(bytes: List<Int>): MidiTransportAction? {
        if (bytes.size < 5) return null
        if (bytes[0] != 0xF0 || bytes[1] != 0x7F || bytes[3] != 0x06) return null
        return when (bytes[4]) {
            0x01, 0x09 -> MidiTransportAction.STOP
            0x02, 0x03 -> MidiTransportAction.PLAY_PAUSE
            0x04 -> MidiTransportAction.FORWARD
            0x05 -> MidiTransportAction.REWIND
            0x06, 0x07 -> MidiTransportAction.RECORD
            else -> null
        }
    }

    fun decodeMackieNote(channel: Int, note: Int, velocity: Float): MidiTransportAction? {
        if (channel != 0 || velocity <= 0f) return null
        return when (note) {
            94 -> MidiTransportAction.PLAY_PAUSE
            93 -> MidiTransportAction.STOP
            95 -> MidiTransportAction.RECORD
            91 -> MidiTransportAction.REWIND
            92 -> MidiTransportAction.FORWARD
            86 -> MidiTransportAction.CYCLE
            89 -> MidiTransportAction.METRONOME
            else -> null
        }
    }

    fun decodeTransportCc(cc: Int, normalizedValue: Float): MidiTransportAction? {
        if (normalizedValue < 0.5f) return null
        return when (cc) {
            115 -> MidiTransportAction.REWIND
            116 -> MidiTransportAction.FORWARD
            117 -> MidiTransportAction.STOP
            118 -> MidiTransportAction.PLAY_PAUSE
            119 -> MidiTransportAction.RECORD
            else -> null
        }
    }
}

/**
 * M-VAVE Bluetooth LE & USB MIDI controller profiles for CowDrums:
 * - SMC-PAD
 * - SMK-37 Pro
 * - SMK-25 Mini
 */
data class MidiControllerProfile(
    val id: String,
    val brand: String,
    val model: String,
    val bleKeywords: List<String>,
    val padNoteMap: Map<DrumInstrument, Int>,
    val fxMappings: Map<MixerEffectParam, MidiControlBinding>,
    val hardwareSummaryEn: String,
    val hardwareSummaryEs: String,
    val pairingHintEn: String,
    val pairingHintEs: String
)

object MidiControllerProfiles {

    private val GM_STANDARD_MAP: Map<DrumInstrument, Int> = mapOf(
        DrumInstrument.KICK to 36,
        DrumInstrument.RIM to 37,
        DrumInstrument.SNARE to 38,
        DrumInstrument.CLAP to 39,
        DrumInstrument.CHH to 42,
        DrumInstrument.LOW_TOM to 45,
        DrumInstrument.OHH to 46,
        DrumInstrument.MID_TOM to 47,
        DrumInstrument.CRASH to 49,
        DrumInstrument.HIGH_TOM to 50,
        DrumInstrument.RIDE to 51,
        DrumInstrument.PERC to 56
    )

    // 16-pad Bank A (notes 36..51) used by M-VAVE SMC-PAD & SMK-37 Pro
    private val PAD_BANK_36_51: Map<DrumInstrument, Int> = GM_STANDARD_MAP + mapOf(
        DrumInstrument.PERC to 44
    )

    // 25-key mini keyboard (C2..B2 chromatic = 36..47)
    private val KEYBOARD_C2_MAP: Map<DrumInstrument, Int> = mapOf(
        DrumInstrument.KICK to 36,
        DrumInstrument.RIM to 37,
        DrumInstrument.SNARE to 38,
        DrumInstrument.CLAP to 39,
        DrumInstrument.CHH to 40,
        DrumInstrument.LOW_TOM to 41,
        DrumInstrument.OHH to 42,
        DrumInstrument.MID_TOM to 43,
        DrumInstrument.CRASH to 44,
        DrumInstrument.HIGH_TOM to 45,
        DrumInstrument.RIDE to 46,
        DrumInstrument.PERC to 47
    )

    // M-VAVE SMC-PAD: 8 endless rotary knobs (Bank A default CC 30..37) + Transport buttons
    private val MVAVE_SMC_PAD_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(30, "Knob 1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(31, "Knob 2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(35, "Knob 6"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    // M-VAVE SMK-37 Pro: 8 rotary knobs (CC 30..37) + Mod Wheel (CC 1) + Transport buttons
    private val MVAVE_SMK37_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(30, "Knob 1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(31, "Knob 2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(1, "Mod Wheel"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    // M-VAVE SMK-25 Mini: 8 rotary knobs (CC 30..37) + Pitch/Mod Touch Strips + Transport buttons
    private val MVAVE_SMK25_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(MidiControlBinding.PITCH_BEND_CC, "Pitch Strip"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(1, "Mod Strip"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(35, "Knob 6"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    val ALL: List<MidiControllerProfile> = listOf(
        MidiControllerProfile(
            id = "mvave_smc_pad",
            brand = "M-VAVE",
            model = "SMC-PAD",
            bleKeywords = listOf("smc-pad", "smc pad", "smc_pad", "smc"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = MVAVE_SMC_PAD_FX,
            hardwareSummaryEn = "Knobs 1–8 (CC 30–37) → FX · Side Play/Stop/Rec auto-mapped",
            hardwareSummaryEs = "Perillas 1–8 (CC 30–37) → FX · Play/Stop/Rec laterales automáticos",
            pairingHintEn = "Turn on SMC-PAD (BT LED blinking) and tap Scan Bluetooth MIDI.",
            pairingHintEs = "Enciende tu SMC-PAD (LED BT parpadeando) y toca Escanear."
        ),
        MidiControllerProfile(
            id = "mvave_smk_37_pro",
            brand = "M-VAVE",
            model = "SMK-37 Pro",
            bleKeywords = listOf("smk-37", "smk37", "smk 37"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = MVAVE_SMK37_FX,
            hardwareSummaryEn = "Knobs + Mod Wheel → FX · Transport buttons auto-mapped",
            hardwareSummaryEs = "Perillas + Rueda Mod → FX · Botones de transporte automáticos",
            pairingHintEn = "Enable BT on SMK-37 Pro; pads send Bank A (36–51).",
            pairingHintEs = "Activa BT en SMK-37 Pro; pads en Banco A (36–51)."
        ),
        MidiControllerProfile(
            id = "mvave_smk_25_mini",
            brand = "M-VAVE",
            model = "SMK-25 Mini",
            bleKeywords = listOf("smk-25", "smk25", "smk 25"),
            padNoteMap = KEYBOARD_C2_MAP,
            fxMappings = MVAVE_SMK25_FX,
            hardwareSummaryEn = "Pitch/Mod Strips + Knobs 3–8 → FX · Transport buttons auto-mapped",
            hardwareSummaryEs = "Bandas Pitch/Mod + Perillas 3–8 → FX · Transporte automático",
            pairingHintEn = "Set octave to C2 (36–47) for pads; touch strips & knobs control FX.",
            pairingHintEs = "Octava en C2 (36–47) para pads; bandas táctiles y perillas controlan FX."
        )
    )

    val BRANDS: List<String> = ALL.map { it.brand }.distinct()

    fun forBrand(brand: String): List<MidiControllerProfile> =
        ALL.filter { it.brand == brand }

    fun findById(id: String): MidiControllerProfile? =
        ALL.firstOrNull { it.id == id }

    fun defaultFxBindings(profileId: String): Map<MixerEffectParam, MidiControlBinding> =
        (findById(profileId) ?: ALL.first()).fxMappings

    fun detectForDeviceName(deviceName: String): MidiControllerProfile {
        val lower = deviceName.lowercase()
        return ALL.firstOrNull { profile ->
            profile.bleKeywords.any { kw -> lower.contains(kw) }
        } ?: ALL.first()
    }
}
