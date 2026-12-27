package com.androidharness.app.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidharness.app.AppContainer
import com.androidharness.app.R
import com.androidharness.app.data.AppSettings
import com.androidharness.app.data.FeatureAvailability
import com.androidharness.app.tools.mcp.McpManager
import com.androidharness.app.tools.mcp.McpServerConfig
import com.androidharness.app.tools.mcp.McpServerStatus
import com.androidharness.app.ui.theme.ConnectorsGlassCard
import com.androidharness.app.ui.theme.LiveIndicator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rememberCoroutineScope

/**
 * Connectors hub: popular apps + MCP servers. Read-only first; writes ask.
 * Uses plain Material3 + the app's small glass surface helper.
 */
@Composable
internal fun ConnectorsSection(container: AppContainer) {
    if (!FeatureAvailability.CONNECTORS_HUB) return
    val uiContext = LocalContext.current
    val mcpManager = container.mcp
    val scope = rememberCoroutineScope()
    val settings by container.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val servers by mcpManager.servers.collectAsStateWithLifecycle(initialValue = emptyList())
    var filter by remember { mutableStateOf(ConnectorsFilter.ALL) }
    var query by remember { mutableStateOf("") }
    val expandedMap = remember { mutableMapOf<String, Boolean>() }

    val popularConnectors = remember {
        listOf(
            ConnectorDef("discord", "Discord", "Read and reply in your servers", ConnectorIcons.DISCORD, ConnectorKind.REMOTE, "Discord Developer Portal → Bot → Token", 0xFF5865F2.toInt(), readOnly = true),
            ConnectorDef("telegram", "Telegram", "Chat with your AI from anywhere", ConnectorIcons.TELEGRAM, ConnectorKind.REMOTE, "BotFather → /newbot → Token", 0xFF229ED9.toInt(), readOnly = true),
            ConnectorDef("github", "GitHub", "Issues, PRs and code — already linked", ConnectorIcons.GITHUB, ConnectorKind.NATIVE, null, 0xFF2B2F36.toInt(), autoConnect = true),
            ConnectorDef("whatsapp", "WhatsApp", "Business API — needs Meta app review", ConnectorIcons.WHATSAPP, ConnectorKind.REMOTE, "Meta Developer → WhatsApp Business → Token", 0xFF25D366.toInt(), readOnly = true),
            ConnectorDef("youtube", "YouTube", "Uploads, comments, analytics", ConnectorIcons.YOUTUBE, ConnectorKind.REMOTE, "Google Cloud → YouTube Data API v3 + OAuth", 0xFFFF0033.toInt(), readOnly = true),
            ConnectorDef("instagram", "Instagram", "Creator account · posts and DMs", ConnectorIcons.INSTAGRAM, ConnectorKind.REMOTE, "Meta Developer → Instagram Graph API → Token", 0xFFE1306C.toInt(), readOnly = true),
            ConnectorDef("facebook", "Facebook", "Page posts, comments, Messenger", ConnectorIcons.FACEBOOK, ConnectorKind.REMOTE, "Meta Developer → Facebook Graph API → Token", 0xFF1877F2.toInt(), readOnly = true),
            ConnectorDef("x", "X (Twitter)", "Posts, DMs, spaces", ConnectorIcons.X, ConnectorKind.REMOTE, "X Developer → OAuth 2.0 → Token", 0xFF000000.toInt(), readOnly = true),
            ConnectorDef("spotify", "Spotify", "Playlists, playback, library", ConnectorIcons.SPOTIFY, ConnectorKind.REMOTE, "Spotify Developer → OAuth → Token", 0xFF1DB954.toInt(), readOnly = true),
        )
    }

    val mcpConnectors = servers.map { s ->
        ConnectorDef(
            id = "mcp:${s.name}",
            name = s.name,
            detail = if (s.isRemote) "Remote MCP server (${s.type})" else "Local MCP: ${s.command}",
            glyph = ConnectorIcons.MCP_SERVER,
            kind = if (s.isRemote) ConnectorKind.REMOTE else ConnectorKind.LOCAL,
            mcpConfig = s,
            color = MaterialTheme.colorScheme.primary.value.toInt()
        )
    }

    val allConnectors = (popularConnectors + mcpConnectors)
        .filter { connector ->
            if (query.isNotBlank()) {
                val q = query.lowercase()
                !connector.name.lowercase().contains(q) && !connector.detail.lowercase().contains(q)
            } else true
        }
        .filter { connector ->
            when (filter) {
                ConnectorsFilter.ALL -> true
                ConnectorsFilter.CONNECTED -> connector.isConnected(settings, mcpManager)
                ConnectorsFilter.AVAILABLE -> !connector.isConnected(settings, mcpManager)
            }
        }
        .sortedBy { it.name.lowercase() }

    ConnectorsGlassCard(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp, 16.dp, 16.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.connectors_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.connectors_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.connectors_search_placeholder)) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            androidx.compose.material3.IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.Close,
                                    contentDescription = "Clear"
                                )
                            }
                        }
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConnectorsFilter.entries.forEach { f ->
                        Button(
                            onClick = { filter = f },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(f.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }

            if (allConnectors.isEmpty()) {
                ConnectorsGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = stringResource(R.string.connectors_empty),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    allConnectors.forEach { connector ->
                        ConnectorRow(
                            connector = connector,
                            isConnected = connector.isConnected(settings, mcpManager),
                            isReadOnly = connector.kind != ConnectorKind.NATIVE || connector.readOnly,
                            onToggle = { connect ->
                                if (connect) connector.connect(scope, uiContext, mcpManager, settings, container)
                                else connector.disconnect(scope, mcpManager, settings)
                            },
                            onDetail = { expandedMap[connector.id] = !(expandedMap[connector.id] ?: false) },
                            expandedValue = expandedMap[connector.id] ?: false
                        )
                    }
                }
            }

            ConnectorsGlassCard(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.connectors_add_mcp_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.connectors_add_mcp_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

/** Inline row for a single connector. */
@Composable
private fun ConnectorRow(
    connector: ConnectorDef,
    isConnected: Boolean,
    isReadOnly: Boolean,
    onToggle: (Boolean) -> Unit,
    onDetail: () -> Unit,
    expandedValue: Boolean
) {
    val color = Color(connector.color)
    val statusText = when {
        !isConnected -> stringResource(R.string.connectors_status_disconnected)
        isReadOnly -> stringResource(R.string.connectors_status_readonly)
        else -> stringResource(R.string.connectors_status_live)
    }
    val statusColor = when {
        !isConnected -> MaterialTheme.colorScheme.onSurfaceVariant
        isReadOnly -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }

    val isExpanded by remember { mutableStateOf(expandedValue) }
    if (isExpanded != expandedValue) onDetail()

    ConnectorsGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 14.dp, 16.dp, if (isExpanded) 0.dp else 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    connector.glyph.render(modifier = Modifier.size(24.dp), tint = Color.White)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = connector.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isConnected) {
                            Text(
                                text = if (connector.kind == ConnectorKind.NATIVE) "Native"
                                    else if (connector.kind == ConnectorKind.LOCAL) "Local" else "Remote",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = connector.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isConnected) {
                            if (!isReadOnly) LiveIndicator(color = MaterialTheme.colorScheme.tertiary)
                            Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
                        }
                    }
                }
                OutlinedButton(
                    onClick = { onToggle(!isConnected) },
                    modifier = Modifier.height(40.dp).padding(start = 8.dp)
                ) {
                    Text(if (isConnected) stringResource(R.string.connectors_disconnect) else stringResource(R.string.connectors_connect))
                }
            }
            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    connector.oauthHint?.let {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.InfoOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    connector.mcpConfig?.let {
                        val status = connector.status
                        if (status != null && status.toolCount > 0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiContext.getString(R.string.connectors_mcp_tools_count, status.toolCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (status?.error != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(status.error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (isReadOnly) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.LockOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.connectors_readonly_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Connector definition. */
data class ConnectorDef(
    val id: String,
    val name: String,
    val detail: String,
    val glyph: ConnectorGlyph,
    val kind: ConnectorKind,
    val oauthHint: String? = null,
    val color: Int = 0xFF64748B,
    val autoConnect: Boolean = false,
    val readOnly: Boolean = false,
    val mcpConfig: McpServerConfig? = null,
    var status: McpServerStatus? = null,
) {
    enum class ConnectorKind { NATIVE, LOCAL, REMOTE }

    fun isConnected(settings: AppSettings, mcpManager: McpManager): Boolean = when {
        kind == ConnectorKind.NATIVE -> autoConnect || id == "github"
        else -> mcpConfig?.enabled == true && mcpManager.statusFor(mcpConfig!!.name)?.state == "connected"
    }

    fun connect(scope: CoroutineScope, context: Context, mcpManager: McpManager, settings: AppSettings, container: AppContainer) {
        when (kind) {
            ConnectorKind.NATIVE -> {
                if (id == "github") { /* GitHub handled elsewhere */ }
                if (id == "telegram") scope.launch(Dispatchers.IO) { container.telegram.startSetup() }
            }
            else -> mcpConfig?.let {
                scope.launch(Dispatchers.IO) {
                    mcpManager.setServerEnabled(it.name, true)
                    mcpManager.connect(it.name)
                }
            }
        }
    }

    fun disconnect(scope: CoroutineScope, mcpManager: McpManager, settings: AppSettings) {
        when (kind) {
            ConnectorKind.NATIVE -> { /* handled elsewhere */ }
            else -> mcpConfig?.let {
                scope.launch(Dispatchers.IO) { mcpManager.setServerEnabled(it.name, false) }
            }
        }
    }
}

/** Drawable brand icons as composable glyphs. */
sealed interface ConnectorGlyph {
    @Composable
    fun render(modifier: Modifier = Modifier, tint: Color = Color.White)
}

object ConnectorIcons {
    object DISCORD : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_discord), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object TELEGRAM : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_telegram), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object GITHUB : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_github), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object WHATSAPP : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_whatsapp), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object YOUTUBE : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_youtube), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object INSTAGRAM : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_instagram), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object FACEBOOK : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_facebook), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object X : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_x), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object SPOTIFY : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(painterResource(R.drawable.ic_brand_spotify), null, modifier, colorFilter = ColorFilter.tint(tint))
    }
    object MCP_SERVER : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Rounded.DeveloperBoard,
                contentDescription = null,
                modifier = modifier,
                tint = tint
            )
    }
}

enum class ConnectorsFilter(val label: String) {
    ALL("All"),
    CONNECTED("Connected"),
    AVAILABLE("Available")
}
