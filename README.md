# Lull — Peaceful Android Sleep Sanctuary

A minimal, zero-permission Android sleep app crafted in **Kotlin + Jetpack Compose** for calm, low-luminance bedtime use.

## Features

- **Feathered Breathing Halo:** Completely diffused radial moonlight bloom (no hard edges or jarring rings) guiding slow restorative exhales:
  - **4–4–6 Restful** (longer exhale to relax)
  - **4–7–8 Deep Sleep**
  - **Still drift** (quiet ambient glow)
- **4 Nocturnal Atmospheres:** Switch softly between *Moonlit tide* (twinkling stars), *Candlelit* (rising hearth embers), *Night rain* (window streaks), and *Cedar mist* (floating fireflies).
- **Real-Time Procedural Sound Sanctuary:** Gapless, offline `AudioTrack` synthesis with zero large bundled audio files:
  - *Soft rain* (warmly filtered pink noise)
  - *Distant waves* (brown noise with slow ocean-swell LFO)
  - *Cedar wind* (sweeping narrow bandpass breeze)
  - *Warm hum* (gentle harmonic room drone)
  - Presets: **Heavy rain**, **Quiet room**, **Deep sea**
- **Sleep Fade-Out Timer:** `Off`, `15m`, `30m`, `45m`, or `1 hr` — smoothly dims screen luminance and audio volume down to silence over the final 20%, plus an 8-second **Test fade** button.
- **Bedside Dim Mode:** One tap drops into obsidian `#050507` with a dying hearth-amber glow (`#B98A58` clock), overrides brightness to `0.02f` (restored safely on exit), hides system bars, keeps screen gently awake, and shifts the clock `±3dp` every 2 minutes for OLED burn-in protection.
- **Zero Permissions & Zero Clutter:** Offline, private, no sleep scores, no streaks, no notifications, no ads.

## Install

Download the latest `Lull-1.0.0.apk` from the **Releases** page on GitHub, open it on your Android phone (Android 8.0+), and allow installing from your browser/files app when prompted.

## Build from Source

```bash
./gradlew assembleRelease
```

APK output: `app/build/outputs/apk/release/app-release.apk` (minified & resource-shrunk)

- **Min SDK:** 26 (Android 8.0)
- **Compile / Target SDK:** 35 (Android 15)
- **Stack:** Kotlin 2.0, Jetpack Compose BOM `2024.09.03`, Material 3, edge-to-edge UI
