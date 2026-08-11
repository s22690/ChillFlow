# Project Plan

ChillFlow - Monetization & UI Refinement.
Refactor AdMob integration to include Rewarded Ads for cosmetic theme unlocking.
Improve UI by moving ambient ads to a settings side sheet.
Implement theme locking/unlocking logic.

## Project Brief

# ChillFlow Project Brief

## Features
- **Ambient Playground Canvas**: An immersive, distraction-free interactive area that serves as the core user experience.
- **Adaptive Settings Side Sheet**: A Material 3 side sheet that slides from the right, consolidating settings and ads into a single non-intrusive container.
- **Rewarded Theme Unlocking**: A monetization flow using AdMob Rewarded Ads to grant access to premium cosmetic themes like 'Cyberpunk' and 'Dark Synth'.
- **Dynamic Theme State Management**: A robust system to track, persist, and apply unlocked theme states across the application.

## High-Level Technical Stack
- **Kotlin**: The primary programming language for modern Android development.
- **Jetpack Compose**: The declarative UI toolkit used for building all screens and components.
- **Jetpack Navigation 3**: A state-driven navigation framework to manage the flow between the playground and settings.
- **Compose Material Adaptive**: Utilized to implement the Settings side sheet and ensure the UI adapts to various screen sizes.
- **Google Mobile Ads SDK**: Integration for Rewarded Ads (theme unlocking) and Native Ads (settings-integrated monetization).
- **Kotlin Coroutines & Flow**: For efficient asynchronous ad preloading and reactive state handling.

## Implementation Steps
**Total Duration:** 25h 4m 3s

### Task_1_ProjectFoundation: Establish the modular package structure (/ui, /engine, /haptics, /audio, /ads), sync dependencies for Navigation 3 and Adaptive UI, and configure MainActivity for Immersive Sticky Mode and Edge-to-Edge support.
- **Status:** COMPLETED
- **Updates:** - Created package structure: `com.example.chillflow.ui`, `com.example.chillflow.engine`, `com.example.chillflow.haptics`, `com.example.chillflow.audio`, `com.example.chillflow.ads`.
- **Acceptance Criteria:**
  - Package structure created
  - Dependencies for Navigation 3 and Adaptive Library synced
  - MainActivity implements Immersive Sticky Mode (hiding system bars)
  - Edge-to-Edge support enabled
- **Duration:** 4m

### Task_2_NavigationAndAdaptiveSetup: Implement the foundational navigation logic using Jetpack Navigation 3 and set up the responsive UI scaffold using Compose Material Adaptive Library.
- **Status:** COMPLETED
- **Updates:** - Implemented state-driven navigation using Jetpack Navigation 3 with routes for `Home`, `Playground`, and `StressModule`.
- **Acceptance Criteria:**
  - Navigation 3 state-driven logic implemented
  - Adaptive UI scaffold integrated and responsive
- **Duration:** 5m 59s

### Task_3_CoreEngineAndCanvas: Create the immediate-load Compose Canvas screen and provide stubs for the Engine, Haptics, Audio, and Ads components in their respective packages.
- **Status:** COMPLETED
- **Updates:** - Implemented `PlaygroundScreen` with a full-screen high-performance `Canvas` component.
- **Acceptance Criteria:**
  - Compose Canvas loads immediately on launch (Zero Splash)
  - Engine, Haptics, Audio, and Ads stubs created in modular folders
  - Clean Kotlin code following production standards
- **Duration:** 5m 11s

### Task_4_ParticleEngineImplementation: Implement the core high-performance particle engine using C++/NDK or optimized Compose Canvas. Integrate Android Frame Pacing (Swappy) and implement Object Pooling to minimize GC stutters.
- **Status:** COMPLETED
- **Updates:** - Implemented high-performance particle engine using Kotlin with Object Pooling (`ParticlePool.kt`) to eliminate GC stutters.
- **Acceptance Criteria:**
  - Particle engine core implemented (NDK or optimized Compose)
  - Frame Pacing (Swappy) integrated for stable 60-120 FPS
  - Object Pooling implemented for particle management
  - Project builds successfully with engine components
- **Duration:** 1m 52s

### Task_5_InteractionAndPhysics: Develop the particle physics system including velocity, collision detection, and color transitions. Implement interactive touch manipulation using MotionEvent gestures.
- **Status:** COMPLETED
- **Updates:** - Implemented particle-to-particle repulsion logic for a "fluid" feel.
- **Acceptance Criteria:**
  - Particle physics (velocity, collisions) implemented
  - Interactive touch-drag manipulation functional
  - Color transitions responsive to touch
  - Particle system maintains performance targets under interaction
- **Duration:** 3m 10s

### Task_6_RipplesAndColorPresets: Implement multi-touch ripple rendering logic and integrate Vaporwave, Cyberpunk, and Synthwave color presets into the fluid canvas engine.
- **Status:** COMPLETED
- **Updates:** - Implemented multi-touch ripple effect: touch points now emit visual ripples that expand and fade, interacting with particles.
- **Acceptance Criteria:**
  - Ripple effects radiate and dissipate from multi-touch points
  - Theme switching between Vaporwave, Cyberpunk, and Synthwave presets functional
  - Dynamic color updates based on selected preset implemented
- **Duration:** 1m 46s

### Task_7_SwipeNavigation: Implement horizontal swipe gesture navigation to transition between app modules (Home, Playground, StressModule) using Jetpack Navigation 3.
- **Status:** COMPLETED
- **Updates:** - Implemented `SwipeNavigationWrapper` to handle horizontal gestures for module switching.
- **Acceptance Criteria:**
  - Horizontal swipe gestures trigger module transitions
  - Navigation state updates correctly in response to gestures
  - Smooth visual transitions between screens
- **Duration:** 3m 33s

### Task_8_EndlessPopAndCrushImplementation: Implement the tactile bubble grid using custom Canvas, including soft-matter deformation on touch, popping logic with burst animations, intelligent cell recycling, and synchronized haptic feedback integration.
- **Status:** COMPLETED
- **Updates:** - Created `PopEngine.kt` to manage a grid of interactive "bubble" cells with soft-matter physics.
- **Acceptance Criteria:**
  - Tactile bubble grid renders with squishy physical feel
  - Cells deform on touch and pop with visual burst animations
  - Popped cells recycle and respawn for endless interaction
  - Haptic feedback synchronized with each pop event
  - Performance maintained at 60-120 FPS
- **Duration:** 3m 51s

### Task_9_HapticEngineImplementation: Implement the robust Haptic Management Engine in the /haptics package, including HapticManager.kt with support for API 31+ VibratorManager and API 28+ fallbacks. Develop tactile profiles (popBubble, fluidDrag, sliceObject) and hardware-based fallback detection.
- **Status:** COMPLETED
- **Updates:** - Created `HapticManager.kt` in the `haptics` package, providing a robust interface for tactile feedback.
- **Acceptance Criteria:**
  - HapticManager.kt implemented in /haptics package
  - API 31+ and API 28+ compatibility implemented
  - popBubble, fluidDrag, and sliceObject profiles available
  - Automatic hardware fallback detection functional
- **Duration:** 2m 13s

### Task_10_IntegrationAndVerification: Integrate the Haptic Management Engine with existing interaction modules (PopEngine) and the Haptic Playground UI. Perform a final build and run the application to verify performance, stability, and alignment with requirements.
- **Status:** COMPLETED
- **Updates:** Haptic engine integrated with PopEngine and Playground UI. All interactions now provide tactile feedback.
- **Acceptance Criteria:**
  - Haptic integration with interaction modules functional
  - Haptic Playground UI implemented and tested
  - Build pass
  - App does not crash
  - Performance verified at 60-120 FPS
  - All existing tests pass
  - Application stability confirmed

### Task_11_AdMobSetup: Initialize Google Mobile Ads SDK and implement AdController for Native Advanced Ads. Ensure logic for offline/failure resilience and zero-interstitial policy enforcement.
- **Status:** COMPLETED
- **Updates:** - Integrated Google Mobile Ads (AdMob) SDK.
- **Acceptance Criteria:**
  - AdMob SDK initialized successfully
  - AdController implements Native Ad loading logic
  - API_KEY integration completed
  - Offline/failure states handled with graceful collapse logic
- **Duration:** 4m 20s

### Task_12_AdUIAndVerification: Create AmbientNativeAdView Compose wrapper and integrate ads into the UI scaffold bottom zone. Perform final build, stability verification, and requirements check.
- **Status:** COMPLETED
- **Updates:** - Verified AdMob SDK initialization in `MainActivity`.
- **Acceptance Criteria:**
  - AmbientNativeAdView renders native ads correctly
  - Non-blocking ads integrated into UI scaffold
  - UI collapses gracefully when ads fail to load
  - Build pass
  - App does not crash
  - All existing tests pass
  - Critic agent confirms application stability and requirement alignment
- **Duration:** 24h 11m 9s

### Task_13_HardwareScalingImplementation: Implement PerformanceAdapter.kt to detect hardware tiers (RAM/SoC) and monitor battery/thermal states. Integrate scaling logic to dynamically adjust FPS caps and particle limits in FluidEngine and PopEngine.
- **Status:** COMPLETED
- **Updates:** - Implemented `PerformanceAdapter.kt` in the `engine` package.
- **Acceptance Criteria:**
  - Hardware tier (RAM/SoC) detected successfully
  - Battery saver and thermal state monitoring active
  - Scaling logic reduces particle counts/FPS during stress states
  - Engines respond to performance adapter updates
- **Duration:** 2m 15s

### Task_14_DashboardAndFinalVerification: Develop the Scaling Status Dashboard in Compose to display active optimizations and metrics. Perform a final system-wide Run and Verify to ensure stability, performance, and alignment with requirements.
- **Status:** COMPLETED
- **Updates:** - Implemented `PerformanceDashboard` UI to visualize hardware tier, RAM, and active constraints.
- **Acceptance Criteria:**
  - Status dashboard displays hardware tier and active optimizations
  - Build pass
  - App does not crash
  - Performance verified at 60-120 FPS
  - All existing tests pass
  - Critic agent confirms application stability and requirement alignment
- **Duration:** 2m 50s

### Task_15_AudioEngineAndIntegration: Implement AudioManager.kt using Media3 for BGM looping and SoundPool for low-latency ASMR effects. Integrate audio triggers into FluidEngine and PopEngine to synchronize sound with ripples and pops.
- **Status:** COMPLETED
- **Updates:** - Implemented `AudioManager.kt` using Media3 (ExoPlayer) for background music and `SoundPool` for low-latency SFX.
- **Acceptance Criteria:**
  - AudioManager.kt implemented with Media3 and SoundPool
  - BGM tracks (Lo-fi, Rain) loop seamlessly
  - Interactive SFX triggers on ripple and pop events
  - Audio performance does not degrade frame rate
  - Integration with PerformanceAdapter for battery/thermal scaling
- **Duration:** 6m 48s

### Task_16_AudioUIAndFinalVerification: Build the minimalist AudioSettingsPanel UI for track selection and volume control. Integrate the panel into the UI scaffold and perform a final system-wide verification for stability, performance, and alignment with requirements.
- **Status:** COMPLETED
- **Updates:** - Built the `AudioSettingsPanel` UI for real-time track selection (Lo-fi, Rain, Synth) and volume control.
- **Acceptance Criteria:**
  - AudioSettingsPanel UI implemented and functional
  - Slide-out panel integration works correctly
  - Build pass
  - App does not crash
  - All existing tests pass
  - Critic agent confirms application stability and requirement alignment
- **Duration:** 5m 6s

### Task_17_RewardedAdsAndThemeLogic: Refactor AdController to support AdMob Rewarded Ads for theme unlocking. Implement theme locking/unlocking logic and persistence for 'Cyberpunk' and 'Dark Synth' themes.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Rewarded Ads preloading and showing logic implemented in AdController
  - Theme lock/unlock states persisted correctly
  - API_KEY for Rewarded Ads integrated
  - Ad failure states handled gracefully
- **StartTime:** 2026-08-11 23:19:04 JST

### Task_18_SettingsSheetAndFinalVerification: Implement the Adaptive Settings Side Sheet UI. Integrate theme selection with lock indicators, migrate Native Ads into the sheet, and perform final system-wide Run and Verify.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Settings Side Sheet implemented and functional
  - Native Ads moved into the Side Sheet
  - Theme selection UI displays lock icons and triggers Rewarded Ads
  - Build pass
  - App does not crash
  - All existing tests pass
  - Critic agent confirms stability and requirement alignment

