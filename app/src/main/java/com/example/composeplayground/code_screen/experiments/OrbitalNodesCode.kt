package com.example.composeplayground.code_screen.experiments

val OrbitalNodesCodeSnippet = """
    @Composable
    fun OrbitalNodesPreview() {
        var phase by remember { mutableFloatStateOf(0f) }
        var speedMultiplier by remember { mutableFloatStateOf(1f) }

        LaunchedEffect(Unit) {
            while (true) {
                withFrameNanos { phase += 0.025f * speedMultiplier }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            speedMultiplier = 2.8f
                            tryAwaitRelease()
                            speedMultiplier = 1f
                        }
                    )
                }
        ) {
            val center = size.center
            val nodeCount = 12
            val nodes = List(nodeCount) { i ->
                val angle = phase + (i * (2.0 * PI / nodeCount))
                val wave = sin(angle * 3.0 + phase).toFloat() * 38.dp.toPx()
                val radius = 105.dp.toPx() + wave
                Offset(
                    x = center.x + cos(angle).toFloat() * radius,
                    y = center.y + sin(angle).toFloat() * radius
                )
            }

            // Gambar garis koneksi antar-node
            for (i in nodes.indices) {
                val next = nodes[(i + 1) % nodes.size]
                val opposite = nodes[(i + nodeCount / 2) % nodes.size]
                drawLine(Color.White.copy(alpha = 0.25f), nodes[i], next, strokeWidth = 1.5.dp.toPx())
                drawLine(Color.White.copy(alpha = 0.10f), nodes[i], opposite, strokeWidth = 1.dp.toPx())
            }

            // Gambar titik node
            nodes.forEachIndexed { idx, pos ->
                val nodeRadius = if (idx % 2 == 0) 9.dp.toPx() else 5.dp.toPx()
                drawCircle(Color.White, radius = nodeRadius, center = pos)
            }
        }
    }
""".trimIndent()