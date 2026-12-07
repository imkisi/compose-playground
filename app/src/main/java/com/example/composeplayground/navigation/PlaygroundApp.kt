package com.example.composeplayground.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.composeplayground.code_screen.CodeScreenContainer
import com.example.composeplayground.core.model.PlaygroundExperiment
import com.example.composeplayground.core.sensor.ShakeToExitPreview
import com.example.composeplayground.home.HomeScreen
import com.example.composeplayground.preview_screen.PreviewScreenContainer

sealed interface PlaygroundRoute {
    data object Home : PlaygroundRoute
    data class SourceCode(val experiment: PlaygroundExperiment) : PlaygroundRoute
    data class Preview(
        val experiment: PlaygroundExperiment,
        val playButtonCenter: Offset
    ) : PlaygroundRoute
}

@Composable
fun PlaygroundApp() {
    var currentRoute by remember { mutableStateOf<PlaygroundRoute>(PlaygroundRoute.Home) }
    val haptic = LocalHapticFeedback.current

    // Tangani tombol Back sistem Android agar tidak langsung menutup aplikasi
    BackHandler(enabled = currentRoute !is PlaygroundRoute.Home) {
        currentRoute = when (val route = currentRoute) {
            is PlaygroundRoute.Preview -> PlaygroundRoute.SourceCode(route.experiment)
            is PlaygroundRoute.SourceCode -> PlaygroundRoute.Home
            is PlaygroundRoute.Home -> PlaygroundRoute.Home
        }
    }

    // Aktifkan sensor shake hanya saat layar Preview terbuka
    val activePreview = currentRoute as? PlaygroundRoute.Preview
    ShakeToExitPreview(
        enabled = activePreview != null,
        onShakeDetected = {
            activePreview?.let { preview ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                currentRoute = PlaygroundRoute.SourceCode(preview.experiment)
            }
        }
    )

    AnimatedContent(
        targetState = currentRoute,
        transitionSpec = {
            when {
                // SourceCode -> Preview: Bubble reveal dari tombol Play
                targetState is PlaygroundRoute.Preview -> {
                    fadeIn(tween(550)) togetherWith fadeOut(tween(550, delayMillis = 200))
                }
                // Preview -> SourceCode (Shake): Pixelated dissolve kasar
                initialState is PlaygroundRoute.Preview && targetState is PlaygroundRoute.SourceCode -> {
                    fadeIn(tween(600, delayMillis = 120)) togetherWith fadeOut(tween(650))
                }
                // Home <-> SourceCode: Transisi Fade murni
                else -> {
                    fadeIn(tween(280)) togetherWith fadeOut(tween(280))
                }
            }
        },
        contentKey = { route ->
            when (route) {
                is PlaygroundRoute.Home -> "home"
                is PlaygroundRoute.SourceCode -> "code_${route.experiment.id}"
                is PlaygroundRoute.Preview -> "preview_${route.experiment.id}"
            }
        },
        label = "PlaygroundNavigation"
    ) { route ->
        val isTransitioning = transition.isRunning

        when (route) {
            is PlaygroundRoute.Home -> {
                HomeScreen(
                    experiments = ExperimentRegistry.allExperiments,
                    onSelectExperiment = { exp ->
                        currentRoute = PlaygroundRoute.SourceCode(exp)
                    }
                )
            }

            is PlaygroundRoute.SourceCode -> {
                CodeScreenContainer(
                    experiment = route.experiment,
                    onBackToHome = { currentRoute = PlaygroundRoute.Home },
                    onPlayExperiment = { buttonOrigin ->
                        currentRoute = PlaygroundRoute.Preview(
                            experiment = route.experiment,
                            playButtonCenter = buttonOrigin
                        )
                    }
                )
            }

            is PlaygroundRoute.Preview -> {
                val isExitingToCode = isTransitioning && currentRoute is PlaygroundRoute.SourceCode
                PreviewScreenContainer(
                    experiment = route.experiment,
                    bubbleOrigin = route.playButtonCenter,
                    isExitingWithPixelGlitch = isExitingToCode,
                    onFallbackExit = {
                        currentRoute = PlaygroundRoute.SourceCode(route.experiment)
                    }
                )
            }
        }
    }
}