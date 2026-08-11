package com.example.chillflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.chillflow.engine.FluidEngine
import com.example.chillflow.haptics.HapticManager
import com.example.chillflow.ui.theme.ThemePreset

/**
 * The core rendering area for the fluid simulation.
 */
@Composable
fun FluidCanvasScreen(
    engine: FluidEngine,
    currentTheme: ThemePreset,
    hapticManager: HapticManager,
    frameTime: Long,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { change ->
                                if (change.isConsumed) return@forEach

                                val pointerId = change.id.value.toInt()
                                if (change.pressed) {
                                    if (!engine.touchPositions.containsKey(pointerId)) {
                                        // New pointer down
                                        hapticManager.popBubble()
                                        engine.addRipple(change.position.x, change.position.y)
                                        repeat(15) {
                                            engine.spawnParticle(change.position.x, change.position.y)
                                        }
                                    }
                                    engine.touchPositions[pointerId] = change.position

                                    // Drag/Move
                                    if (change.previousPosition != change.position) {
                                        val delta = change.position - change.previousPosition
                                        if (delta.getDistanceSquared() > 4f) {
                                            hapticManager.fluidDrag()
                                            repeat(2) {
                                                engine.spawnParticle(
                                                    change.position.x,
                                                    change.position.y,
                                                    delta.x * 40f,
                                                    delta.y * 40f
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    engine.touchPositions.remove(pointerId)
                                }
                                change.consume()
                            }
                        }
                    }
                }
        ) {
            if ((engine.width != size.width) || (engine.height != size.height)) {
                engine.width = size.width
                engine.height = size.height
            }

            // Forced recomposition on frameTime change
            if (frameTime < 0) return@Canvas

            // 1. Draw Ripples
            engine.activeRipples.forEach { ripple ->
                drawCircle(
                    color = currentTheme.rippleColor,
                    radius = ripple.radius,
                    center = Offset(ripple.x, ripple.y),
                    style = Stroke(width = 6f * ripple.life),
                    alpha = ripple.life * 0.5f
                )
            }

            // 2. Draw Particles
            val particles = engine.activeParticles
            for (i in 0 until particles.size) {
                val p = particles[i]
                drawCircle(
                    color = p.color,
                    radius = p.radius,
                    center = Offset(p.x, p.y),
                    alpha = p.alpha
                )
            }
        }
    }
}
