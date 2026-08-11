package com.example.chillflow.engine

import androidx.compose.ui.graphics.Color

/**
 * Represents a single particle in the simulation.
 * Optimized for reuse in an ObjectPool.
 */
class Particle {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var radius: Float = 0f
    var baseColor: Color = Color.White
    var color: Color = Color.White
    var alpha: Float = 1f
    var life: Float = 1f // 1.0 (new) to 0.0 (dead)
    var decay: Float = 0.01f
    var mass: Float = 1f

    fun reset(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        radius: Float,
        color: Color,
        decay: Float
    ) {
        this.x = x
        this.y = y
        this.vx = vx
        this.vy = vy
        this.radius = radius
        this.baseColor = color
        this.color = color
        this.alpha = 1f
        this.life = 1f
        this.decay = decay
        this.mass = radius / 10f // Mass proportional to size
    }

    fun update(deltaTime: Float) {
        x += vx * deltaTime
        y += vy * deltaTime
        life -= decay * deltaTime
        if (life < 0f) life = 0f
        
        // Update alpha based on life
        alpha = life

        // Color transition based on velocity
        val speedSq = (vx * vx) + (vy * vy)
        val speed = kotlin.math.sqrt(speedSq)
        val hotFactor = (speed / 1000f).coerceIn(0f, 1f)
        
        // Interpolate between base color and a "hot" color (e.g., Yellow/White)
        color = lerpColor(baseColor, Color.White, hotFactor)
    }

    private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
        return Color(
            red = start.red + (end.red - start.red) * fraction,
            green = start.green + (end.green - start.green) * fraction,
            blue = start.blue + (end.blue - start.blue) * fraction,
            alpha = start.alpha + (end.alpha - start.alpha) * fraction
        )
    }
}
