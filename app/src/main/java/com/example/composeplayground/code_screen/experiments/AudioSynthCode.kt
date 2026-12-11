package com.example.composeplayground.code_screen.experiments

val AudioSynthCodeSnippet = """
    @Composable
    fun AudioSynthPreview() {
        var frequency by remember { mutableFloatStateOf(440f) }
        var amplitude by remember { mutableFloatStateOf(0f) }

        // Sintesis gelombang sinus PCM 16-bit secara real-time di thread IO
        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) {
                val sampleRate = 44100
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .build()

                val buffer = ShortArray(bufferSize / 2)
                var phase = 0.0
                track.play()

                while (isActive) {
                    val step = (2.0 * PI * frequency) / sampleRate
                    for (i in buffer.indices) {
                        buffer[i] = (sin(phase) * amplitude * Short.MAX_VALUE).toInt().toShort()
                        phase = (phase + step) % (2.0 * PI)
                    }
                    track.write(buffer, 0, buffer.size)
                }
                track.stop()
                track.release()
            }
        }
    }
""".trimIndent()