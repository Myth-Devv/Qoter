package com.androidharness.app.ui.chat.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androidharness.app.R
import com.androidharness.app.agent.PermissionMode
import com.androidharness.app.agent.ThinkingLevel

/** The access sheet that replaces the six loose composer/header controls. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AccessMenu(
    permissionMode: PermissionMode,
    onSetPermission: (PermissionMode) -> Unit,
    thinkingLevel: ThinkingLevel,
    thinkingLevels: List<ThinkingLevel>,
    onSetThinking: (ThinkingLevel) -> Unit,
    onCustomizeThinking: (() -> Unit)? = null,
    modelLabel: String,
    onPickModel: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenDirectory: () -> Unit,
    onLiveMode: () -> Unit,
    onPickImage: () -> Unit,
    onPickFile: () -> Unit,
    onSchedule: (() -> Unit)? = null,
    scheduleUnavailableReason: String? = null,
    onToggleAutoSend: (() -> Unit)? = null,
    autoSendEnabled: Boolean = false,
    autoSendShowInPlus: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    var submenu by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.98f))
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
    ) {
        when (submenu) {
            "permission" -> PermissionPage(
                selected = permissionMode,
                onSelect = {
                    submenu = null
                    onSetPermission(it)
                },
                onBack = { submenu = null },
            )

            "thinking" -> ThinkingPage(
                selected = thinkingLevel,
                levels = thinkingLevels,
                onSelect = {
                    submenu = null
                    onSetThinking(it)
                },
                onCustomize = {
                    submenu = null
                    onCustomizeThinking?.invoke()
                },
                onBack = { submenu = null },
            )

            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                        .horizontalScroll(scrollState),
                ) {
                    Column(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconAccessItem(
                        icon = Icons.Filled.SmartToy,
                        label = stringResource(R.string.ui_model),
                        onClick = onPickModel,
                    )
                    IconAccessItem(
                        icon = Icons.Outlined.Shield,
                        label = stringResource(R.string.access_permission),
                        onClick = { submenu = "permission" },
                    )
                    IconAccessItem(
                        icon = Icons.Outlined.Psychology,
                        label = stringResource(R.string.access_thinking),
                        onClick = { submenu = "thinking" },
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconAccessItem(
                        painter = R.drawable.ic_github,
                        label = stringResource(R.string.ui_open_github),
                        onClick = onOpenGitHub,
                    )
                    IconAccessItem(
                        icon = Icons.Outlined.Folder,
                        label = stringResource(R.string.ui_workspace_files),
                        onClick = onOpenDirectory,
                    )
                    IconAccessItem(
                        icon = Icons.Filled.Bolt,
                        label = stringResource(R.string.live_title),
                        onClick = onLiveMode,
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun PermissionPage(
    selected: PermissionMode,
    onSelect: (PermissionMode) -> Unit,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
        AccessSubtitle(title = stringResource(R.string.access_permission), onBack = onBack)
        PermissionMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(mode) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (mode == PermissionMode.FULL_ACCESS) {
                                com.androidharness.app.ui.chat.components.FullAccessOrange.copy(alpha = 0.16f)
                            } else scheme.primary.copy(alpha = 0.14f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = mode.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (mode == PermissionMode.FULL_ACCESS) com.androidharness.app.ui.chat.components.FullAccessOrange else scheme.primary,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(mode.label, style = MaterialTheme.typography.labelLarge)
                    Text(mode.description(), style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
                if (mode == selected) {
                    Icon(Icons.Filled.Check, null, tint = scheme.primary)
                }
            }
        }
    }
}

@Composable
private fun ThinkingPage(
    selected: ThinkingLevel,
    levels: List<ThinkingLevel>,
    onSelect: (ThinkingLevel) -> Unit,
    onCustomize: () -> Unit,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
        AccessSubtitle(title = stringResource(R.string.access_thinking), onBack = onBack)
        levels.forEach { level ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(level) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(level.label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                if (level == selected) {
                    Icon(Icons.Filled.Check, null, tint = scheme.primary)
                }
            }
        }
        HorizontalDivider()
        TextButton(onClick = onCustomize) {
                Text(stringResource(R.string.ui_reasoning_levels))
            }
    }
}

@Composable
private fun AccessSubtitle(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

@Composable
private fun IconAccessItem(
    painter: Int? = null,
    icon: ImageVector? = null,
    label: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .background(scheme.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Image(
                painter = painterResource(painter),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
            )
        } else {
            icon?.let {
                Icon(it, null, modifier = Modifier.size(26.dp), tint = scheme.primary)
            }
        }
    }
}

@Composable
private fun AccessItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primary.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, modifier = Modifier.size(20.dp), tint = scheme.primary)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
    }
}

@Composable
private fun AccessFooter(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !disabled, onClick = onClick)
            .background(if (disabled) scheme.surfaceVariant else scheme.primary.copy(alpha = 0.08f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, modifier = Modifier.size(18.dp), tint = if (disabled) scheme.onSurfaceVariant else scheme.primary)
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = if (disabled) scheme.onSurfaceVariant else scheme.onSurface,
            maxLines = 2,
        )
    }
}
