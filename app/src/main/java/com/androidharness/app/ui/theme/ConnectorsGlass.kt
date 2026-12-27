package com.androidharness.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawCircle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toPx
import com.kyant.backdrop.backdrops.layerBackdrop

/**
 * Minimal liquid-glass primitives for the Connectors hub.
 * Uses the app's existing backdrop pipeline when available, otherwise falls back
 * to a normal Material3 Surface. No custom drawing, no LayerBackdrop casts.
 */

data class ConnectorsGlassStyle(
    val mode: HarnessGlassMode = HarnessGlassMode.OFF,
    val surface: Color = Color.Black,
    val transparency: Float = 0.45f,
    val edgeIntensity: Float = 0.18f,
    val highlightShift: Float = 0.08f
)

/** Composition local for connectors glass style (kept simple). */
internal val LocalConnectorsGlass = androidx.compose.runtime.staticCompositionLocalOf { ConnectorsGlassStyle() }

@Composable
fun ConnectorsGlassSurface(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val harnessGlass = LocalHarnessGlass.current
    val backdrop = LocalHarnessGlassBackdrop.current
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .layerBackdrop(backdrop!!),
                contentAlignment = Alignment.Center,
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

/** Tiny pulsing dot for live status. */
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
            animationSpec = androidx.compose.animation.core.tween(1200, delayMillis = 0, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.REVERSE
        ),
        label = "pulse"
    )
    Box(
        modifier = modifier.size(8.dp).graphicsLayer { alpha = alpha.value },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(8.dp)) {
            drawCircle(color, size = 4.dp.toPx())
        }
    }
}

/** Search bar with glass styling. */
@Composable
fun ConnectorsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search apps",
    clearAction: (() -> Unit)? = null
) {
    val active = LocalHarnessGlass.current.mode != HarnessGlassMode.OFF &&
        LocalHarnessGlassBackdrop.current != null
    val textFieldColors = MaterialTheme.colorScheme.copy(
        surface = Color.Transparent,
        onSurface = MaterialTheme.colorScheme.onSurface,
        primary = MaterialTheme.colorScheme.primary,
        onPrimary = MaterialTheme.colorScheme.onPrimary
    )
    androidx.compose.material3.TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = if (active) {
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .androidx.compose.foundation.background(Color.Transparent)
        } else {
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .androidx.compose.foundation.background(MaterialTheme.colorScheme.surfaceContainerHighest)
        },
        leadingIcon = {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp)
            )
        },
        trailingIcon = {
            if (query.isNotBlank() && clearAction != null) {
                IconButton(onClick = clearAction) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            }
        },
        singleLine = true,
        colors = textFieldColors,
        placeholder = { Text(text = placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
            imeAction = androidx.compose.ui.text.input.ImeAction.Search
        ),
        keyboardActions = androidx.compose.ui.text.input.KeyboardActions(
            onSearch = { onQueryChange(query) }
        )
    )
}

/** Segmented filter tabs (plain Buttons; avoids Material Chip API differences). */
@Composable
fun ConnectorsFilterTabs(
    selected: ConnectorsFilter,
    onSelect: (ConnectorsFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        ConnectorsFilter.entries.forEach { filter ->
            val isSelected = selected == filter
            Button(
                onClick = { onSelect(filter) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

enum class ConnectorsFilter(val label: String) {
    ALL("All"),
    CONNECTED("Connected"),
    AVAILABLE("Available")
}

/** Action button for connect/disconnect. */
@Composable
fun ConnectorsActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: ConnectorsButtonVariant = ConnectorsButtonVariant.PRIMARY
) {
    val colors = when (variant) {
        ConnectorsButtonVariant.PRIMARY -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
        ConnectorsButtonVariant.CONNECTED -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
            contentColor = MaterialTheme.colorScheme.secondary
        )
        ConnectorsButtonVariant.DANGER -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
            contentColor = MaterialTheme.colorScheme.error
        )
    }
    if (variant == ConnectorsButtonVariant.PRIMARY) {
        Button(
            onClick = onClick,
            modifier = modifier
                .height(40.dp)
                .padding(horizontal = 16.dp)
                .graphicsLayer { alpha = if (enabled) 1f else 0.5f },
            enabled = enabled,
            colors = colors
        ) {
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = colors.contentColor.value,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
                .height(40.dp)
                .padding(horizontal = 16.dp)
                .graphicsLayer { alpha = if (enabled) 1f else 0.5f },
            enabled = enabled,
            colors = colors
        ) {
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = colors.contentColor.value,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}

enum class ConnectorsButtonVariant { PRIMARY, CONNECTED, DANGER }
