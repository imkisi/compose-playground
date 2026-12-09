package com.example.composeplayground.preview_screen.experiments

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.intellij.lang.annotations.Language

@Language("AGSL")
private val WATER_RIPPLE_AGSL = """
    uniform shader composable;
    uniform float2 origin;
    uniform float progress;

    half4 main(float2 fragCoord) {
        if (progress <= 0.001 || progress >= 0.999) {
            return composable.eval(fragCoord);
        }
        float dist = distance(fragCoord, origin);
        float radius = progress * 1400.0;
        float band = exp(-abs(dist - radius) * 0.012);
        float wave = sin((dist - radius) * 0.06) * band * (1.0 - progress);

        float2 dir = normalize(fragCoord - origin + 0.0001);
        float2 offsetCoord = fragCoord + dir * wave * 42.0;
        return composable.eval(offsetCoord);
    }
""".trimIndent()

@Composable
fun WaterRipplePreview() {
    var tapCenter by remember { mutableStateOf(Offset.Unspecified) }
    val rippleProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    tapCenter = offset
                    scope.launch {
                        rippleProgress.snapTo(0f)
                        rippleProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing)
                        )
                    }
                }
            }
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    tapCenter != Offset.Unspecified &&
                    rippleProgress.value in 0.001f..0.999f
                ) {
                    Modifier.graphicsLayer {
                        val shader = RuntimeShader(WATER_RIPPLE_AGSL).apply {
                            setFloatUniform("origin", tapCenter.x, tapCenter.y)
                            setFloatUniform("progress", rippleProgress.value)
                        }
                        renderEffect = RenderEffect
                            .createRuntimeShaderEffect(shader, "composable")
                            .asComposeRenderEffect()
                    }
                } else {
                    Modifier
                }
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0A0E1A), Color(0xFF0051FF))
                )
            )
    ) {
        // Pola grid geometris agar distorsi gelombang riak terlihat jelas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            for (x in 0..(size.width / step).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(x * step, 0f),
                    end = Offset(x * step, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (y in 0..(size.height / step).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(0f, y * step),
                    end = Offset(size.width, y * step),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        Text(
            text = "TAP ANYWHERE TO CREATE RIPPLE",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp)
        )
    }
}