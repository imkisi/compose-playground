package com.example.composeplayground.preview_screen.experiments

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AudioSynthPreview() {
    var targetFreq by remember { mutableFloatStateOf(440f) }
    var isTouching by remember { mutableStateOf(false) }
    var touchYRatio by remember { mutableFloatStateOf(0.5f) }
    var visualPhase by remember { mutableFloatStateOf(0f) }

    val smoothFreq by animateFloatAsState(
        targetValue = targetFreq,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 320f),
        label = "SynthFrequency"
    )
    val smoothAmp by animateFloatAsState(
        targetValue = if (isTouching) (1f - touchYRatio).coerceIn(0.15f, 0.85f) else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 250f),
        label = "SynthAmplitude"
    )

    // Loop animasi fase visual osiloskop
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                visualPhase += (smoothFreq / 440f) * 0.14f
            }
        }
    }

    // Generator Audio PCM Real-Time (otomatis stop & release saat keluar dari Preview)
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val sampleRate = 44100
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val buffer = ShortArray(minBuffer / 2)
            var phase = 0.0
            audioTrack.play()

            try {
                while (isActive) {
                    val currentFreq = smoothFreq.toDouble()
                    val currentAmp = smoothAmp.toDouble()
                    val phaseIncrement = (2.0 * PI * currentFreq) / sampleRate

                    for (i in buffer.indices) {
                        val sample = sin(phase) * currentAmp * 0.65
                        buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                        phase += phaseIncrement
                        if (phase >= 2.0 * PI) phase -= 2.0 * PI
                    }
                    audioTrack.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching {
                    audioTrack.stop()
                    audioTrack.release()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D14))
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isTouching = true
                    targetFreq = 110f + (down.position.x / size.width).coerceIn(0f, 1f) * 770f
                    touchYRatio = (down.position.y / size.height).coerceIn(0f, 1f)

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed) {
                            targetFreq = 110f + (change.position.x / size.width).coerceIn(0f, 1f) * 770f
                            touchYRatio = (change.position.y / size.height).coerceIn(0f, 1f)
                        }
                    } while (event.changes.any { it.pressed })
                    isTouching = false
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = size.height / 2f
            val width = size.width
            val waveCycles = 2f + (smoothFreq / 880f) * 8f
            val maxWaveHeight = 140.dp.toPx() * smoothAmp

            // Garis sumbu tengah (0 dB baseline)
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(0f, midY),
                end = Offset(width, midY),
                strokeWidth = 1.dp.toPx()
            )

            // 3 lapisan gelombang harmonik (utama + gema fase)
            val layers = listOf(
                Triple(1.0f, 1.0f, Color(0xFF00F5D4)),
                Triple(0.65f, 1.4f, Color(0xFF0051FF).copy(alpha = 0.7f)),
                Triple(0.35f, 2.0f, Color(0xFFFF007F).copy(alpha = 0.45f))
            )

            layers.forEach { (ampScale, freqScale, waveColor) ->
                val path = Path()
                val stepPx = 4f
                var x = 0f
                while (x <= width) {
                    val normX = x / width
                    // Envelope jendela sinus agar kedua ujung gelombang meruncing halus ke 0
                    val envelope = sin(normX * PI).toFloat()
                    val angle = (normX * waveCycles * freqScale * 2f * PI.toFloat()) - visualPhase
                    val y = midY + sin(angle) * maxWaveHeight * ampScale * envelope

                    if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                    x += stepPx
                }

                drawPath(
                    path = path,
                    color = waveColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Telemetri Frekuensi & Amplitudo
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${smoothFreq.toInt()} Hz",
                fontFamily = FontFamily.Monospace,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isTouching) Color(0xFF00F5D4) else Color.White.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "GAIN: ${(smoothAmp * 100).toInt()}%  •  SINE OSCILLATOR",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }

        Text(
            text = "TOUCH & SLIDE X (PITCH) / Y (VOLUME)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 340.dp)
        )
    }
}