package com.example.composeplayground.core.model

import androidx.compose.runtime.Composable

data class PlaygroundExperiment(
    val id: String,
    val indexLabel: String,
    val title: String,
    val tag: String,
    val description: String,
    val sourceCode: String,
    val previewContent: @Composable () -> Unit
)