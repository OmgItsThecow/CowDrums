package com.cowdrums.model

/**
 * Curated database of popular Bluetooth LE MIDI controllers organized by brand,
 * plus a Generic Bluetooth MIDI (GM) fallback. Each profile includes BLE name
 * matching keywords, recommended 12-pad MIDI note mapping, and pairing notes.
 */
data class MidiControllerProfile(
    val id: String,
    val brand: String,
    val model: String,
    val bleKeywords: List<String>,
    val padNoteMap: Map<DrumInstrument, Int>,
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

    // 4-footswitch / pedal controllers (M-VAVE Chocolate: notes 36, 38, 42, 46 or C3..F3)
    private val FOOT_PEDAL_MAP: Map<DrumInstrument, Int> = GM_STANDARD_MAP

    val ALL: List<MidiControllerProfile> = listOf(
        // ==================== M-VAVE ====================
        MidiControllerProfile(
            id = "mvave_smc_pad",
            brand = "M-VAVE",
            model = "SMC-PAD / SMC-PAD Pocket",
            bleKeywords = listOf("smc-pad", "smc pad", "smc_pad", "mvave", "m-vave"),
            padNoteMap = PAD_BANK_36_51,
            pairingHintEn = "Turn on SMC-PAD (BT LED blinking) and tap Scan Bluetooth MIDI.",
            pairingHintEs = "Enciende tu SMC-PAD (LED BT parpadeando) y toca Escanear MIDI Bluetooth."
        ),
        MidiControllerProfile(
            id = "mvave_smk_37_pro",
            brand = "M-VAVE",
            model = "SMK-37 Pro",
            bleKeywords = listOf("smk-37", "smk37", "smk 37"),
            padNoteMap = PAD_BANK_36_51,
            pairingHintEn = "Enable BT on SMK-37 Pro; pads send Bank A (36–51) & keys play Bass/Drums.",
            pairingHintEs = "Activa BT en SMK-37 Pro; los pads envían Banco A (36–51) y las teclas tocan Bajo/Batería."
        ),
        MidiControllerProfile(
            id = "mvave_smk_25_mini",
            brand = "M-VAVE",
            model = "SMK-25 / SMK-25 Mini",
            bleKeywords = listOf("smk-25", "smk25", "smk 25"),
            padNoteMap = KEYBOARD_C2_MAP,
            pairingHintEn = "Set octave to C2 (notes 36–47) on SMK-25 Mini to trigger all 12 CowDrums pads.",
            pairingHintEs = "Ajusta la octava en C2 (notas 36–47) en SMK-25 Mini para disparar los 12 pads."
        ),
        MidiControllerProfile(
            id = "mvave_chocolate",
            brand = "M-VAVE",
            model = "Chocolate / Chocolate Plus",
            bleKeywords = listOf("chocolate", "sinco", "cuvave"),
            padNoteMap = FOOT_PEDAL_MAP,
            pairingHintEn = "Use CubeSuite app or Custom Mode to send GM drum notes 36/38/42/46.",
            pairingHintEs = "Usa CubeSuite o Modo Custom para enviar notas GM 36/38/42/46."
        ),

        // ==================== AKAI ====================
        MidiControllerProfile(
            id = "akai_lpd8_wireless",
            brand = "Akai",
            model = "LPD8 Wireless / MPC Studio",
            bleKeywords = listOf("lpd8", "akai"),
            padNoteMap = PAD_BANK_36_51,
            pairingHintEn = "Press BT Pair on LPD8 Wireless; Bank 1 pads map to notes 36–43.",
            pairingHintEs = "Presiona BT Pair en LPD8 Wireless; el Banco 1 mapea a las notas 36–43."
        ),
        MidiControllerProfile(
            id = "akai_mpk_mini_play",
            brand = "Akai",
            model = "MPK Mini / MPK Wireless",
            bleKeywords = listOf("mpk"),
            padNoteMap = PAD_BANK_36_51,
            pairingHintEn = "Use Pad Bank A (notes 36–43) for drums and keys for Bass.",
            pairingHintEs = "Usa Pad Bank A (notas 36–43) para batería y las teclas para Bajo."
        ),

        // ==================== KORG ====================
        MidiControllerProfile(
            id = "korg_microkey_air",
            brand = "Korg",
            model = "microKEY Air (25 / 37 / 49 / 61)",
            bleKeywords = listOf("microkey", "korg"),
            padNoteMap = KEYBOARD_C2_MAP,
            pairingHintEn = "Switch microKEY Air to Wireless mode; C2–B2 keys trigger all 12 pads.",
            pairingHintEs = "Pon microKEY Air en modo Wireless; las teclas C2–B2 disparan los 12 pads."
        ),
        MidiControllerProfile(
            id = "korg_nanokey_studio",
            brand = "Korg",
            model = "nanoKEY Studio / nanoPAD",
            bleKeywords = listOf("nanokey", "nanopad"),
            padNoteMap = PAD_BANK_36_51,
            pairingHintEn = "Set nanoKEY Studio to Wireless; 8 trigger pads send GM drum notes 36–43.",
            pairingHintEs = "Pon nanoKEY Studio en modo Wireless; sus 8 pads envían notas GM 36–43."
        ),

        // ==================== CME / WIDI ====================
        MidiControllerProfile(
            id = "cme_widi",
            brand = "CME",
            model = "WIDI Master / WIDI Jack / Xkey Air",
            bleKeywords = listOf("widi", "cme", "xkey"),
            padNoteMap = GM_STANDARD_MAP,
            pairingHintEn = "Plug WIDI into any 5-pin DIN drum pad or keyboard; auto-bridges BLE MIDI.",
            pairingHintEs = "Conecta WIDI a cualquier pad o teclado MIDI DIN; puentea BLE MIDI automáticamente."
        ),

        // ==================== YAMAHA ====================
        MidiControllerProfile(
            id = "yamaha_md_bt01",
            brand = "Yamaha",
            model = "MD-BT01 / UD-BT01",
            bleKeywords = listOf("yamaha", "md-bt", "ud-bt"),
            padNoteMap = GM_STANDARD_MAP,
            pairingHintEn = "Connect MD-BT01 to MIDI IN/OUT; standard GM drum notes (36–56) work out of the box.",
            pairingHintEs = "Conecta MD-BT01 a MIDI IN/OUT; las notas GM (36–56) funcionan directo."
        ),

        // ==================== ROLAND ====================
        MidiControllerProfile(
            id = "roland_wm1",
            brand = "Roland",
            model = "WM-1 / A-01 / Aerophone",
            bleKeywords = listOf("roland", "wm-1", "a-01"),
            padNoteMap = GM_STANDARD_MAP,
            pairingHintEn = "Set WM-1 to Standard BLE mode; transmits standard GM drum & bass notes.",
            pairingHintEs = "Pon WM-1 en modo Standard BLE; transmite notas GM de batería y bajo."
        ),

        // ==================== GENERIC ====================
        MidiControllerProfile(
            id = "generic_bt_midi",
            brand = "Generic",
            model = "Generic Bluetooth MIDI (GM Standard)",
            bleKeywords = emptyList(),
            padNoteMap = GM_STANDARD_MAP,
            pairingHintEn = "Works with any standard BLE-MIDI controller. Use MIDI Learn on any pad to customize.",
            pairingHintEs = "Compatible con cualquier controlador BLE-MIDI estándar. Usa MIDI Learn en cualquier pad."
        )
    )

    val BRANDS: List<String> = ALL.map { it.brand }.distinct()

    fun forBrand(brand: String): List<MidiControllerProfile> =
        ALL.filter { it.brand == brand }

    fun findById(id: String): MidiControllerProfile? =
        ALL.firstOrNull { it.id == id }

    fun detectForDeviceName(deviceName: String): MidiControllerProfile {
        val lower = deviceName.lowercase()
        return ALL.firstOrNull { profile ->
            profile.bleKeywords.any { kw -> lower.contains(kw) }
        } ?: ALL.last() // Generic Bluetooth MIDI fallback
    }
}
