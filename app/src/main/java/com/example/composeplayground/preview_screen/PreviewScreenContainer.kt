package com.example.composeplayground.preview_screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composeplayground.core.model.PlaygroundExperiment
import com.example.composeplayground.core.transition.originBubbleShape
import com.example.composeplayground.core.transition.pixelGlitchTransition

@Composable
fun PreviewScreenContainer(
    experiment: PlaygroundExperiment,
    bubbleOrigin: Offset,
    isExitingWithPixelGlitch: Boolean,
    onFallbackExit: () -> Unit
) {
    var bubbleExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { bubbleExpanded = true }

    val bubbleProgress by animateFloatAsState(
        targetValue = if (bubbleExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "BubbleExpand"
    )

    val pixelExitProgress by animateFloatAsState(
        targetValue = if (isExitingWithPixelGlitch) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "PixelGlitchExit"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (bubbleProgress < 0.99f) {
                    Modifier.clip(originBubbleShape(bubbleProgress, bubbleOrigin))
                } else {
                    Modifier
                }
            )
            .pixelGlitchTransition(pixelExitProgress)
    ) {
        // Konten interaktif dari masing-masing eksperimen
        experiment.previewContent()

        // Overlay HUD petunjuk shake
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "RUNNING // ${experiment.title.uppercase()}",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SHAKE PHONE TO RETURN TO CODE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onFallbackExit,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Simulate Shake",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}