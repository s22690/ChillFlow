package com.example.chillflow.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation routes for ChillFlow.
 */
sealed interface ChillFlowRoute : NavKey {
    @Serializable
    data object Home : ChillFlowRoute

    @Serializable
    data object Playground : ChillFlowRoute

    @Serializable
    data object HapticPlayground : ChillFlowRoute

    @Serializable
    data object Module2 : ChillFlowRoute

    @Serializable
    data class StressModule(val id: String) : ChillFlowRoute
}
