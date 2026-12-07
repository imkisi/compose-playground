package com.example.composeplayground.preview_screen.experiments

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MagneticGridPreview() {
    var rawTouch by remember { mutableStateOf(Offset.Unspecified) }
    val isTouching = rawTouch != Offset.Unspecified

    // Interpolasi pegas untuk posisi magnet dan kekuatan medan tarik
    val smoothTouch by animateOffsetAsState(
        targetValue = if (isTouching) rawTouch else Offset.Zero,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 240f),
        label = "MagneticPosition"
    )
    val fieldStrength by animateFloatAsState(
        targetValue = if (isTouching) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 200f),
        label = "MagneticStrength"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0F14))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        rawTouch = down.position
                        do {
                            val event = awaitPointerEvent()
                            val activeChange = event.changes.firstOrNull()
                            if (activeChange != null && activeChange.pressed) {
                                rawTouch = activeChange.position
                            }
                        } while (event.changes.any { it.pressed })
                        rawTouch = Offset.Unspecified
                    }
                }
        ) {
            val spacing = 26.dp.toPx()
            val influenceRadius = 160.dp.toPx()
            val cols = (size.width / spacing).toInt() + 1
            val rows = (size.height / spacing).toInt() + 1

            for (col in 0..cols) {
                for (row in 0..rows) {
                    val basePos = Offset(col * spacing, row * spacing)
                    val delta = smoothTouch - basePos
                    val distance = delta.getDistance()

                    val proximity = if (fieldStrength > 0.001f && distance < influenceRadius) {
                        val normalized = 1f - (distance / influenceRadius)
                        normalized * normalized * fieldStrength
                    } else {
                        0f
                    }

                    val pullOffset = delta * (proximity * 0.45f)
                    val dotRadius = (2.2.dp.toPx()) + (proximity * 4.5.dp.toPx())
                    val dotColor = if (proximity > 0.05f) {
                        Color(0xFF0051FF).copy(alpha = 0.4f + proximity * 0.6f)
                    } else {
                        Color(0xFF2B3140)
                    }

                    drawCircle(
                        color = dotColor,
                        radius = dotRadius,
                        center = basePos + pullOffset
                    )
                }
            }

            // Cincin indikator medan magnet saat layar disentuh
            if (fieldStrength > 0.01f) {
                drawCircle(
                    color = Color(0xFF0051FF).copy(alpha = 0.15f * fieldStrength),
                    radius = influenceRadius * 0.5f * fieldStrength,
                    center = smoothTouch
                )
            }
        }

        Text(
            text = "TOUCH & DRAG ANYWHERE",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 120.dp)
        )
    }
}