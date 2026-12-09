package com.example.composeplayground.preview_screen.experiments

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.intellij.lang.annotations.Language

@Language("AGSL")
private val PROGRESSIVE_SPOTLIGHT_AGSL = """
    uniform shader composable;
    uniform float2 focusPoint;
    uniform float clearRadius;
    uniform float maxBlur;

    half4 main(float2 fragCoord) {
        float dist = distance(fragCoord, focusPoint);
        float factor = smoothstep(clearRadius, clearRadius + 420.0, dist);
        float blurRadius = factor * maxBlur;

        if (blurRadius <= 0.5) {
            return composable.eval(fragCoord);
        }

        // Golden-angle spiral bokeh sampling (16 taps)
        half4 sum = half4(0.0);
        float angle = 0.0;
        for (int i = 0; i < 16; i++) {
            float norm = float(i + 1) / 16.0;
            float r = sqrt(norm) * blurRadius;
            float2 sampleOffset = float2(cos(angle), sin(angle)) * r;
            sum += composable.eval(fragCoord + sampleOffset);
            angle += 2.3999632;
        }
        return sum / 16.0;
    }
""".trimIndent()

@Composable
fun SpotlightBlurPreview() {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var targetFocus by remember { mutableStateOf(Offset.Unspecified) }
    var isTouching by remember { mutableStateOf(false) }

    // Posisi default di tengah layar sebelum jari menyentuh
    val resolvedFocus = if (targetFocus != Offset.Unspecified) {
        targetFocus
    } else {
        Offset(containerSize.width / 2f, containerSize.height / 2f)
    }

    val smoothFocus by animateOffsetAsState(
        targetValue = resolvedFocus,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "SpotlightFocus"
    )

    val apertureRadius by animateFloatAsState(
        targetValue = if (isTouching) 210f else 155f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "ApertureRadius"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isTouching = true
                    targetFocus = down.position
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed) {
                            targetFocus = change.position
                        }
                    } while (event.changes.any { it.pressed })
                    isTouching = false
                }
            }
    ) {
        // Lapisan konten detail yang dikenai shader Progressive Spotlight Blur
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && containerSize != IntSize.Zero) {
                        Modifier.graphicsLayer {
                            val shader = RuntimeShader(PROGRESSIVE_SPOTLIGHT_AGSL).apply {
                                setFloatUniform("focusPoint", smoothFocus.x, smoothFocus.y)
                                setFloatUniform("clearRadius", apertureRadius)
                                setFloatUniform("maxBlur", 34f)
                            }
                            renderEffect = RenderEffect
                                .createRuntimeShaderEffect(shader, "composable")
                                .asComposeRenderEffect()
                        }
                    } else {
                        Modifier
                    }
                )
                .background(Color(0xFF0E1118))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Grid tipografi & kartu telemetri beresolusi tinggi sebagai objek pengujian fokus
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(4) { rowIndex ->
                    Surface(
                        color = Color(0xFF171C28),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF283044)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "OPTICAL NODE // 0${rowIndex + 1}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0051FF)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Aperture Depth Telemetry",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Focal Plane: f/1.4 • Bokeh Radius 34px",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF8B95AD)
                                )
                            }
                            Surface(
                                color = Color(0xFF0051FF).copy(alpha = 0.16f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "SHARP",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5C95FF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lapisan indikator cincin lensa optik tajam (tidak ikut ter-blur)
        if (containerSize != IntSize.Zero) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = if (isTouching) 0.45f else 0.2f),
                    radius = apertureRadius,
                    center = smoothFocus,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }

        Text(
            text = "DRAG FINGER TO SHIFT FOCUS LENS",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 460.dp)
        )
    }
}