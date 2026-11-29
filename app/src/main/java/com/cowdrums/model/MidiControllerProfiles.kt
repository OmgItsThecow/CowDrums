package com.cowdrums.model

/**
 * Curated database of popular Bluetooth LE MIDI controllers organized by brand,
 * plus a Generic Bluetooth MIDI (GM) fallback. Each profile includes:
 * - BLE name matching keywords
 * - Recommended 12-pad MIDI note mapping
 * - Authentic hardware knobs / faders / wheels / X-Y pad / pedal CC auto-mapping for Mixer FX!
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

    // 16-pad Bank A (notes 36..51) used by M-VAVE SMC-PAD, Akai MPD/LPD, Korg nanoPAD
    private val PAD_BANK_36_51: Map<DrumInstrument, Int> = GM_STANDARD_MAP + mapOf(
        DrumInstrument.PERC to 44 // Pedal HH / Pad 9
    )

    // 25-key / 37-key mini keyboards (C2..B2 chromatic = 36..47)
    private val KEYBOARD_C2_MAP: Map<DrumInstrument, Int> = mapOf(
        DrumInstrument.KICK to 36,      // C2
        DrumInstrument.RIM to 37,       // C#2
        DrumInstrument.SNARE to 38,     // D2
        DrumInstrument.CLAP to 39,      // D#2
        DrumInstrument.CHH to 40,       // E2
        DrumInstrument.LOW_TOM to 41,   // F2
        DrumInstrument.OHH to 42,       // F#2
        DrumInstrument.MID_TOM to 43,   // G2
        DrumInstrument.CRASH to 44,     // G#2
        DrumInstrument.HIGH_TOM to 45,  // A2
        DrumInstrument.RIDE to 46,      // A#2
        DrumInstrument.PERC to 47       // B2
    )

    private val FOOT_PEDAL_MAP: Map<DrumInstrument, Int> = GM_STANDARD_MAP

    // ==================== FX HARDWARE CC LAYOUTS PER CONTROLLER ====================

    // M-VAVE SMC-PAD / SMC-PAD Pocket: 8 endless rotary knobs (Bank A default CC 30..37)
    private val MVAVE_SMC_PAD_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(30, "Knob 1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(31, "Knob 2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(35, "Knob 6"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(36, "Knob 7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    // M-VAVE SMK-37 Pro: 8 rotary knobs (CC 30..37) + Pitch Wheel & Mod Wheel (CC 1)
    private val MVAVE_SMK37_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(30, "Knob 1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(31, "Knob 2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(1, "Mod Wheel"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(36, "Knob 7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    // M-VAVE SMK-25 / SMK-25 Mini: 8 rotary knobs (CC 30..37) + Pitch/Mod Touch Strips
    private val MVAVE_SMK25_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(MidiControlBinding.PITCH_BEND_CC, "Pitch Strip"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(1, "Mod Strip"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(32, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(33, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(34, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(35, "Knob 6"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(36, "Knob 7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(37, "Knob 8")
    )

    // M-VAVE Chocolate / Plus: Expression Pedal (CC 11) + Footswitches A-D (CC 64, 65, 66, 67)
    private val MVAVE_CHOCOLATE_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(11, "Exp Pedal"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(65, "Switch B"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(64, "Switch A"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(66, "Switch C"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(93, "CC 93"),
        MixerEffectParam.DRIVE to MidiControlBinding(67, "Switch D"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(72, "CC 72"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(7, "Vol Pedal")
    )

    // Akai LPD8 Wireless / MK2: 8 knobs K1..K8 (factory default CC 1..8)
    private val AKAI_LPD8_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(1, "Knob K1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(2, "Knob K2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(3, "Knob K3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(4, "Knob K4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(5, "Knob K5"),
        MixerEffectParam.DRIVE to MidiControlBinding(6, "Knob K6"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(7, "Knob K7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(8, "Knob K8")
    )

    // Akai MPK Mini / Play / Wireless: 8 knobs K1..K8 (factory CC 70..77) + X/Y Joystick (Pitch/Mod)
    private val AKAI_MPK_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(70, "Knob K1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(71, "Knob K2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(72, "Knob K3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(73, "Knob K4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(74, "Knob K5"),
        MixerEffectParam.DRIVE to MidiControlBinding(1, "Joystick Y"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(76, "Knob K7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(77, "Knob K8")
    )

    // Korg microKEY Air (25/37/49/61): Pitch Bend Wheel + Mod Wheel (CC 1) + Damper (CC 64) + Exp (CC 11)
    private val KORG_MICROKEY_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(MidiControlBinding.PITCH_BEND_CC, "Pitch Wheel"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(1, "Mod Wheel"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(64, "Damper/Sustain"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(11, "Assign/Exp"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(93, "CC 93"),
        MixerEffectParam.DRIVE to MidiControlBinding(74, "CC 74"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(72, "CC 72"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(7, "Master CC 7")
    )

    // Korg nanoKEY Studio / nanoPAD: 8 knobs (factory CC 20..27) + KAOSS X-Y Touchpad (CC 16 / CC 17)
    private val KORG_NANOKEY_STUDIO_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(20, "Knob 1"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(21, "Knob 2"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(22, "Knob 3"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(23, "Knob 4"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(24, "Knob 5"),
        MixerEffectParam.DRIVE to MidiControlBinding(25, "Knob 6"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(26, "Knob 7"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(27, "Knob 8")
    )

    // Standard GM / GS / XG / WIDI / Roland / Yamaha / Generic CC layout
    private val GM_STANDARD_FX: Map<MixerEffectParam, MidiControlBinding> = mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(74, "Cutoff CC 74"),
        MixerEffectParam.FILTER_RESONANCE to MidiControlBinding(71, "Reso CC 71"),
        MixerEffectParam.REVERB_MIX to MidiControlBinding(91, "Reverb CC 91"),
        MixerEffectParam.DELAY_MIX to MidiControlBinding(94, "Delay CC 94"),
        MixerEffectParam.DELAY_FEEDBACK to MidiControlBinding(93, "Chorus/Fdbk 93"),
        MixerEffectParam.DRIVE to MidiControlBinding(1, "Mod Wheel CC 1"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(11, "Expr CC 11"),
        MixerEffectParam.MASTER_VOLUME to MidiControlBinding(7, "Volume CC 7")
    )

    // Roland WM-1 / A-01 / Aerophone: Adds Breath/Bite CC 2 on Filter Cutoff, Mod CC 1 on Drive
    private val ROLAND_FX: Map<MixerEffectParam, MidiControlBinding> = GM_STANDARD_FX + mapOf(
        MixerEffectParam.FILTER_CUTOFF to MidiControlBinding(74, "Cutoff/Knob 74"),
        MixerEffectParam.COMP_PUNCH to MidiControlBinding(2, "Breath/Ribbon CC 2")
    )

    val ALL: List<MidiControllerProfile> = listOf(
        // ==================== M-VAVE ====================
        MidiControllerProfile(
            id = "mvave_smc_pad",
            brand = "M-VAVE",
            model = "SMC-PAD / SMC-PAD Pocket",
            bleKeywords = listOf("smc-pad", "smc pad", "smc_pad", "mvave", "m-vave"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = MVAVE_SMC_PAD_FX,
            hardwareSummaryEn = "Knobs 1–8 (CC 30–37) → Cutoff, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            hardwareSummaryEs = "Perillas 1–8 (CC 30–37) → Corte, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            pairingHintEn = "Turn on SMC-PAD (BT LED blinking) and tap Scan Bluetooth MIDI. Knobs 1–8 auto-map to Mixer FX!",
            pairingHintEs = "Enciende tu SMC-PAD (LED BT parpadeando) y toca Escanear. ¡Las 8 perillas se mapean solas a los FX!"
        ),
        MidiControllerProfile(
            id = "mvave_smk_37_pro",
            brand = "M-VAVE",
            model = "SMK-37 Pro",
            bleKeywords = listOf("smk-37", "smk37", "smk 37"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = MVAVE_SMK37_FX,
            hardwareSummaryEn = "Knobs 1–5/7–8 (CC 30–37) + Mod Wheel (CC 1) → Full Mixer FX + Drive",
            hardwareSummaryEs = "Perillas 1–5/7–8 (CC 30–37) + Rueda Mod (CC 1) → FX del Mezclador + Saturación",
            pairingHintEn = "Enable BT on SMK-37 Pro; pads send Bank A (36–51), knobs & Mod Wheel control Mixer FX.",
            pairingHintEs = "Activa BT en SMK-37 Pro; pads en Banco A (36–51), perillas y Rueda Mod controlan los FX."
        ),
        MidiControllerProfile(
            id = "mvave_smk_25_mini",
            brand = "M-VAVE",
            model = "SMK-25 / SMK-25 Mini",
            bleKeywords = listOf("smk-25", "smk25", "smk 25"),
            padNoteMap = KEYBOARD_C2_MAP,
            fxMappings = MVAVE_SMK25_FX,
            hardwareSummaryEn = "Pitch Strip → Cutoff · Mod Strip → Reso · Knobs 3–8 (CC 32–37) → Reverb, Delay, Drive, Punch, Master",
            hardwareSummaryEs = "Banda Pitch → Corte · Banda Mod → Reso · Perillas 3–8 (CC 32–37) → Reverb, Delay, Drive, Punch, Master",
            pairingHintEn = "Set octave to C2 (36–47) for pads; touch strips & Knobs 3–8 auto-control Filter & FX.",
            pairingHintEs = "Octava en C2 (36–47) para pads; bandas táctiles y Perillas 3–8 controlan Filtro y FX."
        ),
        MidiControllerProfile(
            id = "mvave_chocolate",
            brand = "M-VAVE",
            model = "Chocolate / Chocolate Plus",
            bleKeywords = listOf("chocolate", "sinco", "cuvave"),
            padNoteMap = FOOT_PEDAL_MAP,
            fxMappings = MVAVE_CHOCOLATE_FX,
            hardwareSummaryEn = "Exp Pedal (CC 11) → Filter Cutoff · Switches A–D (CC 64–67) → Reverb, Reso, Delay, Drive",
            hardwareSummaryEs = "Pedal Exp (CC 11) → Corte Filtro · Pedales A–D (CC 64–67) → Reverb, Reso, Delay, Drive",
            pairingHintEn = "Plug an expression pedal for live filter sweeps + switches A–D for hands-free FX!",
            pairingHintEs = "Conecta un pedal de expresión para barridos de filtro + switches A–D para FX manos libres."
        ),

        // ==================== AKAI ====================
        MidiControllerProfile(
            id = "akai_lpd8_wireless",
            brand = "Akai",
            model = "LPD8 Wireless / MPC Studio",
            bleKeywords = listOf("lpd8", "akai"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = AKAI_LPD8_FX,
            hardwareSummaryEn = "Knobs K1–K8 (CC 1–8) → Cutoff, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            hardwareSummaryEs = "Perillas K1–K8 (CC 1–8) → Corte, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            pairingHintEn = "Press BT Pair on LPD8 Wireless; Bank 1 pads trigger drums & K1–K8 map to all 8 Mixer FX.",
            pairingHintEs = "Presiona BT Pair en LPD8 Wireless; Banco 1 dispara batería y K1–K8 controlan los 8 FX."
        ),
        MidiControllerProfile(
            id = "akai_mpk_mini_play",
            brand = "Akai",
            model = "MPK Mini / MPK Wireless",
            bleKeywords = listOf("mpk"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = AKAI_MPK_FX,
            hardwareSummaryEn = "Knobs K1–K8 (CC 70–77) + Joystick Y (CC 1) → Filter, Reverb, Delay, Drive, Punch, Master",
            hardwareSummaryEs = "Perillas K1–K8 (CC 70–77) + Joystick Y (CC 1) → Filtro, Reverb, Delay, Drive, Punch, Master",
            pairingHintEn = "Use Pad Bank A (36–43) for drums, keys for Bass, and K1–K8 + Joystick for Mixer FX.",
            pairingHintEs = "Usa Pad Bank A (36–43) para batería, teclas para Bajo y K1–K8 + Joystick para los FX."
        ),

        // ==================== KORG ====================
        MidiControllerProfile(
            id = "korg_microkey_air",
            brand = "Korg",
            model = "microKEY Air (25 / 37 / 49 / 61)",
            bleKeywords = listOf("microkey", "korg"),
            padNoteMap = KEYBOARD_C2_MAP,
            fxMappings = KORG_MICROKEY_FX,
            hardwareSummaryEn = "Pitch Wheel → Cutoff · Mod Wheel (CC 1) → Reso · Damper (CC 64) → Reverb · Exp (CC 11) → Delay",
            hardwareSummaryEs = "Rueda Pitch → Corte · Rueda Mod (CC 1) → Reso · Pedal (CC 64) → Reverb · Exp (CC 11) → Delay",
            pairingHintEn = "Switch microKEY Air to Wireless; Pitch & Mod wheels sweep the Resonant Filter live!",
            pairingHintEs = "Pon microKEY Air en Wireless; ¡las ruedas Pitch y Mod barren el Filtro Resonante en vivo!"
        ),
        MidiControllerProfile(
            id = "korg_nanokey_studio",
            brand = "Korg",
            model = "nanoKEY Studio / nanoPAD",
            bleKeywords = listOf("nanokey", "nanopad"),
            padNoteMap = PAD_BANK_36_51,
            fxMappings = KORG_NANOKEY_STUDIO_FX,
            hardwareSummaryEn = "Knobs 1–8 (CC 20–27) → Cutoff, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            hardwareSummaryEs = "Perillas 1–8 (CC 20–27) → Corte, Reso, Reverb, Delay, Fdbk, Drive, Punch, Master",
            pairingHintEn = "Set nanoKEY Studio to Wireless; 8 pads play drums & all 8 knobs control the Mixer FX rack.",
            pairingHintEs = "Pon nanoKEY Studio en Wireless; 8 pads tocan batería y las 8 perillas controlan el rack FX."
        ),

        // ==================== CME / WIDI ====================
        MidiControllerProfile(
            id = "cme_widi",
            brand = "CME",
            model = "WIDI Master / WIDI Jack / Xkey Air",
            bleKeywords = listOf("widi", "cme", "xkey"),
            padNoteMap = GM_STANDARD_MAP,
            fxMappings = GM_STANDARD_FX,
            hardwareSummaryEn = "GM CC 74/71 (Filter), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Expr CC 11 (Punch), CC 7 (Master)",
            hardwareSummaryEs = "GM CC 74/71 (Filtro), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Expr CC 11 (Punch), CC 7 (Master)",
            pairingHintEn = "Plug WIDI into any 5-pin DIN controller; standard GM knobs, mod wheel & volume fader map automatically.",
            pairingHintEs = "Conecta WIDI a cualquier controlador DIN; perillas GM, rueda Mod y fader de volumen se mapean solos."
        ),

        // ==================== YAMAHA ====================
        MidiControllerProfile(
            id = "yamaha_md_bt01",
            brand = "Yamaha",
            model = "MD-BT01 / UD-BT01",
            bleKeywords = listOf("yamaha", "md-bt", "ud-bt"),
            padNoteMap = GM_STANDARD_MAP,
            fxMappings = GM_STANDARD_FX,
            hardwareSummaryEn = "XG/GM CC 74/71 (Filter), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Expr CC 11 (Punch), CC 7 (Master)",
            hardwareSummaryEs = "XG/GM CC 74/71 (Filtro), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Expr CC 11 (Punch), CC 7 (Master)",
            pairingHintEn = "Connect MD-BT01; Yamaha XG/GM live knobs, mod wheel & faders auto-map to Mixer FX.",
            pairingHintEs = "Conecta MD-BT01; las perillas XG/GM, rueda Mod y faders se mapean solos al Mezclador FX."
        ),

        // ==================== ROLAND ====================
        MidiControllerProfile(
            id = "roland_wm1",
            brand = "Roland",
            model = "WM-1 / A-01 / Aerophone",
            bleKeywords = listOf("roland", "wm-1", "a-01"),
            padNoteMap = GM_STANDARD_MAP,
            fxMappings = ROLAND_FX,
            hardwareSummaryEn = "GS CC 74/71 (Filter), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Breath/Ribbon CC 2 (Punch), CC 7 (Master)",
            hardwareSummaryEs = "GS CC 74/71 (Filtro), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), Aliento/Ribbon CC 2 (Punch), CC 7 (Master)",
            pairingHintEn = "Set WM-1 to Standard BLE mode; Roland knobs, ribbons & breath controllers map directly to FX.",
            pairingHintEs = "Pon WM-1 en modo Standard BLE; perillas, ribbons y control de aliento mapean directo a los FX."
        ),

        // ==================== GENERIC ====================
        MidiControllerProfile(
            id = "generic_bt_midi",
            brand = "Generic",
            model = "Generic Bluetooth MIDI (GM Standard)",
            bleKeywords = emptyList(),
            padNoteMap = GM_STANDARD_MAP,
            fxMappings = GM_STANDARD_FX,
            hardwareSummaryEn = "Standard CC 74/71 (Filter), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), CC 11 (Punch), CC 7 (Master)",
            hardwareSummaryEs = "Estándar CC 74/71 (Filtro), CC 91/94/93 (Reverb/Delay), Mod CC 1 (Drive), CC 11 (Punch), CC 7 (Master)",
            pairingHintEn = "Works with any BLE-MIDI controller. Tap MIDI LEARN on any Mixer FX to bind any knob, fader, or wheel.",
            pairingHintEs = "Funciona con cualquier controlador BLE-MIDI. Toca MIDI LEARN en cualquier FX para asignar perillas o ruedas."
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
        } ?: ALL.last() // Generic Bluetooth MIDI fallback
    }
}
