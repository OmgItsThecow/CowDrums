[English](README.md) | [Español](README.es.md)

# CowDrums — Caja de ritmos SoundFont para Android

Una caja de ritmos nativa de Android (**Kotlin + Jetpack Compose**) inspirada en **SF Drum Machine**, con **51 presets de batería listos para tocar** (153 patrones distintos en 10 géneros), **8 kits de estudio integrados**, reproducción expresiva de bajo, **soporte MIDI BLE/USB** y **carga de SoundFont 2 (`.sf2`) personalizados**.

**Última versión:** `v1.1.40` · **Android:** `minSdk 26` (Android 8.0+) / `targetSdk 35`

## Descarga

Obtén el último APK firmado (con actualizaciones automáticas integradas) en [GitHub Releases](https://github.com/OmgItsThecow/CowDrums/releases/latest):

| Plataforma | Artefacto | Notas |
| --- | --- | --- |
| **Android** | `CowDrums-vX.X.X.apk` | APK de lanzamiento firmado con reducción R8 y actualizador integrado |

## Características

- **51 presets de batería listos para tocar (10 géneros)**:
  - Rock, Pop, Funk & Soul, Hip-Hop & Trap, EDM & House, Jazz & Blues, Latin & Reggae, Metal, Odd Time (`3/4`, `6/8`, `5/4`, `7/8`) y Afro & R&B.
  - Cada preset incluye **Main A**, **Variation B** y un **Drum Fill** musical, además de BPM recomendado, % de Swing, compás y kit.
- **8 kits integrados + cargador de SoundFont `.sf2` personalizado**:
  - Kits integrados: Standard Acoustic, TR-808 Classic, TR-909 Club, Rock & Metal, Jazz & Brush, Modern EDM, Latin Percussion y Lo-Fi Boom-Bap.
  - Carga cualquier archivo SoundFont `.sf2` estándar (priorizando percusión GM en el Banco 128) directamente desde el almacenamiento del dispositivo.
- **Bajo expresivo y motor de audio de baja latencia**:
  - `AudioTrack` estéreo a 44.1 kHz (`PERFORMANCE_MODE_LOW_LATENCY`), polifonía de 32 voces, grupos de corte (choke) para hi-hat, bus master con soft-clipping y metrónomo integrado.
  - Detección automática de baja memoria RAM y degradación adaptativa de polifonía/búfer ante sobrecarga de audio en tiempo real.
  - Pantalla de bajo expresivo con liberación al mantener (hold-to-sustain), velocidad táctil y ataque sincronizado al pulso.
- **MIDI y Bluetooth LE**:
  - Soporte integrado para MIDI BLE/USB con diálogo compacto de emparejamiento, botones de transporte mapeados automáticamente y perfiles para M-VAVE **SMC-PAD**, **SMK-37 Pro** y **SMK-25 Mini**.
- **6 vistas de estudio**:
  - **Presets**: Explorador instantáneo de reproducción con 1 toque, búsqueda, filtros por género y barra acoplada `MAIN A` / `VAR B` / `FILL` / `AUTO-FILL`.
  - **Perform**: 12 pads de batería sensibles a la velocidad con grabación overdub en vivo (`REC`), control de Swing en tiempo real y ventana simplificada de ajustes de pad (selector desplegable de sonidos por categoría de todos los kits y deslizador de velocidad).
  - **Sequencer**: Cuadrícula de pasos de 12 pistas (`12..32` pasos), 4 niveles de velocidad (Off / Ghost / Normal / Accent), controles de compás y duración 1B/2B, y guardado de presets personalizados.
  - **Mixer**: Volumen, panorama (Pan), tono (Pitch de `-12..+12` semitonos), Mute y Solo por cada tambor.
  - **Song**: Encadena presets en arreglos de múltiples secciones con repetición de compases y fills automáticos al final de cada sección.
  - **Bass**: Teclado de bajo expresivo sincronizado con el groove activo.
- **Exportación WAV y MIDI**: Renderiza offline cualquier patrón a `.wav` estéreo de 16 bits y 44.1 kHz, o exporta MIDI estándar (`.mid`, Canal GM 10).
- **Idioma y actualizaciones automáticas**: Interfaz en inglés/español y actualizador integrado de GitHub Releases.

## Tecnologías

- **Lenguaje / UI**: Kotlin, Jetpack Compose, Material 3
- **Audio / MIDI**: Android `AudioTrack`, analizador y sintetizador `.sf2` propio, Android MIDI / BLE MIDI
- **Compilación**: Gradle 8.8, JDK 21, reducción R8 para lanzamiento

## Compilar desde el código fuente

Requiere **JDK 21** y **Gradle 8.8+**:

```bash
# Ejecutar pruebas unitarias
gradle testDebugUnitTest

# Compilar APK de depuración (app/build/outputs/apk/debug/app-debug.apk)
gradle assembleDebug

# Compilar APK de lanzamiento
gradle assembleRelease
```

---

Parte de la [Cow Music Suite](https://omgitsthecow.github.io).
