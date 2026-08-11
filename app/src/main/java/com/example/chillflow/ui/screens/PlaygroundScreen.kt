package com.example.chillflow.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.chillflow.LocalAdManager
import com.example.chillflow.ads.AdManager
import com.example.chillflow.audio.LocalAudioManager
import com.example.chillflow.engine.FluidEngine
import com.example.chillflow.engine.LocalPerformanceAdapter
import com.example.chillflow.haptics.HapticManager
import com.example.chillflow.ui.audio.AudioSettingsPanel
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import com.example.chillflow.ui.components.*
import com.example.chillflow.ui.theme.ChillFlowTheme
import com.example.chillflow.ui.theme.ThemePreset
import kotlinx.coroutines.isActive

/**
 * The core interactive playground for ChillFlow.
 * Supports multi-touch ripples and dynamic theme switching.
 */
@Composable
fun PlaygroundScreen(
    modifier: Modifier = Modifier,
    id: String? = null
) {
    val context = LocalContext.current
    val performanceAdapter = LocalPerformanceAdapter.current
    val hapticManager = remember { HapticManager(context) }
    val audioManager = LocalAudioManager.current
    val adManager = LocalAdManager.current
    val activity = context as? Activity
    
    val engine = remember { 
        FluidEngine().apply { 
            setHapticManager(hapticManager)
            setAudioManager(audioManager)
        } 
    }
    
    var currentTheme by remember { mutableStateOf(ThemePreset.all[0]) }
    // User requirement: Theme 0 unlocked by default, Themes 1 & 2 locked.
    // We track unlocked themes by name.
    var unlockedThemeNames by remember { mutableStateOf(setOf(ThemePreset.all[0].name)) }
    
    var showPerformanceDashboard by remember { mutableStateOf(false) }
    var showAudioSettings by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    
    // Preload ads on launch
    LaunchedEffect(Unit) {
        adManager.preloadRewardedAd(AdManager.TEST_REWARDED_AD_UNIT_ID)
    }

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
        engine.currentTheme = currentTheme
    }
    
    // Game loop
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
            FluidCanvasScreen(
                engine = engine,
                currentTheme = currentTheme,
                hapticManager = hapticManager,
                frameTime = frameTime,
                modifier = Modifier.weight(1f)
            )
            
            // Note: AmbientNativeAdView moved to SettingsSideSheet per refactor requirements.
        }

        // Top UI Controls
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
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
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // User requirement: Theme pills
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemePreset.all.forEach { theme ->
                        ThemePill(
                            theme = theme,
                            isSelected = theme.name == currentTheme.name,
                            isUnlocked = !theme.isLocked || unlockedThemeNames.contains(theme.name),
                            onClick = {
                                val isUnlocked = !theme.isLocked || unlockedThemeNames.contains(theme.name)
                                if (isUnlocked) {
                                    currentTheme = theme
                                    hapticManager.popBubble()
                                } else {
                                    activity?.let {
                                        adManager.showRewardedAd(
                                            activity = it,
                                            adUnitId = AdManager.TEST_REWARDED_AD_UNIT_ID,
                                            onRewardEarned = {
                                                unlockedThemeNames = unlockedThemeNames + theme.name
                                                currentTheme = theme
                                                hapticManager.popBubble()
                                            },
                                            onAdClosedOrFailed = {}
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // User requirement: Settings icon button ⚙️
            IconButton(
                onClick = { 
                    isSettingsOpen = true
                    hapticManager.popBubble()
                },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Overlays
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

        AudioSettingsPanel(
            isVisible = showAudioSettings,
            onDismiss = { showAudioSettings = false },
            currentTheme = currentTheme,
            modifier = Modifier.align(Alignment.CenterEnd)
        )

        SettingsSideSheet(
            isVisible = isSettingsOpen,
            onDismiss = { isSettingsOpen = false },
            themes = ThemePreset.all,
            currentTheme = currentTheme,
            unlockedThemeNames = unlockedThemeNames,
            onThemeSelect = { selectedTheme ->
                val isUnlocked = !selectedTheme.isLocked || unlockedThemeNames.contains(selectedTheme.name)
                if (isUnlocked) {
                    currentTheme = selectedTheme
                    isSettingsOpen = false
                    hapticManager.popBubble()
                } else {
                    // Trigger rewarded ad to unlock using the updated signature
                    activity?.let {
                        adManager.showRewardedAd(
                            activity = it,
                            adUnitId = AdManager.TEST_REWARDED_AD_UNIT_ID,
                            onRewardEarned = {
                                unlockedThemeNames = unlockedThemeNames + selectedTheme.name
                                currentTheme = selectedTheme
                                isSettingsOpen = false
                                hapticManager.popBubble()
                            },
                            onAdClosedOrFailed = {
                                // Ad failed or was closed without reward
                            }
                        )
                    }
                }
            },
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait")
@Composable
fun PlaygroundScreenPreview() {
    ChillFlowTheme {
        PlaygroundScreen()
    }
}
