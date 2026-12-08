package com.shary.app.ui.connector.variants.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.core.designsystem.SharyStatusBadge
import com.shary.app.core.designsystem.SharyStatusTone
import com.shary.app.core.designsystem.SharySurfaceCard
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsCopy
import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsPolicyRowUi
import com.shary.app.ui.connector.contract.ConnectorsTone
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.connectorGrantBreakdown
import com.shary.app.ui.connector.variants.connectorGrantMeta
import com.shary.app.ui.connector.variants.connectorMonogram
import com.shary.app.ui.connector.variants.connectorsToneGlyph
import com.shary.app.ui.theme.OutfitFamily

private val Ivory = Color(0xFFFBF7F0)
private val Card = Color(0xFFFFFDF9)
private val Ink = Color(0xFF26201B)
private val Muted = Color(0xFF7A6F63)
private val Faint = Color(0xFFA79C8E)
private val Line = Color(0xFFE7DED2)
private val Terracotta = Color(0xFFB4522F)
private val TerracottaSoft = Color(0xFFF7E9E1)
private val Teal = Color(0xFF2F6F68)
private val TealSoft = Color(0xFFE3EFEC)

private val serif = FontFamily.Serif

/**
 * Warm record-style Connectors layout: ivory cards, serif names, a terracotta
 * action, and teal for trust states. The policy and audit panels use the same
 * card shell as the rest of the Canvas direction.
 */
@Composable
fun CanvasConnectorsScreen(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ivory)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CanvasHead(state)
        CanvasCapability(state, onAction)
        CanvasGrants(state, onAction)
        CanvasPolicy(state.policy)
        CanvasAudit(state)
        Text(
            text = ConnectorsCopy.FOOTNOTE,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Faint)
        )
    }
}

@Composable
private fun CanvasHead(state: ConnectorsUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Connections",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.4.sp,
                color = Terracotta
            )
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Connect",
            style = TextStyle(
                fontFamily = serif,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        )
        Text(
            text = state.statusLine + " · " + connectorGrantBreakdown(state.grants),
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
        )
    }
}

@Composable
private fun CanvasCapability(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    SharySurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Card,
        borderColor = Line
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ConnectorsCopy.CAPABILITY_TITLE,
                        style = TextStyle(
                            fontFamily = serif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Ink
                        )
                    )
                    Text(
                        text = ConnectorsCopy.CAPABILITY_DESCRIPTION,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
                    )
                }
                Switch(
                    checked = state.mcpEnabled,
                    onCheckedChange = { enabled -> onAction(ConnectorsAction.SetMcpEnabled(enabled)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Terracotta,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Faint,
                        uncheckedBorderColor = Line
                    ),
                    modifier = Modifier.semantics {
                        contentDescription = ConnectorsCopy.CAPABILITY_SWITCH_DESCRIPTION
                    }
                )
            }
            HorizontalDivider(color = Line)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = ConnectorsCopy.ENDPOINT_LABEL,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Faint)
                )
                SelectionContainer {
                    Text(
                        text = state.endpoint,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Teal)
                    )
                }
                Text(
                    text = state.capabilityExplanation,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
                )
                Text(
                    text = state.approvalSummary,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Muted)
                )
                state.message?.let { message ->
                    Text(
                        text = message,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Terracotta)
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasGrants(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    SharySurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Card,
        borderColor = Line
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Vault grants",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    color = Terracotta
                )
            )
            if (!state.hasGrants) {
                Text(
                    text = ConnectorsCopy.EMPTY_GRANTS,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Muted)
                )
            } else {
                state.grants.forEachIndexed { index, grant ->
                    if (index > 0) HorizontalDivider(color = Line)
                    CanvasGrantRow(grant) { onAction(ConnectorsAction.RevokeGrant(grant.clientId)) }
                }
                HorizontalDivider(color = Line)
                CanvasLinkAction(
                    label = ConnectorsCopy.REVOKE_ALL,
                    color = Terracotta,
                    onClick = { onAction(ConnectorsAction.RevokeAll) }
                )
            }
        }
    }
}

@Composable
private fun CanvasGrantRow(grant: ConnectorsGrantUi, onRevoke: () -> Unit) {
    val meta = connectorGrantMeta(grant.lastActivityLabel, grant.grantSuffix)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    if (grant.statusTone == ConnectorsTone.SUCCESS) TealSoft else TerracottaSoft,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = connectorMonogram(grant.displayName),
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (grant.statusTone == ConnectorsTone.SUCCESS) Teal else Terracotta
                )
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = grant.displayName,
                style = TextStyle(
                    fontFamily = serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 10.5.sp, color = Muted),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        SharyStatusBadge(
            label = "${connectorsToneGlyph(grant.statusTone)} ${grant.statusLabel}",
            tone = grant.statusTone.canvasBadge()
        )
        CanvasLinkAction(
            label = ConnectorsCopy.REVOKE,
            color = Terracotta,
            onClick = onRevoke
        )
    }
}

@Composable
private fun CanvasPolicy(policy: List<ConnectorsPolicyRowUi>) {
    SharySurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Card,
        borderColor = Line
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = ConnectorsCopy.POLICY_SECTION,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    color = Terracotta
                )
            )
            policy.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = Line)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.key,
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 13.sp, color = Ink)
                        )
                        Text(
                            text = row.detail,
                            style = TextStyle(fontFamily = OutfitFamily, fontSize = 10.5.sp, color = Faint)
                        )
                    }
                    Text(
                        text = row.value,
                        style = TextStyle(
                            fontFamily = OutfitFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = row.tone.canvasInk()
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasAudit(state: ConnectorsUiState) {
    SharySurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Card,
        borderColor = Line
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ConnectorsCopy.AUDIT_SECTION,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    color = Terracotta
                )
            )
            if (state.activity.isEmpty()) {
                Text(
                    text = ConnectorsCopy.EMPTY_ACTIVITY,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Muted)
                )
            } else {
                state.activity.forEach { entry -> CanvasAuditRow(entry) }
            }
        }
    }
}

@Composable
private fun CanvasAuditRow(entry: ConnectorsActivityUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = entry.timeLabel,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 10.sp, color = Faint),
            modifier = Modifier.widthIn(min = 96.dp)
        )
        Text(
            text = entry.operation,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Ink),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${connectorsToneGlyph(entry.decisionTone)} ${entry.decisionLabel}",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = entry.decisionTone.canvasInk()
            )
        )
    }
}

@Composable
private fun CanvasLinkAction(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .widthIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        )
    }
}

private fun ConnectorsTone.canvasBadge(): SharyStatusTone = when (this) {
    ConnectorsTone.SUCCESS -> SharyStatusTone.Success
    ConnectorsTone.INFO -> SharyStatusTone.Info
    ConnectorsTone.WARNING -> SharyStatusTone.Warning
    ConnectorsTone.DANGER -> SharyStatusTone.Danger
    ConnectorsTone.NEUTRAL -> SharyStatusTone.Neutral
}

private fun ConnectorsTone.canvasInk(): Color = when (this) {
    ConnectorsTone.SUCCESS -> Teal
    ConnectorsTone.INFO -> Teal
    ConnectorsTone.WARNING -> Terracotta
    ConnectorsTone.DANGER -> Terracotta
    ConnectorsTone.NEUTRAL -> Muted
}
