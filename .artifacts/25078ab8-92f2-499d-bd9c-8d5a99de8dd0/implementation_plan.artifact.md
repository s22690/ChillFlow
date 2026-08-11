# Implementation Plan - Refine Interactive Physics and Touch Manipulation

Refine the ChillFlow particle engine with advanced physics, interactive touch manipulation, and performance optimizations.

## User Review Required

> [!IMPORTANT]
> The particle-to-particle repulsion will be implemented with a distance-squared optimization. However, $O(N^2)$ complexity for 1000 particles might impact performance on lower-end devices. I will monitor frame rates and may introduce further spatial partitioning if necessary.

## Proposed Changes

### [Particle Engine Core]

#### [MODIFY] [Particle.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/Particle.kt)
- Add `baseColor` to store the original color.
- Enhance `update` to adjust color based on velocity (hot when fast, cool when slow).
- Add `mass` property to influence collision/repulsion physics.

#### [MODIFY] [FluidEngine.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/FluidEngine.kt)
- Implement `applyForceField(centerX: Float, centerY: Float, radius: Float, strength: Float)` for touch interaction.
- Add particle-to-particle repulsion logic in `update` using squared distance optimization.
- Incorporate simple friction/damping to prevent infinite acceleration.

### [UI and Interaction]

#### [MODIFY] [PlaygroundScreen.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/ui/screens/PlaygroundScreen.kt)
- Replace `detectTapGestures` with a comprehensive `pointerInput` handling `detectDragGestures` and touch velocity.
- Pass touch events (position and velocity) to the `FluidEngine`.
- Implement "spawn on drag" and "force field on drag" effects.

## Verification Plan

### Automated Tests
- N/A (Physics behavior is primarily visual). I will verify logic through code analysis and manual testing.

### Manual Verification
- Run the app on an emulator/device.
- Drag across the screen and observe:
    - Particles following or being repelled by the finger.
    - Particles changing color when moving fast (hot colors) vs slow (cool colors).
    - Particles bouncing off each other (repulsion).
- Verify frame rate remains stable (target 60+ FPS).
