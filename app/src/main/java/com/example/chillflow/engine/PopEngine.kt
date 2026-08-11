package com.example.chillflow.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.chillflow.audio.AudioManager
import com.example.chillflow.audio.SfxId
import com.example.chillflow.haptics.HapticManager
import com.example.chillflow.ui.theme.ThemePreset
import java.util.Random
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * State of an individual bubble in the tactile grid.
 */
enum class BubbleState {
    Normal, Deforming, Popped
}

/**
 * Represents a tactile bubble cell.
 */
class Bubble(
    val id: Int,
    val centerX: Float,
    val centerY: Float,
    val baseRadius: Float
) {
    var state by mutableStateOf(BubbleState.Normal)
    var currentRadius by mutableStateOf(baseRadius)
    var deformationProgress by mutableStateOf(0f) // 0 to 1
    var respawnTimer by mutableStateOf(0f)
    var color by mutableStateOf(Color.Gray)

    fun update(deltaTime: Float, respawnDelay: Float) {
        when (state) {
            BubbleState.Deforming -> {
                // Return to normal if not being pressed (handled in engine)
            }
            BubbleState.Popped -> {
                respawnTimer += deltaTime
                if (respawnTimer >= respawnDelay) {
                    reset()
                }
            }
            BubbleState.Normal -> {
                // Smoothly return to base radius
                if (currentRadius < baseRadius) {
                    currentRadius = min(baseRadius, currentRadius + baseRadius * 8f * deltaTime)
                }
                if (deformationProgress > 0f) {
                    deformationProgress = max(0f, deformationProgress - 5f * deltaTime)
                }
            }
        }
    }

    fun reset() {
        state = BubbleState.Normal
        currentRadius = baseRadius
        deformationProgress = 0f
        respawnTimer = 0f
    }
}

/**
 * Engine for Module 2: Endless Pop & Crush.
 * Manages a grid of bubbles with tactile interaction and visual bursts.
 */
class PopEngine : PhysicsEngine {
    val bubbles = mutableStateListOf<Bubble>()
    val activeParticles = mutableStateListOf<Particle>()
    private var maxParticles = 500
    private val particlePool = ParticlePool(1000)
    private val random = Random()
    
    var width = 0f
    var height = 0f
    var currentTheme: ThemePreset = ThemePreset.Vaporwave

    /**
     * Updates the engine limits based on performance configuration.
     */
    fun updateConfig(config: PerformanceConfig) {
        // For PopEngine, we cap the burst particles indirectly via maxParticles
        maxParticles = config.maxParticles / 2 // Half of total for pop bursts
        
        // Drain if over limit
        while (activeParticles.size > maxParticles) {
            val p = activeParticles.removeAt(activeParticles.size - 1)
            particlePool.release(p)
        }
    }
    
    private val respawnDelay = 0.8f
    private val popThreshold = 0.65f
    private val spacing = 95f

    // Touch tracking
    private val touchPositions = mutableMapOf<Int, Offset>()
    
    // Callbacks and Managers
    private var onPopListener: (() -> Unit)? = null
    private var hapticManager: HapticManager? = null
    private var audioManager: AudioManager? = null

    fun setHapticManager(manager: HapticManager) {
        hapticManager = manager
    }

    fun setAudioManager(manager: AudioManager) {
        audioManager = manager
    }

    fun setupGrid(w: Float, h: Float) {
        if (width == w && height == h && bubbles.isNotEmpty()) return
        
        width = w
        height = h
        bubbles.clear()
        
        val cols = (width / spacing).toInt()
        val rows = (height / spacing).toInt()
        
        val offsetX = (width - (cols - 1) * spacing) / 2
        val offsetY = (height - (rows - 1) * spacing) / 2
        
        var id = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val bubble = Bubble(
                    id = id++,
                    centerX = offsetX + c * spacing,
                    centerY = offsetY + r * spacing,
                    baseRadius = spacing * 0.45f
                )
                bubble.color = currentTheme.particleColors[bubble.id % currentTheme.particleColors.size]
                bubbles.add(bubble)
            }
        }
    }

    override fun update(deltaTime: Float) {
        // 1. Update Bubbles
        bubbles.forEach { it.update(deltaTime, respawnDelay) }
        
        // 2. Handle current touches for deformation and popping
        bubbles.forEach { bubble ->
            if (bubble.state == BubbleState.Popped) return@forEach
            
            var isBeingPressed = false
            var maxPressure = 0f
            
            touchPositions.values.forEach { pos ->
                val dx = pos.x - bubble.centerX
                val dy = pos.y - bubble.centerY
                val distSq = dx * dx + dy * dy
                val radiusSq = bubble.baseRadius * bubble.baseRadius
                
                if (distSq < radiusSq) {
                    isBeingPressed = true
                    val dist = sqrt(distSq.toDouble()).toFloat()
                    val pressure = 1f - (dist / bubble.baseRadius)
                    maxPressure = max(maxPressure, pressure)
                }
            }
            
            if (isBeingPressed) {
                bubble.state = BubbleState.Deforming
                bubble.deformationProgress = max(bubble.deformationProgress, maxPressure)
                bubble.currentRadius = bubble.baseRadius * (1f - bubble.deformationProgress * 0.5f)
                
                if (bubble.currentRadius < bubble.baseRadius * popThreshold) {
                    popBubble(bubble)
                }
            } else if (bubble.state == BubbleState.Deforming) {
                bubble.state = BubbleState.Normal
            }
        }

        // 3. Update Particles
        var i = 0
        while (i < activeParticles.size) {
            val p = activeParticles[i]
            p.update(deltaTime)
            if (p.life <= 0f) {
                activeParticles.removeAt(i)
                particlePool.release(p)
            } else {
                i++
            }
        }
    }

    fun setOnPopListener(listener: () -> Unit) {
        onPopListener = listener
    }

    private fun popBubble(bubble: Bubble) {
        bubble.state = BubbleState.Popped
        onPopListener?.invoke()
        hapticManager?.popBubble()
        audioManager?.playSfx(SfxId.POP)
        
        // Spawn burst particles
        repeat(15) {
            spawnParticle(bubble.centerX, bubble.centerY, bubble.color)
        }
    }

    private fun spawnParticle(x: Float, y: Float, color: Color) {
        val p = particlePool.acquire()
        val angle = random.nextFloat() * 2.0 * Math.PI
        val speed = 300f + random.nextFloat() * 600f
        val vx = (Math.cos(angle) * speed).toFloat()
        val vy = (Math.sin(angle) * speed).toFloat()
        val radius = 4f + random.nextFloat() * 10f
        val decay = 0.8f + random.nextFloat() * 1.2f
        
        p.reset(x, y, vx, vy, radius, color, decay)
        activeParticles.add(p)
    }

    override fun reset() {
        bubbles.forEach { it.reset() }
        activeParticles.forEach { particlePool.release(it) }
        activeParticles.clear()
        touchPositions.clear()
    }

    fun updateTouch(id: Int, position: Offset?) {
        if (position == null) {
            touchPositions.remove(id)
        } else {
            touchPositions[id] = position
        }
    }
    
    fun updateTheme(theme: ThemePreset) {
        currentTheme = theme
        bubbles.forEach { bubble ->
            bubble.color = theme.particleColors[bubble.id % theme.particleColors.size]
        }
    }
}
