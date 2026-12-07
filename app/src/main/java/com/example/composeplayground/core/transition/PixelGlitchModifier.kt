package com.example.composeplayground.core.transition

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import org.intellij.lang.annotations.Language

@Language("AGSL")
private val PIXEL_GLITCH_SHADER = """
    uniform shader composable;
    uniform float pixelSize;
    uniform float progress;

    half4 main(float2 fragCoord) {
        if (pixelSize <= 1.0) {
            return composable.eval(fragCoord);
        }
        float2 quantized = floor(fragCoord / pixelSize) * pixelSize + (pixelSize * 0.5);
        
        float shift = progress * 24.0;
        half r = composable.eval(quantized + float2(shift, 0.0)).r;
        half g = composable.eval(quantized).g;
        half b = composable.eval(quantized - float2(shift, 0.0)).b;
        half a = composable.eval(quantized).a;

        return half4(r, g, b, a);
    }
""".trimIndent()

fun Modifier.pixelGlitchTransition(progress: Float): Modifier {
    val pixelSize = 1f + (progress * 64f)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && progress > 0.01f) {
        this.graphicsLayer {
            val shader = RuntimeShader(PIXEL_GLITCH_SHADER).apply {
                setFloatUniform("pixelSize", pixelSize)
                setFloatUniform("progress", progress)
            }
            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "composable")
                .asComposeRenderEffect()
            alpha = 1f - (progress * 0.85f)
        }
    } else {
        this.graphicsLayer {
            alpha = 1f - progress
        }
    }
}