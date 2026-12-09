package com.example.composeplayground.code_screen.experiments

val SpotlightBlurCodeSnippet = """
    @Language("AGSL")
    private val PROGRESSIVE_BLUR_SHADER = ""${'"'}
        uniform shader composable;
        uniform float2 focusPoint;
        uniform float clearRadius;
        uniform float maxBlur;

        half4 main(float2 fragCoord) {
            float dist = distance(fragCoord, focusPoint);
            // Hitung intensitas blur progresif di luar lingkaran fokus
            float factor = smoothstep(clearRadius, clearRadius + 380.0, dist);
            float blurAmount = factor * maxBlur;

            if (blurAmount <= 0.5) {
                return composable.eval(fragCoord);
            }

            // 12-tap Golden Angle Bokeh sampling untuk blur halus & organik
            half4 acc = half4(0.0);
            float angle = 0.0;
            for (int i = 0; i < 12; i++) {
                float r = sqrt(float(i + 1) / 12.0) * blurAmount;
                float2 offset = float2(cos(angle), sin(angle)) * r;
                acc += composable.eval(fragCoord + offset);
                angle += 2.3999632; // Golden angle (radian)
            }
            return acc / 12.0;
        }
    ""${'"'}

    @Composable
    fun SpotlightBlurPreview() {
        var fingerPos by remember { mutableStateOf(Offset(540f, 960f)) }
        val smoothFocus by animateOffsetAsState(
            targetValue = fingerPos,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f)
        )
        // Terapkan RuntimeShader pada graphicsLayer konten latar
    }
""".trimIndent()