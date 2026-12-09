package com.example.composeplayground.code_screen.experiments

val WaterRippleCodeSnippet = """
    @Language("AGSL")
    private val RIPPLE_SHADER = ""${'"'}
        uniform shader composable;
        uniform float2 origin;
        uniform float time;
        uniform float amplitude;

        half4 main(float2 fragCoord) {
            float dist = distance(fragCoord, origin);
            // Gelombang melingkar yang merambat keluar & meluruh seiring jarak
            float wave = sin(dist * 0.045 - time * 10.0) * exp(-dist * 0.004);
            float2 dir = normalize(fragCoord - origin + 0.0001);
            float2 displaced = fragCoord + dir * wave * amplitude;
            return composable.eval(displaced);
        }
    ""${'"'}

    @Composable
    fun WaterRipplePreview() {
        var touchOrigin by remember { mutableStateOf(Offset(500f, 900f)) }
        var rippleTime by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(touchOrigin) {
            rippleTime = 0f
            while (rippleTime < 6f) {
                withFrameNanos { rippleTime += 0.04f }
            }
        }
        // Terapkan RuntimeShader pada graphicsLayer saat layar di-tap
    }
""".trimIndent()