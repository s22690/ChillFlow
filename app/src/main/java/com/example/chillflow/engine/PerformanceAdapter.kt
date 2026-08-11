package com.example.chillflow.engine

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Hardware tiers based on device capabilities.
 */
enum class PerformanceTier {
    LOW, MID, HIGH
}

/**
 * Current performance configuration derived from tier and environmental state.
 */
data class PerformanceConfig(
    val maxParticles: Int,
    val targetFps: Int,
    val isPowerSaving: Boolean,
    val thermalThrottled: Boolean = false
)

val LocalPerformanceAdapter = staticCompositionLocalOf<PerformanceAdapter> {
    error("No PerformanceAdapter provided")
}

/**
 * Manages auto-scaling of the engine based on hardware tier, battery state, and thermal status.
 */
class PerformanceAdapter(private val context: Context) {
    
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    
    val tier: PerformanceTier = detectTier()
    var totalRamGb: Long = 0
        private set
    
    var config by mutableStateOf(calculateConfig())
        private set

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateConfig()
        }
    }

    init {
        // Monitor Power Save Mode
        context.registerReceiver(
            powerReceiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        )

        // Monitor Thermal Status (API 29+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            powerManager.addThermalStatusListener { status ->
                val throttled = status >= PowerManager.THERMAL_STATUS_MODERATE
                if (config.thermalThrottled != throttled) {
                    updateConfig()
                }
            }
        }
    }

    /**
     * Detects the hardware tier based on total RAM.
     */
    private fun detectTier(): PerformanceTier {
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        totalRamGb = memoryInfo.totalMem / (1024 * 1024 * 1024)
        
        return when {
            totalRamGb >= 8 -> PerformanceTier.HIGH
            totalRamGb >= 4 -> PerformanceTier.MID
            else -> PerformanceTier.LOW
        }
    }

    /**
     * Triggers a config recalculation.
     */
    private fun updateConfig() {
        config = calculateConfig()
    }

    /**
     * Calculates limits based on tier and current device state.
     */
    private fun calculateConfig(): PerformanceConfig {
        val isPowerSave = powerManager.isPowerSaveMode
        val isThermalThrottled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            powerManager.currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
        } else false

        var maxParticles = when (tier) {
            PerformanceTier.HIGH -> 2000
            PerformanceTier.MID -> 1000
            PerformanceTier.LOW -> 500
        }

        var targetFps = when (tier) {
            PerformanceTier.HIGH -> 120
            PerformanceTier.MID -> 60
            PerformanceTier.LOW -> 30
        }

        // Apply throttling
        if (isPowerSave || isThermalThrottled) {
            maxParticles /= 2
            if (targetFps > 60) targetFps = 60
        }

        return PerformanceConfig(
            maxParticles = maxParticles,
            targetFps = targetFps,
            isPowerSaving = isPowerSave,
            thermalThrottled = isThermalThrottled
        )
    }

    fun onDestroy() {
        try {
            context.unregisterReceiver(powerReceiver)
        } catch (e: Exception) {
            // Already unregistered or not registered
        }
    }
}
