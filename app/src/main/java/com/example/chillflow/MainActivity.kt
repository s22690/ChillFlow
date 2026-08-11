package com.example.chillflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation3.runtime.rememberNavBackStack
import com.example.chillflow.ads.AdManager
import com.example.chillflow.audio.AudioManager
import com.example.chillflow.audio.BgmId
import com.example.chillflow.audio.LocalAudioManager
import com.example.chillflow.engine.LocalPerformanceAdapter
import com.example.chillflow.engine.PerformanceAdapter
import com.example.chillflow.ui.navigation.ChillFlowRoute
import com.example.chillflow.ui.navigation.SwipeNavigationWrapper
import com.example.chillflow.ui.scaffold.ChillFlowAdaptiveScaffold
import com.example.chillflow.ui.theme.ChillFlowTheme
import com.google.android.gms.ads.MobileAds

val LocalAdManager = staticCompositionLocalOf<AdManager> {
    error("No AdManager provided")
}

/**
 * MainActivity for ChillFlow.
 * Configured with Edge-to-Edge and Immersive Sticky Mode for an uninterrupted experience.
 */
class MainActivity : ComponentActivity() {
    private lateinit var performanceAdapter: PerformanceAdapter
    private lateinit var audioManager: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable Edge-to-Edge support
        enableEdgeToEdge()

        // Initialize AdMob SDK
        MobileAds.initialize(this) {}
        
        val adManager = AdManager(this)
        performanceAdapter = PerformanceAdapter(this)
        audioManager = AudioManager(this).apply {
            playBgm(BgmId.LOFI)
        }
        
        // Configure Immersive Sticky Mode
        configureImmersiveMode()
        
        setContent {
            CompositionLocalProvider(
                LocalAdManager provides adManager,
                LocalPerformanceAdapter provides performanceAdapter,
                LocalAudioManager provides audioManager
            ) {
                ChillFlowTheme {
                    val backStack = rememberNavBackStack(ChillFlowRoute.Playground)
                    
                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { paddingValues ->
                        SwipeNavigationWrapper(
                            backStack = backStack,
                            modifier = Modifier.padding(paddingValues)
                        ) {
                            ChillFlowAdaptiveScaffold(
                                backStack = backStack
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        performanceAdapter.onDestroy()
        audioManager.release()
    }

    /**
     * Hides system bars and sets behavior to transient bars by swipe.
     */
    private fun configureImmersiveMode() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    }
}
