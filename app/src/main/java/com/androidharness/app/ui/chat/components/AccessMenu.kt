package com.androidharness.app.ui.chat.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.res.stringResource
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
    val pagerState = rememberPagerState(pageCount = { 2 })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.98f))
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
    ) {
        Text(
            text = stringResource(R.string.ui_message_actions),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp),
        )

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
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp),
                ) { page ->
                    if (page == 0) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            AccessItem(
                                icon = Icons.Filled.SmartToy,
                                title = stringResource(R.string.ui_model),
                                subtitle = modelLabel,
                                onClick = onPickModel,
                            )
                            AccessItem(
                                icon = Icons.Outlined.Shield,
                                title = stringResource(R.string.access_permission),
                                subtitle = permissionMode.label,
                                trailing = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                                onClick = { submenu = "permission" },
                            )
                            AccessItem(
                                icon = Icons.Outlined.Psychology,
                                title = stringResource(R.string.access_thinking),
                                subtitle = thinkingLevel.label,
                                trailing = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                                onClick = { submenu = "thinking" },
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            AccessItem(
                                icon = Icons.Filled.Code,
                                title = stringResource(R.string.ui_open_github),
                                subtitle = stringResource(R.string.ui_workspace_files),
                                onClick = onOpenGitHub,
                            )
                            AccessItem(
                                icon = Icons.Outlined.Folder,
                                title = stringResource(R.string.ui_workspace_files),
                                subtitle = stringResource(R.string.ui_workspace_files),
                                onClick = onOpenDirectory,
                            )
                            AccessItem(
                                icon = Icons.Filled.Bolt,
                                title = stringResource(R.string.live_title),
                                subtitle = stringResource(R.string.live_experimental),
                                onClick = onLiveMode,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    repeat(2) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (active) 18.dp else 6.dp, 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) scheme.primary
                                    else scheme.outlineVariant.copy(alpha = 0.75f),
                                ),
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AccessFooter(
                        icon = Icons.Filled.Image,
                        title = stringResource(R.string.ui_photo_or_image),
                        onClick = onPickImage,
                        modifier = Modifier.weight(1f),
                    )
                    AccessFooter(
                        icon = Icons.Outlined.Description,
                        title = stringResource(R.string.ui_files),
                        onClick = onPickFile,
                        modifier = Modifier.weight(1f),
                    )
                    if (onSchedule != null) {
                        AccessFooter(
                            icon = Icons.Outlined.AccessTime,
                            title = stringResource(R.string.ui_schedule_message),
                            onClick = onSchedule,
                            modifier = Modifier.weight(1f),
                            disabled = scheduleUnavailableReason != null,
                        )
                    }
                }

                if (onToggleAutoSend != null && autoSendShowInPlus) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onToggleAutoSend()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (autoSendEnabled) scheme.primary else scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.settings_voice_auto_send),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (autoSendEnabled) scheme.primary else scheme.onSurface,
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
