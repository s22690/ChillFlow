# Implementation Plan - High-Performance Particle Engine Core

Implement a robust, high-performance particle engine using optimized Kotlin with object pooling, integrated with Jetpack Compose.

## Proposed Changes

### Particle Engine Core

#### [NEW] [Particle.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/Particle.kt)
Defines the `Particle` class with properties: position (x, y), velocity (vx, vy), color, size, and lifespan.

#### [NEW] [ParticlePool.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/ParticlePool.kt)
Implements an `ObjectPool` for `Particle` objects to minimize GC overhead.

#### [MODIFY] [FluidEngine.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/engine/FluidEngine.kt)
- Manage a fixed-size array of active particles.
- Implement physics update logic:
    - Update position based on velocity.
    - Apply simple gravity/drift.
    - Boundary collision detection (Canvas edges).
    - Lifespan management (returning particles to pool).
- Bridging logic for Compose Canvas.

### UI Integration

#### [MODIFY] [PlaygroundScreen.kt](file:///C:/Users/alita/AndroidStudioProjects/ChillFlow/app/src/main/java/com/example/chillflow/ui/screens/PlaygroundScreen.kt)
- Integrate `FluidEngine`.
- Use `withFrameNanos` or `Choreographer` to drive the engine's `update` method.
- Render particles on the `Canvas` using the engine's current state.

## Verification Plan

### Automated Tests
- Build the project using `./gradlew assembleDebug`.

### Manual Verification
- Run the app and observe the `PlaygroundScreen`.
- Verify that particles are rendered and moving.
- Check for 60-120 FPS performance (smoothness).
- Verify boundary collisions.
