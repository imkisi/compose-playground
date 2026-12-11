package com.example.composeplayground.navigation

import com.example.composeplayground.code_screen.experiments.AudioSynthCodeSnippet
import com.example.composeplayground.code_screen.experiments.GyroHoloCardCodeSnippet
import com.example.composeplayground.code_screen.experiments.MagneticGridCodeSnippet
import com.example.composeplayground.code_screen.experiments.OrbitalNodesCodeSnippet
import com.example.composeplayground.code_screen.experiments.SpotlightBlurCodeSnippet
import com.example.composeplayground.code_screen.experiments.WaterRippleCodeSnippet
import com.example.composeplayground.core.model.PlaygroundExperiment
import com.example.composeplayground.preview_screen.experiments.AudioSynthPreview
import com.example.composeplayground.preview_screen.experiments.GyroHoloCardPreview
import com.example.composeplayground.preview_screen.experiments.MagneticGridPreview
import com.example.composeplayground.preview_screen.experiments.OrbitalNodesPreview
import com.example.composeplayground.preview_screen.experiments.SpotlightBlurPreview
import com.example.composeplayground.preview_screen.experiments.WaterRipplePreview

object ExperimentRegistry {
    val allExperiments = listOf(
        PlaygroundExperiment(
            id = "orbital_nodes",
            indexLabel = "EXP // 01",
            title = "Harmonic Orbital Nodes",
            tag = "CANVAS + MATH",
            description = "Simulasi partikel orbit harmonik dengan interpolasi fase waktu nyata.",
            sourceCode = OrbitalNodesCodeSnippet,
            previewContent = { OrbitalNodesPreview() }
        ),
        PlaygroundExperiment(
            id = "magnetic_grid",
            indexLabel = "EXP // 02",
            title = "Magnetic Dot Matrix",
            tag = "GESTURE + SPRING",
            description = "Kisi-kisi titik interaktif yang tertarik medan magnet sentuhan dengan fisika pegas.",
            sourceCode = MagneticGridCodeSnippet,
            previewContent = { MagneticGridPreview() }
        ),
        PlaygroundExperiment(
            id = "water_ripple",
            indexLabel = "EXP // 03",
            title = "Touch Ripple Distortion",
            tag = "AGSL + PHYSICS",
            description = "Gelombang refraksi air real-time berbasis shader GPU saat layar disentuh.",
            sourceCode = WaterRippleCodeSnippet,
            previewContent = { WaterRipplePreview() }
        ),
        PlaygroundExperiment(
            id = "gyro_holo_card",
            indexLabel = "EXP // 04",
            title = "Gyroscope Holographic Card",
            tag = "SENSOR + 3D LAYER",
            description = "Kartu 3D interaktif dengan refleksi foil holografik yang bereaksi terhadap kemiringan perangkat.",
            sourceCode = GyroHoloCardCodeSnippet,
            previewContent = { GyroHoloCardPreview() }
        ),
        PlaygroundExperiment(
            id = "spotlight_blur",
            indexLabel = "EXP // 05",
            title = "Progressive Spotlight Blur",
            tag = "AGSL + DEPTH OF FIELD",
            description = "Lensa bokeh progresif berbasis shader GPU yang memfokuskan area di bawah jari pengguna.",
            sourceCode = SpotlightBlurCodeSnippet,
            previewContent = { SpotlightBlurPreview() }
        ),
        PlaygroundExperiment(
            id = "audio_synth",
            indexLabel = "EXP // 06",
            title = "Audio Waveform Synthesizer",
            tag = "AUDIO TRACK + CANVAS",
            description = "Osilator gelombang sinus PCM real-time dengan visualisasi osiloskop harmonik interaktif.",
            sourceCode = AudioSynthCodeSnippet,
            previewContent = { AudioSynthPreview() }
        )
    )
}