package com.example.chillflow.ui.navigation

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.math.abs

/**
 * A wrapper that detects horizontal swipes to navigate between primary modules.
 */
@Composable
fun SwipeNavigationWrapper(
    backStack: NavBackStack<NavKey>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val primaryModules = listOf(
        ChillFlowRoute.Home,
        ChillFlowRoute.Playground,
        ChillFlowRoute.HapticPlayground,
        ChillFlowRoute.Module2
    )

    Box(
        modifier = modifier.pointerInput(backStack) {
            awaitPointerEventScope {
                while (true) {
                    // Use Initial pass to intercept gestures before children (like the Fluid Canvas) consume them
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var totalDragX = 0f
                    val threshold = 100.dp.toPx()
                    var swiped = false

                    horizontalDrag(down.id) { change ->
                        if (!swiped) {
                            totalDragX += change.positionChange().x
                            if (abs(totalDragX) > threshold) {
                                swiped = true
                                val direction = if (totalDragX > 0) -1 else 1 // Positive is right swipe (go back/left), Negative is left swipe (go forward/right)
                                navigate(backStack, primaryModules, direction)
                                change.consume()
                            }
                        }
                    }
                }
            }
        }
    ) {
        content()
    }
}

private fun navigate(
    backStack: NavBackStack<NavKey>,
    modules: List<ChillFlowRoute>,
    direction: Int
) {
    val current = backStack.lastOrNull() ?: return
    val currentIndex = modules.indexOfFirst { it::class == current::class }
    
    if (currentIndex != -1) {
        val nextIndex = currentIndex + direction
        if (nextIndex in modules.indices) {
            val nextRoute = modules[nextIndex]
            
            // If the next route is already the one below current, just pop
            if (backStack.size > 1 && backStack[backStack.size - 2]::class == nextRoute::class) {
                backStack.removeAt(backStack.size - 1)
            } else {
                // Otherwise replace the top
                backStack.removeAt(backStack.size - 1)
                backStack.add(nextRoute)
            }
        }
    }
}
