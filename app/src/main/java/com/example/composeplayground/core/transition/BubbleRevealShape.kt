package com.example.composeplayground.core.transition

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.hypot
import kotlin.math.max

fun originBubbleShape(progress: Float, origin: Offset): GenericShape = GenericShape { size, _ ->
    val center = if (origin == Offset.Unspecified) {
        Offset(size.width / 2f, size.height / 2f)
    } else {
        origin
    }

    val distTopLeft = hypot(center.x, center.y)
    val distTopRight = hypot(size.width - center.x, center.y)
    val distBottomLeft = hypot(center.x, size.height - center.y)
    val distBottomRight = hypot(size.width - center.x, size.height - center.y)
    val maxRadius = max(max(distTopLeft, distTopRight), max(distBottomLeft, distBottomRight))

    val currentRadius = maxRadius * progress.coerceIn(0f, 1f)
    addOval(
        Rect(
            left = center.x - currentRadius,
            top = center.y - currentRadius,
            right = center.x + currentRadius,
            bottom = center.y + currentRadius
        )
    )
}