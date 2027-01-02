package com.androidharness.app.ui.chat.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Nine dots fading from solid top-left to light bottom-right. */
@Composable
fun NineDotsIcon(
    color: Color,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    size: Dp = 18.dp,
) {
    val scale by animateFloatAsState(
        targetValue = if (expanded) 1.12f else 1f,
        label = "nineDotsScale",
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        val side = this.size.minDimension
        val gap = side * 0.30f
        val radius = side * 0.055f
        for (row in 0..2) {
            for (column in 0..2) {
                val fade = (row + column) / 4f
                val alpha = 1f - 0.72f * fade
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(
                        x = gap / 2f + column * gap,
                        y = gap / 2f + row * gap,
                    ),
                )
            }
        }
    }
}
