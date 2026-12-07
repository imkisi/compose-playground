package com.example.composeplayground.preview_screen.experiments

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrbitalNodesPreview() {
    var phase by remember { mutableFloatStateOf(0f) }
    var isBoosted by remember { mutableStateOf(false) }

    val speedMultiplier by animateFloatAsState(
        targetValue = if (isBoosted) 3.0f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 200f),
        label = "OrbitalSpeed"
    )

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                phase += 0.022f * speedMultiplier
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0051FF))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isBoosted = true
                        tryAwaitRelease()
                        isBoosted = false
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = 105.dp.toPx()
            val nodeCount = 12

            // Cincin lintasan orbit referensi
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = baseRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Hitung koordinat seluruh node harmonik
            val nodes = List(nodeCount) { i ->
                val angle = phase + (i * (2.0 * PI / nodeCount))
                val harmonicWave = sin(angle * 3.0 + phase).toFloat() * 38.dp.toPx()
                val radius = baseRadius + harmonicWave
                Offset(
                    x = center.x + cos(angle).toFloat() * radius,
                    y = center.y + sin(angle).toFloat() * radius
                )
            }

            // Garis jaring poligon luar & garis silang pusat
            for (i in nodes.indices) {
                val next = nodes[(i + 1) % nodes.size]
                val opposite = nodes[(i + nodeCount / 2) % nodes.size]

                drawLine(
                    color = Color.White.copy(alpha = 0.30f),
                    start = nodes[i],
                    end = next,
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.10f),
                    start = nodes[i],
                    end = opposite,
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Titik inti pusat & partikel node
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = 4.dp.toPx(),
                center = center
            )

            nodes.forEachIndexed { index, pos ->
                val radius = if (index % 2 == 0) 9.dp.toPx() else 5.dp.toPx()
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = pos
                )
            }
        }

        Text(
            text = if (isBoosted) "OVERDRIVE // 3.0X" else "HOLD SCREEN TO ACCELERATE",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 340.dp)
        )
    }
}