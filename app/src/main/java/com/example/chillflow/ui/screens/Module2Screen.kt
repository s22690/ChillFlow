package com.example.chillflow.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chillflow.audio.LocalAudioManager
import com.example.chillflow.engine.BubbleState
import com.example.chillflow.engine.LocalPerformanceAdapter
import com.example.chillflow.engine.PopEngine
import com.example.chillflow.haptics.HapticManager
import com.example.chillflow.ui.ads.AmbientNativeAdView
import com.example.chillflow.ui.audio.AudioSettingsPanel
import com.example.chillflow.ui.components.PerformanceDashboard
import com.example.chillflow.ui.theme.ChillFlowTheme
import com.example.chillflow.ui.theme.ThemePreset
import kotlinx.coroutines.isActive

/**
 * Module 2: Endless Pop & Crush.
 * Features a tactile bubble grid engine with haptic feedback and visual bursts.
 */
@Composable
fun Module2Screen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val performanceAdapter = LocalPerformanceAdapter.current
    val hapticManager = remember { HapticManager(context) }
    val audioManager = LocalAudioManager.current
    val engine = remember { 
        PopEngine().apply { 
            setHapticManager(hapticManager)
            setAudioManager(audioManager)
        } 
    }
    
    var currentThemeIndex by remember { mutableStateOf(0) }
    val currentTheme = ThemePreset.all[currentThemeIndex]
    var showPerformanceDashboard by remember { mutableStateOf(false) }
    var showAudioSettings by remember { mutableStateOf(false) }
    
    // Performance config sync
    LaunchedEffect(performanceAdapter.config) {
        engine.updateConfig(performanceAdapter.config)
    }

    // Smooth background color transition
    val animatedBgColor by animateColorAsState(
        targetValue = currentTheme.background,
        animationSpec = tween(1000),
        label = "bgColor"
    )

    // Sync engine theme
    LaunchedEffect(currentTheme) {
        engine.updateTheme(currentTheme)
    }

    // High-performance game loop for smooth animations
    var frameTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        var lastTime = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { time ->
                val elapsedSeconds = (time - lastTime) / 1_000_000_000f
                val targetInterval = 1f / performanceAdapter.config.targetFps
                
                if (elapsedSeconds >= targetInterval || performanceAdapter.config.targetFps >= 120) {
                    engine.update(elapsedSeconds.coerceAtMost(0.064f))
                    lastTime = time
                    frameTime = time
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBgColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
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
                                        val pointerId = change.id.value.toInt()
                                        if (change.pressed) {
                                            engine.updateTouch(pointerId, change.position)
                                        } else {
                                            engine.updateTouch(pointerId, null)
                                        }
                                        change.consume()
                                    }
                                }
                            }
                        }
                ) {
                    // Setup grid on first draw or size change
                    if (engine.width != size.width || engine.height != size.height) {
                        engine.setupGrid(size.width, size.height)
                    }

                    // Forced recomposition on frameTime change
                    val time = frameTime
                    if (time < 0) return@Canvas 

                    // 1. Draw Bubbles
                    engine.bubbles.forEach { bubble ->
                        if (bubble.state != BubbleState.Popped) {
                            drawBubble(bubble)
                        }
                    }

                    // 2. Draw Burst Particles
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

                // Theme Switcher UI
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(32.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            currentThemeIndex = (currentThemeIndex + 1) % ThemePreset.all.size
                            hapticManager.popBubble()
                        }
                ) {
                    Text(
                        text = "Preset: ${currentTheme.name}",
                        color = currentTheme.particleColors.first().copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Text(
                    text = "TACTILE GRID",
                    modifier = Modifier.align(Alignment.BottomStart).padding(32.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            AmbientNativeAdView(
                backgroundColor = currentTheme.particleColors.first().copy(alpha = 0.1f),
                textColor = Color.White.copy(alpha = 0.7f)
            )
        }

        // Performance & Audio Toggles
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { 
                    showPerformanceDashboard = !showPerformanceDashboard
                    hapticManager.popBubble()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Performance Info",
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            IconButton(
                onClick = { 
                    showAudioSettings = !showAudioSettings
                    hapticManager.popBubble()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Audio Settings",
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Performance Dashboard Overlay
        AnimatedVisibility(
            visible = showPerformanceDashboard,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 64.dp)
        ) {
            PerformanceDashboard()
        }

        // Audio Settings Panel Overlay
        AudioSettingsPanel(
            isVisible = showAudioSettings,
            onDismiss = { showAudioSettings = false },
            currentTheme = currentTheme,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

/**
 * Renders a soft, tactile bubble with gradients and highlights.
 */
private fun DrawScope.drawBubble(bubble: com.example.chillflow.engine.Bubble) {
    val radius = bubble.currentRadius
    val center = Offset(bubble.centerX, bubble.centerY)
    
    // Gradient for a squishy, 3D look
    val brush = Brush.radialGradient(
        colors = listOf(
            bubble.color.copy(alpha = 0.9f),
            bubble.color.copy(alpha = 0.6f),
            bubble.color.copy(alpha = 0.3f)
        ),
        center = center,
        radius = radius
    )
    
    // Main bubble body
    drawCircle(
        brush = brush,
        radius = radius,
        center = center
    )
    
    // Glossy highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.2f * (1f - bubble.deformationProgress)),
        radius = radius * 0.4f,
        center = center - Offset(radius * 0.25f, radius * 0.25f)
    )
    
    // Outer rim
    drawCircle(
        color = bubble.color.copy(alpha = 0.7f),
        radius = radius,
        center = center,
        style = Stroke(width = 3f)
    )
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait")
@Composable
fun Module2ScreenPreview() {
    ChillFlowTheme {
        Module2Screen()
    }
}
