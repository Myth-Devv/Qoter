package com.androidharness.app.ui.theme

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawCircle
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toPx
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop


/**
 * Minimal connectors glass surface.
 * Uses the app's existing backdrop when available, otherwise a normal Surface.
 * No custom drawing — keeps this file simple and compilable.
 */

@Composable
fun ConnectorsGlassSurface(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: androidx.compose.foundation.BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val backdrop: Backdrop? = LocalHarnessGlassBackdrop.current
    val harnessGlass = LocalHarnessGlass.current
    val active = harnessGlass.mode != HarnessGlassMode.OFF && backdrop != null

    if (active) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .layerBackdrop(backdrop!!),
                contentAlignment = androidx.compose.ui.Alignment.Center,
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            content = content
        )
    }
}

@Composable
fun ConnectorsGlassCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    content: @Composable () -> Unit,
) {
    ConnectorsGlassSurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        content = content
    )
}

/** Live status dot. */
@Composable
fun LiveIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.tertiary
) {
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "")
    val alpha = infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animationSpec = androidx.compose.animation.core.tween(1200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.REVERSE
        ),
        label = "pulse"
    )
    androidx.compose.foundation.layout.Box(
        modifier = modifier.size(8.dp).graphicsLayer { this.alpha = alpha.value },
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(8.dp)) {
            drawCircle(color, size = 4.dp.toPx())
        }
    }
}
