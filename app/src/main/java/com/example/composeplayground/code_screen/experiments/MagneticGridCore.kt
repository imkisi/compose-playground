package com.example.composeplayground.code_screen.experiments

val MagneticGridCodeSnippet = """
    @Composable
    fun MagneticGridPreview() {
        var touchPos by remember { mutableStateOf(Offset.Unspecified) }
        val smoothTouch by animateOffsetAsState(
            targetValue = if (touchPos == Offset.Unspecified) Offset.Zero else touchPos,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f)
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        touchPos = down.position
                        do {
                            val event = awaitPointerEvent()
                            touchPos = event.changes.first().position
                        } while (event.changes.any { it.pressed })
                        touchPos = Offset.Unspecified
                    }
                }
        ) {
            val spacing = 28.dp.toPx()
            val maxRadius = 150.dp.toPx()

            for (x in 0..(size.width / spacing).toInt()) {
                for (y in 0..(size.height / spacing).toInt()) {
                    val base = Offset(x * spacing, y * spacing)
                    val delta = smoothTouch - base
                    val dist = delta.getDistance()

                    val pull = if (touchPos != Offset.Unspecified && dist < maxRadius) {
                        val factor = (1f - dist / maxRadius)
                        delta * (factor * factor * 0.45f)
                    } else Offset.Zero

                    drawCircle(
                        color = Color(0xFF0051FF),
                        radius = 3.dp.toPx(),
                        center = base + pull
                    )
                }
            }
        }
    }
""".trimIndent()