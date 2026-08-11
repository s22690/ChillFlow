# Implementation Plan - Atmospheric Soundscapes & ASMR Audio Engine

Implement a robust audio engine using Media3 ExoPlayer for background music and SoundPool for low-latency sound effects, integrated with existing physics engines and performance adapters.

## User Review Required

> [!IMPORTANT]
> The implementation uses placeholder resource IDs (`R.raw.bg_lofi`, etc.). The user needs to ensure these resources are eventually added to the `res/raw` directory to avoid runtime warnings (though the code will handle their absence gracefully).

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/gradle/libs.versions.toml)
- Add `media3` version and libraries.

#### [MODIFY] [build.gradle.kts](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/build.gradle.kts)
- Add `media3-exoplayer` and `media3-ui` dependencies.

### Audio Implementation

#### [MODIFY] [AudioManager.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/audio/AudioManager.kt)
- Implement `ExoPlayer` for BGM (Lo-fi, Rain, Synth).
- Implement `SoundPool` for SFX (Pop, Ripple).
- Add volume and mute controls.
- Integrate with `PerformanceConfig` to lower quality in power-saving mode.
- Provide `LocalAudioManager` via `CompositionLocal`.

### Engine Integration

#### [MODIFY] [FluidEngine.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/FluidEngine.kt)
- Inject `AudioManager` and trigger `playSfx(SfxId.RIPPLE)` on ripple emission.

#### [MODIFY] [PopEngine.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/PopEngine.kt)
- Inject `AudioManager` and trigger `playSfx(SfxId.POP)` on bubble pop.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:assembleDebug` to verify build success.

### Manual Verification
- Verify `AudioManager` initialization logs.
- Verify engine triggers (simulated via unit tests or logs).
