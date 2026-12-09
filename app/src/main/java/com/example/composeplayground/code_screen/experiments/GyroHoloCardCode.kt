package com.example.composeplayground.code_screen.experiments

val GyroHoloCardCodeSnippet = """
    @Composable
    fun GyroHoloCardPreview() {
        var tilt by remember { mutableStateOf(Offset.Zero) }
        val smoothTilt by animateOffsetAsState(
            targetValue = tilt,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 180f)
        )

        // Baca sensor rotasi perangkat (Pitch & Roll)
        DisposableEffect(Unit) {
            val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    tilt = Offset(
                        x = (orientation[2] * 28f).coerceIn(-22f, 22f),
                        y = (-orientation[1] * 28f).coerceIn(-22f, 22f)
                    )
                }
                override fun onAccuracyChanged(s: Sensor?, a: Int) = Unit
            }
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            onDispose { sensorManager.unregisterListener(listener) }
        }

        // Terapkan rotasi 3D & kilau spektrum holografik pada graphicsLayer
        Box(
            modifier = Modifier
                .size(260.dp, 370.dp)
                .graphicsLayer {
                    rotationY = smoothTilt.x
                    rotationX = smoothTilt.y
                    cameraDistance = 14f * density
                }
                .drawWithContent {
                    drawContent()
                    val sheenCenter = Offset(
                        x = size.width * (0.5f + smoothTilt.x / 35f),
                        y = size.height * (0.5f - smoothTilt.y / 35f)
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x6600F5D4), Color(0x557B2CBF), Color.Transparent),
                            center = sheenCenter,
                            radius = size.maxDimension * 0.75f
                        ),
                        blendMode = BlendMode.Screen
                    )
                }
        )
    }
""".trimIndent()