package com.example.chillflow.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

/**
 * Haptic Management Engine for ChillFlow.
 * Handles hardware detection, specialized tactile profiles, and fallback logic for older devices.
 */
class HapticManager(private val context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val hasVibrator: Boolean = vibrator?.hasVibrator() ?: false
    private val hasAmplitudeControl: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.hasAmplitudeControl() ?: false
    } else {
        false
    }

    /**
     * A crisp, short-amplitude impulse.
     * Uses VibrationEffect.Composition on supported devices (API 30+) to combine a "tick" and a "click".
     */
    fun popBubble() {
        if (!hasVibrator) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && 
            vibrator?.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_TICK,
                VibrationEffect.Composition.PRIMITIVE_CLICK
            ) == true
        ) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f)
                .compose()
            vibrator.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Fallback to predefined click on API 29+
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            // Standard fallback for older devices
            fallbackVibrate(15)
        }
    }

    /**
     * A micro-textured continuous waveform to simulate dragging.
     */
    fun fluidDrag() {
        if (!hasVibrator) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasAmplitudeControl) {
            // micro-textured continuous waveform
            val timings = longArrayOf(0, 10, 20, 10)
            val amplitudes = intArrayOf(0, 40, 0, 60)
            val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
            vibrator?.vibrate(effect)
        } else {
            // Subtle short pulse as fallback
            fallbackVibrate(5)
        }
    }

    /**
     * A sharp transient effect for high-intensity interactions.
     */
    fun sliceObject() {
        if (!hasVibrator) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(20, 255)
            vibrator?.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(20)
        }
    }

    /**
     * Generic fallback mechanism that avoids crashes and provides basic feedback.
     */
    private fun fallbackVibrate(milliseconds: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(milliseconds)
            }
        } catch (e: Exception) {
            Log.e("HapticManager", "Fallback vibration failed", e)
        }
    }
}
