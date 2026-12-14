package com.spotted.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.spotted.app.data.PlantType
import com.spotted.app.theme.SpottedColors
import com.spotted.app.theme.SpottedTheme
import com.spotted.app.ui.components.BottomTabBar
import com.spotted.app.ui.components.Tab
import com.spotted.app.ui.screens.CameraScreen
import com.spotted.app.ui.screens.ClassifyScreen
import com.spotted.app.ui.screens.HomeScreen
import com.spotted.app.ui.screens.PlantsScreen

/**
 * Root composable. Navigation is plain state: the selected [Tab], plus an optional plant whose
 * camera screen is pushed on top of the tabs.
 */
@Composable
fun App(
    /** Hook for the future camera/model integration. Currently a no-op. */
    onCapture: (PlantType) -> Unit = {},
) {
    SpottedTheme {
        var tab by remember { mutableStateOf(Tab.Home) }
        var cameraPlant by remember { mutableStateOf<PlantType?>(null) }

        PlatformBackHandler(enabled = cameraPlant != null) { cameraPlant = null }

        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(SpottedColors.Background, SpottedColors.BackgroundAlt))),
        ) {
            AnimatedContent(
                targetState = cameraPlant,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith (fadeOut())
                    } else {
                        fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
                label = "root",
            ) { plant ->
                if (plant != null) {
                    CameraScreen(plant = plant, onBack = { cameraPlant = null }, onCapture = onCapture)
                } else {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = tab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tabs",
                            ) { current ->
                                when (current) {
                                    Tab.Home -> HomeScreen(
                                        onStartClassify = { tab = Tab.Classify },
                                        onOpenPlants = { tab = Tab.Plants },
                                    )
                                    Tab.Classify -> ClassifyScreen(onPlantSelected = { cameraPlant = it })
                                    Tab.Plants -> PlantsScreen()
                                }
                            }
                        }
                        BottomTabBar(selected = tab, onSelect = { tab = it })
                    }
                }
            }
        }
    }
}
