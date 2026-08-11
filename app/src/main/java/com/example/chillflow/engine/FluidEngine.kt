package com.example.chillflow.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.chillflow.audio.AudioManager
import com.example.chillflow.audio.SfxId
import com.example.chillflow.haptics.HapticManager
import com.example.chillflow.ui.theme.ThemePreset
import java.util.Random

/**
 * Represents a visual ripple effect on the canvas.
 */
class Ripple(
    val x: Float,
    val y: Float,
    var radius: Float = 0f,
    val maxRadius: Float = 500f,
    var life: Float = 1f,
    val speed: Float = 600f
) {
    fun update(deltaTime: Float) {
        radius += speed * deltaTime
        life -= deltaTime * 1.2f
    }
    
    val isDead: Boolean get() = life <= 0f || radius >= maxRadius
}

/**
 * High-performance Particle Engine core.
 * Uses object pooling and optimized calculations to handle hundreds of particles.
 */
class FluidEngine : PhysicsEngine {
    private var maxParticles = 1200
    private val pool = ParticlePool(2000) // Increase pool capacity to handle High Tier max
    val activeParticles = ArrayList<Particle>(2000)
    val activeRipples = mutableListOf<Ripple>()
    private val random = Random()

    var width: Float = 0f
    var height: Float = 0f

    /**
     * Updates the engine limits based on performance configuration.
     */
    fun updateConfig(config: PerformanceConfig) {
        maxParticles = config.maxParticles
        
        // Drain if over limit
        while (activeParticles.size > maxParticles) {
            val p = activeParticles.removeAt(activeParticles.size - 1)
            pool.release(p)
        }
    }

    // Multi-touch interaction state
    val touchPositions = mutableMapOf<Int, Offset>()
    
    // Theme state
    var currentTheme: ThemePreset = ThemePreset.Vaporwave

    // Ripple emission state
    private val rippleEmissionInterval = 0.6f
    private val touchTimers = mutableMapOf<Int, Float>()

    // Haptics and Audio
    private var hapticManager: HapticManager? = null
    private var audioManager: AudioManager? = null

    fun setHapticManager(manager: HapticManager) {
        hapticManager = manager
    }

    fun setAudioManager(manager: AudioManager) {
        audioManager = manager
    }

    // Physics parameters
    private val gravity = 200f
    private val friction = 0.97f
    private val repulsionStrength = 100f
    private val minDistanceSq = 1600f // 40 pixels squared
    private val forceFieldRadius = 350f
    private val forceFieldStrength = -4000f
    private val rippleForceStrength = 5000f

    override fun update(deltaTime: Float) {
        val count = activeParticles.size

        // 1. Update Ripples
        val rippleIterator = activeRipples.iterator()
        while (rippleIterator.hasNext()) {
            val ripple = rippleIterator.next()
            ripple.update(deltaTime)
            if (ripple.isDead) {
                rippleIterator.remove()
            }
        }

        // 2. Particle-to-particle repulsion (Optimized subset)
        // For performance, we only do this every few frames or for a subset, 
        // but here we keep it simple for small counts.
        for (i in 0 until count) {
            val p1 = activeParticles[i]
            // Only check nearby particles (spatial partitioning would be better but overkill for 1000)
            for (j in (i + 1) until count) {
                val p2 = activeParticles[j]
                val dx = p2.x - p1.x
                val dy = p2.y - p1.y
                val distSq = dx * dx + dy * dy
                
                if (distSq < minDistanceSq && distSq > 0.01f) {
                    val dist = kotlin.math.sqrt(distSq)
                    val force = (minDistanceSq / distSq) * repulsionStrength * deltaTime
                    val nx = dx / dist
                    val ny = dy / dist
                    
                    p1.vx -= nx * force / p1.mass
                    p1.vy -= ny * force / p1.mass
                    p2.vx += nx * force / p2.mass
                    p2.vy += ny * force / p2.mass
                }
            }
        }

        // 3. Apply force fields and emit ripples from all touch points
        touchPositions.forEach { (id, pos) ->
            applyForceField(pos.x, pos.y, forceFieldRadius, forceFieldStrength, deltaTime)
            
            // Periodic ripple emission
            val timer = touchTimers.getOrDefault(id, 0f) + deltaTime
            if (timer >= rippleEmissionInterval) {
                addRipple(pos.x, pos.y)
                touchTimers[id] = 0f
            } else {
                touchTimers[id] = timer
            }
        }
        
        // Cleanup timers
        if (touchTimers.size > touchPositions.size) {
            touchTimers.keys.retainAll(touchPositions.keys)
        }

        // 4. Apply ripple displacement
        for (ripple in activeRipples) {
            applyRippleForce(ripple, deltaTime)
        }

        // 5. Update Particle physics and boundaries
        var i = 0
        while (i < activeParticles.size) {
            val p = activeParticles[i]
            p.update(deltaTime)

            p.vy += gravity * deltaTime
            p.vx *= friction
            p.vy *= friction

            // Boundary collision
            if (p.x < 0) {
                p.vx *= -0.5f
                p.x = 0f
            } else if (p.x > width) {
                p.vx *= -0.5f
                p.x = width
            }
            
            if (p.y < 0) {
                p.vy *= -0.5f
                p.y = 0f
            } else if (p.y > height) {
                p.vy *= -0.5f
                p.y = height
            }

            if (p.life <= 0f) {
                activeParticles.removeAt(i)
                pool.release(p)
            } else {
                i++
            }
        }
    }

    private fun applyForceField(x: Float, y: Float, radius: Float, strength: Float, deltaTime: Float) {
        val radiusSq = radius * radius
        for (p in activeParticles) {
            val dx = p.x - x
            val dy = p.y - y
            val distSq = dx * dx + dy * dy
            
            if (distSq < radiusSq && distSq > 0.01f) {
                val dist = kotlin.math.sqrt(distSq)
                val force = (1f - dist / radius) * strength * deltaTime
                val nx = dx / dist
                val ny = dy / dist
                
                p.vx += nx * force
                p.vy += ny * force
            }
        }
    }

    private fun applyRippleForce(ripple: Ripple, deltaTime: Float) {
        val rippleThickness = 40f
        val innerRadius = ripple.radius - rippleThickness
        val outerRadius = ripple.radius + rippleThickness
        
        val innerRadiusSq = innerRadius * innerRadius
        val outerRadiusSq = outerRadius * outerRadius

        for (p in activeParticles) {
            val dx = p.x - ripple.x
            val dy = p.y - ripple.y
            val distSq = dx * dx + dy * dy
            
            if (distSq > innerRadiusSq && distSq < outerRadiusSq) {
                val dist = kotlin.math.sqrt(distSq)
                val nx = dx / dist
                val ny = dy / dist
                
                // Push particles along the ripple front
                val strength = rippleForceStrength * ripple.life * deltaTime
                p.vx += nx * strength
                p.vy += ny * strength
            }
        }
    }

    fun addRipple(x: Float, y: Float) {
        if (activeRipples.size < 10) { // Limit ripples for performance
            activeRipples.add(Ripple(x, y))
            audioManager?.playSfx(SfxId.RIPPLE)
        }
    }

    fun spawnParticle(x: Float, y: Float, initialVx: Float = 0f, initialVy: Float = 0f) {
        if (activeParticles.size < maxParticles) {
            val p = pool.acquire()
            val vx = initialVx + (random.nextFloat() - 0.5f) * 300f
            val vy = initialVy + (random.nextFloat() - 0.5f) * 300f
            val radius = 6f + random.nextFloat() * 10f
            
            // Use current theme colors
            val themeColors = currentTheme.particleColors
            val baseColor = themeColors[random.nextInt(themeColors.size)]
            
            val decay = 0.2f + random.nextFloat() * 0.3f
            p.reset(x, y, vx, vy, radius, baseColor, decay)
            activeParticles.add(p)
        }
    }

    override fun reset() {
        for (p in activeParticles) {
            pool.release(p)
        }
        activeParticles.clear()
        activeRipples.clear()
        touchPositions.clear()
    }
}
