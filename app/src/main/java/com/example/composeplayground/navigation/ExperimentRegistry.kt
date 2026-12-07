package com.example.composeplayground.navigation

import com.example.composeplayground.code_screen.experiments.MagneticGridCodeSnippet
import com.example.composeplayground.code_screen.experiments.OrbitalNodesCodeSnippet
import com.example.composeplayground.core.model.PlaygroundExperiment
import com.example.composeplayground.preview_screen.experiments.MagneticGridPreview
import com.example.composeplayground.preview_screen.experiments.OrbitalNodesPreview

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
        )
    )
}