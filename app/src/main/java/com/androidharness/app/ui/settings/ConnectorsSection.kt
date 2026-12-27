package com.androidharness.app.ui.settings

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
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
import com.androidharness.app.ui.theme.HarnessGlassMode
import com.androidharness.app.ui.theme.LocalHarnessGlass
import com.androidharness.app.ui.theme.LiveIndicator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Liquid-glass Connectors hub.
 * Lists popular app connectors and MCP servers. Read-only first; writes ask.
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

    // Static popular connectors (brand icons + meta)
    val popularConnectors = remember {
        listOf(
            ConnectorDef(
                id = "discord",
                name = "Discord",
                detail = "Read and reply in your servers",
                glyph = ConnectorIcons.DISCORD,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Discord Developer Portal → Bot → Token",
                color = 0xFF5865F2.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "telegram",
                name = "Telegram",
                detail = "Chat with your AI from anywhere",
                glyph = ConnectorIcons.TELEGRAM,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "BotFather → /newbot → Token",
                color = 0xFF229ED9.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "github",
                name = "GitHub",
                detail = "Issues, PRs and code — already linked",
                glyph = ConnectorIcons.GITHUB,
                kind = ConnectorDef.ConnectorKind.NATIVE,
                color = 0xFF2B2F36.toInt(),
                autoConnect = true
            ),
            ConnectorDef(
                id = "whatsapp",
                name = "WhatsApp",
                detail = "Business API — needs Meta app review",
                glyph = ConnectorIcons.WHATSAPP,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Meta Developer → WhatsApp Business → Token",
                color = 0xFF25D366.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "youtube",
                name = "YouTube",
                detail = "Uploads, comments, analytics",
                glyph = ConnectorIcons.YOUTUBE,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Google Cloud → YouTube Data API v3 + OAuth",
                color = 0xFFFF0033.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "instagram",
                name = "Instagram",
                detail = "Creator account · posts and DMs",
                glyph = ConnectorIcons.INSTAGRAM,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Meta Developer → Instagram Graph API → Token",
                color = 0xFFE1306C.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "facebook",
                name = "Facebook",
                detail = "Page posts, comments, Messenger",
                glyph = ConnectorIcons.FACEBOOK,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Meta Developer → Facebook Graph API → Token",
                color = 0xFF1877F2.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "x",
                name = "X (Twitter)",
                detail = "Posts, DMs, spaces",
                glyph = ConnectorIcons.X,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "X Developer → OAuth 2.0 → Token",
                color = 0xFF000000.toInt(),
                readOnly = true
            ),
            ConnectorDef(
                id = "spotify",
                name = "Spotify",
                detail = "Playlists, playback, library",
                glyph = ConnectorIcons.SPOTIFY,
                kind = ConnectorDef.ConnectorKind.REMOTE,
                oauthHint = "Spotify Developer → OAuth → Token",
                color = 0xFF1DB954.toInt(),
                readOnly = true
            ),
        )
    }

    // Merge with MCP servers from config
    val mcpConnectors = servers.map { s ->
        ConnectorDef(
            id = "mcp:${s.name}",
            name = s.name,
            detail = if (s.isRemote) "Remote MCP server (${s.type})" else "Local MCP: ${s.command} ${s.args.joinToString(" ")}",
            glyph = ConnectorIcons.MCP_SERVER,
            kind = if (s.isRemote) ConnectorKind.REMOTE else ConnectorKind.LOCAL,
            mcpConfig = s,
            color = MaterialTheme.colorScheme.primary.value.toInt()
        )
    }

    val allConnectors = (popularConnectors + mcpConnectors)
        .filter { it.matches(filter, query, settings, mcpManager) }
        .sortedBy { it.name.lowercase() }

    ConnectorsGlassSurface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp, 16.dp, 16.dp, 100.dp), // space for nav bar
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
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
                    if (LocalHarnessGlass.current.mode != HarnessGlassMode.OFF) {
                        LiveIndicator(
                            modifier = Modifier.padding(end = 8.dp),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                // Search
                ConnectorsSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = stringResource(R.string.connectors_search_placeholder),
                    clearAction = { query = "" }
                )
                // Filter tabs
                ConnectorsFilterTabs(selected = filter, onSelect = { filter = it })
            }

            // Connector list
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
                            imageVector = androidx.compose.material.icons.Icons.Default.Search,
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
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allConnectors.forEach { connector ->
                        ConnectorRow(
                            connector = connector,
                            isConnected = connector.isConnected(settings, mcpManager),
                            isReadOnly = connector.kind != ConnectorDef.ConnectorKind.NATIVE || connector.readOnly,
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

            // Add MCP server button
            ConnectorsGlassCard(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .weight(1f, true),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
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
                    ConnectorsActionButton(
                        text = stringResource(R.string.connectors_add_mcp_action),
                        onClick = { /* handled by dialog */ },
                        variant = ConnectorsButtonVariant.PRIMARY,
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp)
                    )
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
            .graphicsLayer { alpha = if (isConnected) 1f else 0.9f }
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            // Main row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 14.dp, 16.dp, if (isExpanded) 0.dp else 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand tile
                Box(
                    modifier = Modifier.size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    connector.glyph.render(
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )
                }
                // Meta
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                            ConnectorTypeChip(
                                label = when {
                                    connector.kind == ConnectorDef.ConnectorKind.NATIVE -> "Native"
                                    connector.kind == ConnectorDef.ConnectorKind.LOCAL -> "Local"
                                    else -> "Remote"
                                },
                                icon = { mod ->
                                    Icon(
                                        imageVector = when (connector.kind) {
                                            ConnectorDef.ConnectorKind.NATIVE -> androidx.compose.material.icons.Icons.Default.Code
                                            ConnectorDef.ConnectorKind.LOCAL -> androidx.compose.material.icons.Icons.Default.Terminal
                                            else -> androidx.compose.material.icons.Icons.Default.Cloud
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = mod.size(12.dp)
                                    )
                                },
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = connector.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isConnected) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (!isReadOnly) {
                                    LiveIndicator(color = MaterialTheme.colorScheme.tertiary)
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
                // Action button
                ConnectorsActionButton(
                    text = if (isConnected) stringResource(R.string.connectors_disconnect) else stringResource(R.string.connectors_connect),
                    icon = if (isConnected) androidx.compose.material.icons.Icons.Default.Check else androidx.compose.material.icons.Icons.Default.Add,
                    onClick = { onToggle(!isConnected) },
                    variant = if (isConnected) ConnectorsButtonVariant.CONNECTED else ConnectorsButtonVariant.PRIMARY
                )
            }
            // Expanded detail
            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    connector.oauthHint?.let {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.InfoOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    connector.mcpConfig?.let { cfg ->
                        val status = connector.status
                        if (status != null && status.toolCount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Code,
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = status.error!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    if (isReadOnly) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.LockOutline,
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

/** Connector definition with renderable brand icon. */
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

    fun matches(filter: ConnectorsFilter, query: String, settings: AppSettings, mcpManager: McpManager): Boolean {
        if (query.isNotBlank()) {
            val q = query.lowercase()
            if (!name.lowercase().contains(q) && !detail.lowercase().contains(q)) return false
        }
        return when (filter) {
            ConnectorsFilter.ALL -> true
            ConnectorsFilter.CONNECTED -> isConnected(settings, mcpManager)
            ConnectorsFilter.AVAILABLE -> !isConnected(settings, mcpManager)
        }
    }

    fun isConnected(settings: AppSettings, mcpManager: McpManager): Boolean = when {
        kind == ConnectorDef.ConnectorKind.NATIVE -> autoConnect || (id == "github")
        else -> mcpConfig?.enabled == true && mcpManager.statusFor(mcpConfig!!.name)?.state == "connected"
    }

    fun connect(scope: CoroutineScope, context: Context, mcpManager: McpManager, settings: AppSettings, container: AppContainer) {
        when (kind) {
            ConnectorDef.ConnectorKind.NATIVE -> {
                if (id == "github") {
                    // GitHub handled by existing GitHubIntegrationSection
                }
                if (id == "telegram") {
                    scope.launch(Dispatchers.IO) { container.telegram.startSetup() }
                }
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
            ConnectorDef.ConnectorKind.NATIVE -> { /* handled elsewhere */ }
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
            Image(
                painter = painterResource(R.drawable.ic_brand_discord),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object TELEGRAM : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_telegram),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object GITHUB : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object WHATSAPP : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_whatsapp),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object YOUTUBE : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_youtube),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object INSTAGRAM : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_instagram),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object FACEBOOK : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_facebook),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object X : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_x),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object SPOTIFY : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Image(
                painter = painterResource(R.drawable.ic_brand_spotify),
                contentDescription = null,
                modifier = modifier,
                colorFilter = ColorFilter.tint(tint)
            )
    }
    object MCP_SERVER : ConnectorGlyph {
        @Composable override fun render(modifier: Modifier, tint: Color) =
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.DeveloperBoard,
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

