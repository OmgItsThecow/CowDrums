[English](README.md) | [Español](README.es.md)

# CowDrums — Android SoundFont Drum Machine

A native Android drum machine (**Kotlin + Jetpack Compose**) inspired by **SF Drum Machine**, featuring **51 ready-to-play drum presets** (153 distinct patterns across 10 genres), **8 built-in studio drum kits**, expressive bass playback, **BLE/USB MIDI support**, and **custom SoundFont 2 (`.sf2`) loading**.

**Latest version:** `v1.1.40` · **Android:** `minSdk 26` (Android 8.0+) / `targetSdk 35`

## Download

Get the latest signed APK (supports in-app auto-updates) from [GitHub Releases](https://github.com/OmgItsThecow/CowDrums/releases/latest):

| Platform | Artifact | Notes |
| --- | --- | --- |
| **Android** | `CowDrums-vX.X.X.apk` | Signed release APK with R8 shrinking & in-app updater |

## Features

- **51 Ready-to-Play Drum Presets (10 Genres)**:
  - Rock, Pop, Funk & Soul, Hip-Hop & Trap, EDM & House, Jazz & Blues, Latin & Reggae, Metal, Odd Time (`3/4`, `6/8`, `5/4`, `7/8`), and Afro & R&B.
  - Every preset includes **Main A**, **Variation B**, and a musical **Drum Fill**, plus recommended BPM, Swing %, Time Signature, and Kit.
- **8 Built-in Drum Kits + Custom `.sf2` SoundFont Loader**:
  - Built-in kits: Standard Acoustic, TR-808 Classic, TR-909 Club, Rock & Metal, Jazz & Brush, Modern EDM, Latin Percussion, and Lo-Fi Boom-Bap.
  - Load any standard `.sf2` SoundFont file (Bank 128 GM Percussion prioritized) directly from device storage.
- **Expressive Bass & Low-Latency Audio Engine**:
  - 44.1 kHz stereo `AudioTrack` (`PERFORMANCE_MODE_LOW_LATENCY`), 32-voice polyphony, hi-hat choke groups, soft-clipping master bus, and built-in metronome click.
  - Automatic low-RAM detection and adaptive polyphony/buffer degradation on real-time audio overload.
  - Expressive bass screen with hold-to-sustain release, touch velocity, and beat-synced attack.
- **MIDI & Bluetooth LE**:
  - Built-in BLE/USB MIDI support with compact pairing dialog, auto-mapped transport buttons, and profiles for M-VAVE **SMC-PAD**, **SMK-37 Pro**, and **SMK-25 Mini**.
- **6 Studio Views**:
  - **Presets**: Instant 1-tap play browser with search, genre filters, and docked `MAIN A` / `VAR B` / `FILL` / `AUTO-FILL` bar.
  - **Perform**: 12 velocity-sensitive drum pads with live overdub recording (`REC`), real-time Swing control, and simplified pad settings popup (1-tap all-kits category sound dropdown & velocity slider).
  - **Sequencer**: 12-track step grid (`12..32` steps), 4 velocity levels (Off / Ghost / Normal / Accent), time signature & 1B/2B length controls, and Save Custom Preset.
  - **Mixer**: Per-drum Volume, Pan, Pitch (`-12..+12` semitones), Mute, and Solo.
  - **Song**: Chain presets into multi-section song arrangements with bar repeat counts and automatic end-of-section fills.
  - **Bass**: Expressive bass keyboard synced to the active groove.
- **WAV & MIDI Export**: Offline-render any pattern to 44.1 kHz 16-bit stereo `.wav`, or export Standard MIDI (`.mid`, GM Channel 10).
- **Localization & Auto-Updates**: English/Spanish UI support and built-in GitHub Releases updater.

## Tech Stack

- **Language / UI**: Kotlin, Jetpack Compose, Material 3
- **Audio / MIDI**: Android `AudioTrack`, custom `.sf2` parser & synthesizer, Android MIDI / BLE MIDI
- **Build**: Gradle 8.8, JDK 21, R8 release shrinking

## Build from Source

Requires **JDK 21** and **Gradle 8.8+**:

```bash
# Run unit tests
gradle testDebugUnitTest

# Build debug APK (app/build/outputs/apk/debug/app-debug.apk)
gradle assembleDebug

# Build release APK
gradle assembleRelease
```

---

Part of the [Cow Music Suite](https://omgitsthecow.github.io).
