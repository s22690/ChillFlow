package com.example.chillflow.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Defines aesthetic presets for the Fluid Canvas.
 */
data class ThemePreset(
    val name: String,
    val background: Color,
    val particleColors: List<Color>,
    val rippleColor: Color,
    val isLocked: Boolean = false
) {
    companion object {
        val Vaporwave = ThemePreset(
            name = "Vaporwave",
            background = Color(0xFF1B0B2E),
            particleColors = listOf(
                Color(0xFFFF71CE), // Pastel Pink
                Color(0xFF01CDFE), // Cyan
                Color(0xFF05FFA1), // Neon Green
                Color(0xFFB967FF), // Purple
                Color(0xFFFFFb96)  // Pastel Yellow
            ),
            rippleColor = Color(0xFFFF71CE),
            isLocked = false
        )

        val NeonCyberpunk = ThemePreset(
            name = "Neon Cyberpunk",
            background = Color(0xFF000000),
            particleColors = listOf(
                Color(0xFF00F5FF), // Electric Blue
                Color(0xFFFF0099), // Hot Pink
                Color(0xFFCCFF00), // Neon Yellow
                Color(0xFF8A2BE2)  // Blue Violet
            ),
            rippleColor = Color(0xFF00F5FF),
            isLocked = true
        )

        val DarkModeSynthwave = ThemePreset(
            name = "Dark Mode Synthwave",
            background = Color(0xFF120458),
            particleColors = listOf(
                Color(0xFFFF0055), // Red-Pink
                Color(0xFFFF9933), // Orange
                Color(0xFF00FFCC), // Teal
                Color(0xFF9933FF)  // Purple
            ),
            rippleColor = Color(0xFFFF9933),
            isLocked = true
        )

        val MidnightAurora = ThemePreset(
            name = "Midnight Aurora",
            background = Color(0xFF0D1B2A),
            particleColors = listOf(
                Color(0xFF00FF87), // Emerald
                Color(0xFF60EFFF), // Sky Blue
                Color(0xFFB794F4), // Soft Purple
                Color(0xFFF6AD55)  // Peach
            ),
            rippleColor = Color(0xFF00FF87),
            isLocked = true
        )

        val SolarFlare = ThemePreset(
            name = "Solar Flare",
            background = Color(0xFF2D0000),
            particleColors = listOf(
                Color(0xFFFFD700), // Gold
                Color(0xFFFF4500), // OrangeRed
                Color(0xFFFF0000), // Red
                Color(0xFFFF8C00)  // DarkOrange
            ),
            rippleColor = Color(0xFFFFD700),
            isLocked = true
        )

        val all = listOf(Vaporwave, NeonCyberpunk, DarkModeSynthwave, MidnightAurora, SolarFlare)
    }
}
