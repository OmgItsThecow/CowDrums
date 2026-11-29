package com.cowdrums.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.cowdrums.model.RowFillPattern
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    ES("es", "Español");

    companion object {
        fun systemDefault(): AppLanguage =
            if (Locale.getDefault().language.equals("es", ignoreCase = true)) ES else EN
    }
}

object AppStrings {
    var current: AppLanguage by mutableStateOf(AppLanguage.systemDefault())

    val isEs: Boolean get() = current == AppLanguage.ES

    // Navigation & Mode Titles
    fun modeTitle(modeName: String): String = when (modeName) {
        "PRESETS" -> if (isEs) "Ritmos" else "Presets"
        "PADS" -> "Pads"
        "SEQUENCER" -> if (isEs) "Secuenciador" else "Sequencer"
        "BASS" -> if (isEs) "Bajo" else "Bass"
        "SONG" -> if (isEs) "Canción" else "Song"
        else -> modeName
    }

    val mixer: String get() = if (isEs) "Mezclador" else "Mixer"
    val song: String get() = if (isEs) "Canción" else "Song"
    val presets: String get() = if (isEs) "Ritmos" else "Presets"
    val desktopShortcutHint: String
        get() = if (isEs) "Clic derecho en pad = Sonido/MIDI/Patrón  ·  Espacio = Play  ·  F = Fill  ·  1–9 = Pads"
        else "Right-click pad = Sound/MIDI/Pattern  ·  Space = Play  ·  F = Fill  ·  1–9 = Pads"

    // Transport & Overflow Menu
    val play: String get() = if (isEs) "Reproducir" else "Play"
    val stop: String get() = if (isEs) "Detener" else "Stop"
    val checkUpdates: String get() = if (isEs) "Buscar actualizaciones" else "Check for Updates"
    val updateAvailable: String get() = if (isEs) "Actualización disponible" else "Update Available"
    val btUsbMidi: String get() = if (isEs) "MIDI Bluetooth y USB" else "Bluetooth & USB MIDI"
    val loadSf2: String get() = if (isEs) "Cargar SoundFont (.sf2)" else "Load SoundFont (.sf2)"
    val chooseKit: String get() = if (isEs) "Elegir Kit / SF2" else "Choose Drum Kit / SF2"
    val exportWav: String get() = if (isEs) "Exportar Audio WAV" else "Export WAV Audio"
    val exportMidi: String get() = if (isEs) "Exportar MIDI (.mid)" else "Export MIDI (.mid)"
    val installVst3: String get() = if (isEs) "Instalar Plugin VST3 en DAW" else "Install VST3 Plugin to DAW"
    val languageMenu: String get() = if (isEs) "Idioma: Español (Cambiar a EN)" else "Language: English (Switch to ES)"
    val tempoAndSwing: String get() = if (isEs) "Tempo y Swing" else "Tempo & Swing"
    val tapTempo: String get() = if (isEs) "MARCAR TEMPO" else "TAP TEMPO"
    val done: String get() = if (isEs) "LISTO" else "DONE"

    // Presets Screen
    fun searchPatterns(count: Int): String =
        if (isEs) "Buscar en $count ritmos..." else "Search $count drum patterns..."
    fun allCount(count: Int): String =
        if (isEs) "Todos ($count)" else "All ($count)"
    fun allGenre(genreLabel: String): String =
        if (isEs) "Todo $genreLabel" else "All $genreLabel"
    val mainA: String get() = if (isEs) "BASE A" else "MAIN A"
    val varB: String get() = if (isEs) "VAR B" else "VAR B"
    val fill: String get() = if (isEs) "REDOBLE" else "FILL"
    val filling: String get() = if (isEs) "REDOBLE..." else "FILLING"
    val auto4B: String get() = if (isEs) "AUTO 4C" else "AUTO 4B"
    val addToSong: String get() = if (isEs) "Añadir a Canción" else "Add to Song"
    val delete: String get() = if (isEs) "Eliminar" else "Delete"

    // Sequencer Screen
    val humanizeVelocity: String get() = if (isEs) "Humanizar Velocidad" else "Humanize Velocity"
    fun clearRow(instName: String): String =
        if (isEs) "Borrar Fila de $instName" else "Clear $instName Row"
    val saveCustomPreset: String get() = if (isEs) "Guardar Ritmo Personalizado" else "Save Custom Preset"
    val presetName: String get() = if (isEs) "Nombre del Ritmo" else "Preset Name"
    val save: String get() = if (isEs) "GUARDAR" else "SAVE"
    val cancel: String get() = if (isEs) "CANCELAR" else "CANCEL"
    fun rowFillLabel(pattern: RowFillPattern): String = if (isEs) when (pattern) {
        RowFillPattern.FILL_ALL -> "Llenar Todo (Semicorcheas 1/16)"
        RowFillPattern.EIGHTHS -> "Corcheas (1/8)"
        RowFillPattern.UPBEATS -> "Contratiempo (Off-Beats)"
        RowFillPattern.QUARTERS -> "Negras (1/4)"
        RowFillPattern.BACKBEAT -> "Backbeat (Tiempos 2 y 4)"
        RowFillPattern.HALF_NOTES -> "Blancas (Tiempos 1 y 3)"
        RowFillPattern.TRESILLO -> "Tresillo (3-3-2)"
        RowFillPattern.EVERY_3 -> "Cada 3 Pasos (Polirritmo)"
    } else pattern.label

    // Bass Screen
    fun bassRecOnHint(noteCount: Int): String = if (isEs) {
        "REC ACTIVO: Toca teclas mientras suena para grabar un bajo en bucle ($noteCount notas)"
    } else {
        "REC ON: Tap keys while playing to record a looping bassline ($noteCount notes)"
    }
    fun bassJamHint(noteCount: Int): String = if (isEs) {
        "Toca teclas sobre la batería · Activa ● REC para grabar ($noteCount notas)"
    } else {
        "Tap keys to jam along with the drums · Enable ● REC to record ($noteCount notes)"
    }
    val bassPresetsTitle: String get() = if (isEs) "Presets de Bajo (SF2 Banco 0)" else "Bass Presets (SF2 Bank 0)"
    val bassRangeLabel: String get() = if (isEs) "TECLADO" else "KEYS"
    val bassVolLabel: String get() = "VOL"

    // Song Screen
    val songEmptyHint: String
        get() = if (isEs) "Toca + para añadir el ritmo activo a tu canción"
        else "Tap + to add the active preset to your song"
    fun switchSlot(slotLabel: String): String =
        if (isEs) "Cambiar Sección ($slotLabel)" else "Switch Slot ($slotLabel)"
    fun barsPlusOne(bars: Int): String =
        if (isEs) "Compases +1 (actual: $bars)" else "Bars +1 (currently $bars)"
    val barsMinusOne: String get() = if (isEs) "Compases -1" else "Bars -1"
    val disableEndFill: String get() = if (isEs) "Desactivar Redoble Final" else "Disable End Fill"
    val enableEndFill: String get() = if (isEs) "Activar Redoble Final" else "Enable End Fill"
    val moveUp: String get() = if (isEs) "Subir" else "Move Up"
    val moveDown: String get() = if (isEs) "Bajar" else "Move Down"
    val removeSection: String get() = if (isEs) "Eliminar Sección" else "Remove Section"

    // Mixer Screen
    fun sourceLabel(label: String): String =
        if (isEs) "Fuente: $label" else "Source: $label"
    val reset: String get() = if (isEs) "REINICIAR" else "RESET"

    // Kit / SoundFont Sheet
    val kitsAndSoundFonts: String get() = if (isEs) "Kits de Batería y SoundFonts (.sf2)" else "Drum Kits & SoundFonts (.sf2)"
    val kitsAndSoundFontsSub: String get() = if (isEs) "Cambia entre kits integrados o carga bancos SF2" else "Switch built-in kits or load custom SF2 banks"
    val loadSf2Short: String get() = if (isEs) "Cargar .SF2" else "Load .SF2"
    val lockKitTitle: String get() = if (isEs) "Bloquear Kit al Cambiar Ritmos" else "Lock Kit When Switching Presets"
    val lockKitSub: String get() = if (isEs) "Mantiene tu kit/SF2 seleccionado al probar otros ritmos" else "Keep your selected kit/SF2 when trying different patterns"
    val importedSoundFonts: String get() = if (isEs) "SOUNDFONTS IMPORTADOS (.SF2)" else "IMPORTED SOUNDFONTS (.SF2)"
    val builtInStudioKits: String get() = if (isEs) "KITS DE ESTUDIO INTEGRADOS" else "BUILT-IN STUDIO KITS"

    // Pad Context Menu
    fun padTitle(name: String): String = if (isEs) "Pad de $name" else "$name Pad"
    val loadCustomWav: String get() = if (isEs) "Cargar .WAV Propio" else "Load Custom .WAV"
    val resetDefault: String get() = if (isEs) "Restaurar Defecto" else "Reset Default"
    val changeSoundGm: String get() = if (isEs) "Cambiar Sonido (Notas GM)" else "Change Sound (GM Notes)"
    val swapFromKit: String get() = if (isEs) "Cambiar Desde Otro Kit" else "Swap From Another Kit"
    val defaultTag: String get() = if (isEs) "DEFECTO" else "DEFAULT"
    val noteRepeatHint: String
        get() = if (isEs) "Mantén presionado este pad para redobles sincronizados al tempo."
        else "Press and hold this pad to play tempo-synced rolls at the selected rate."

    // Bluetooth MIDI Dialog
    val btMidiTitle: String get() = if (isEs) "Controladores MIDI Bluetooth y USB" else "Bluetooth & USB MIDI Controllers"
    val scanBtMidi: String get() = if (isEs) "Escanear MIDI Bluetooth" else "Scan Bluetooth MIDI"
    val scanning: String get() = if (isEs) "Escaneando..." else "Scanning..."
    val osBluetooth: String get() = if (isEs) "Bluetooth del Sistema" else "OS Bluetooth"
    val connectedControllers: String get() = if (isEs) "Controladores Conectados" else "Connected Controllers"
    val btDevicesHeader: String get() = if (isEs) "Dispositivos Bluetooth LE" else "Bluetooth LE Devices"
    val showAll: String get() = if (isEs) "Mostrar todos" else "Show all"
    val connect: String get() = if (isEs) "CONECTAR" else "CONNECT"
    val connected: String get() = if (isEs) "CONECTADO" else "CONNECTED"
    val disconnect: String get() = if (isEs) "DESCONECTAR" else "DISCONNECT"
    val controllerProfilesHeader: String get() = if (isEs) "Perfiles por Marca (Auto-Mapeo)" else "Controller Profiles by Brand"
    val applyProfile: String get() = if (isEs) "Aplicar" else "Apply"
    val lastMidiInput: String get() = if (isEs) "Última entrada MIDI" else "Last MIDI Input"
    val hitPadToTest: String get() = if (isEs) "Toca un pad en tu controlador para probar..." else "Hit any pad on your controller to test MIDI input..."

    // Update Dialog
    val downloadAndInstall: String get() = if (isEs) "Descargar e Instalar" else "Download & Install"
    val openDownload: String get() = if (isEs) "Abrir Descarga" else "Open Download"
    val skip: String get() = if (isEs) "Omitir" else "Skip"
    val autoCheckStartup: String get() = if (isEs) "Buscar actualizaciones al iniciar" else "Check for updates automatically on startup"
}
