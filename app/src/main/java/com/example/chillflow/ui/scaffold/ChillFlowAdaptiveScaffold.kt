package com.example.chillflow.ui.scaffold

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.chillflow.ui.navigation.ChillFlowRoute
import com.example.chillflow.ui.screens.HapticPlaygroundScreen
import com.example.chillflow.ui.screens.HomeScreen
import com.example.chillflow.ui.screens.Module2Screen
import com.example.chillflow.ui.screens.PlaygroundScreen
import com.example.chillflow.ui.theme.ChillFlowTheme

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ChillFlowAdaptiveScaffold(
    backStack: NavBackStack<NavKey>,
    modifier: Modifier = Modifier
) {
    val windowAdaptiveInfo = currentWindowAdaptiveInfo()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategy = listDetailStrategy,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<ChillFlowRoute.Home>(
                metadata = ListDetailSceneStrategy.listPane()
            ) {
                HomeScreen(
                    onNavigateToPlayground = {
                        backStack.add(ChillFlowRoute.Playground)
                    },
                    onNavigateToHapticPlayground = {
                        backStack.add(ChillFlowRoute.HapticPlayground)
                    }
                )
            }
            entry<ChillFlowRoute.Playground>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) {
                PlaygroundScreen()
            }
            entry<ChillFlowRoute.HapticPlayground>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) {
                HapticPlaygroundScreen()
            }
            entry<ChillFlowRoute.Module2>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) {
                Module2Screen()
            }
            entry<ChillFlowRoute.StressModule>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { route ->
                PlaygroundScreen(id = route.id)
            }
        }
    )
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait")
@Composable
fun ChillFlowAdaptiveScaffoldPreview() {
    ChillFlowTheme {
        val backStack = remember { NavBackStack<NavKey>(ChillFlowRoute.Home) }
        ChillFlowAdaptiveScaffold(backStack = backStack)
    }
}

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
fun ChillFlowAdaptiveScaffoldTabletPreview() {
    ChillFlowTheme {
        val backStack = remember { NavBackStack<NavKey>(ChillFlowRoute.Home, ChillFlowRoute.Playground) }
        ChillFlowAdaptiveScaffold(backStack = backStack)
    }
}
