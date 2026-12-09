package com.example.composeplayground.preview_screen.experiments

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun GyroHoloCardPreview() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var rawTilt by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    // Kalibrasi sudut awal saat layar pertama kali dibuka agar posisi pegang terasa natural
    var baselinePitch by remember { mutableFloatStateOf(Float.NaN) }
    var baselineRoll by remember { mutableFloatStateOf(Float.NaN) }

    val smoothTilt by animateOffsetAsState(
        targetValue = rawTilt,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 200f),
        label = "CardTilt"
    )

    DisposableEffect(context, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null || isDragging) return

                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)

                val pitch = orientationAngles[1]
                val roll = orientationAngles[2]

                if (baselinePitch.isNaN()) {
                    baselinePitch = pitch
                    baselineRoll = roll
                }

                val deltaRoll = (roll - baselineRoll) * 32f
                val deltaPitch = -(pitch - baselinePitch) * 32f

                rawTilt = Offset(
                    x = deltaRoll.coerceIn(-22f, 22f),
                    y = deltaPitch.coerceIn(-22f, 22f)
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> rotationSensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
                }
                Lifecycle.Event.ON_PAUSE -> sensorManager.unregisterListener(listener)
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C12))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        rawTilt = Offset.Zero
                    },
                    onDragCancel = {
                        isDragging = false
                        rawTilt = Offset.Zero
                    }
                ) { change, dragAmount ->
                    change.consume()
                    rawTilt = Offset(
                        x = (rawTilt.x + dragAmount.x * 0.12f).coerceIn(-24f, 24f),
                        y = (rawTilt.y - dragAmount.y * 0.12f).coerceIn(-24f, 24f)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Kartu Holografik 3D
        Surface(
            modifier = Modifier
                .width(265.dp)
                .height(380.dp)
                .graphicsLayer {
                    rotationY = smoothTilt.x
                    rotationX = smoothTilt.y
                    cameraDistance = 14f * density
                    shadowElevation = 24.dp.toPx()
                    shape = RoundedCornerShape(22.dp)
                    clip = true
                }
                .drawWithContent {
                    drawContent()

                    // 1. Lapisan kilau spektrum holografik yang bergerak berlawanan dengan kemiringan
                    val sheenCenter = Offset(
                        x = size.width * (0.5f + smoothTilt.x / 30f),
                        y = size.height * (0.5f - smoothTilt.y / 30f)
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x8800F5D4),
                                Color(0x660051FF),
                                Color(0x55FF007F),
                                Color.Transparent
                            ),
                            center = sheenCenter,
                            radius = size.maxDimension * 0.85f
                        ),
                        blendMode = BlendMode.Screen
                    )

                    // 2. Garis refleksi specular tajam melintang
                    val stripeOffset = (smoothTilt.x - smoothTilt.y) * 14f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(stripeOffset, 0f),
                            end = Offset(size.width + stripeOffset, size.height)
                        ),
                        blendMode = BlendMode.Overlay
                    )
                },
            color = Color(0xFF141824),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF00F5D4).copy(alpha = 0.7f),
                        Color(0xFF0051FF).copy(alpha = 0.5f),
                        Color(0xFFFF007F).copy(alpha = 0.7f)
                    )
                )
            )
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(22.dp)) {
                // Tekstur pola titik mikro di dalam kartu
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gap = 16.dp.toPx()
                    for (x in 0..(size.width / gap).toInt()) {
                        for (y in 0..(size.height / gap).toInt()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.06f),
                                radius = 1.dp.toPx(),
                                center = Offset(x * gap, y * gap)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "KISILABS // HOLO-04",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F5D4)
                        )
                        Text(
                            text = "2026",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Column {
                        Text(
                            text = "GYRO FOIL",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "TILT X: ${"%.1f".format(smoothTilt.x)}°  |  Y: ${"%.1f".format(smoothTilt.y)}°",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }

        Text(
            text = "TILT PHONE OR DRAG CARD",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 450.dp)
        )
    }
}