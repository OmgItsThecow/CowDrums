package com.cowdrums.i18n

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
    @Volatile
    var current: AppLanguage = AppLanguage.systemDefault()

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
