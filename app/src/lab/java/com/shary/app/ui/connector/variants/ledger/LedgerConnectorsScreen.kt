package com.shary.app.ui.connector.variants.ledger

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsCopy
import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsPolicyRowUi
import com.shary.app.ui.connector.contract.ConnectorsTone
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.connectorGrantBreakdown
import com.shary.app.ui.connector.variants.connectorGrantMeta
import com.shary.app.ui.connector.variants.connectorsToneGlyph
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

private val Paper = Color(0xFFF7F6F2)
private val Ink = Color(0xFF131619)
private val Muted = Color(0xFF6E6C64)
private val Faint = Color(0xFF98958C)
private val Line = Color(0xFFDDD9CF)
private val LineStrong = Color(0xFFC8C3B6)
private val Accent = Color(0xFF0F5C4A)
private val AccentSoft = Color(0xFFE4F0EA)
private val Danger = Color(0xFF9A3C1C)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 10.sp,
    letterSpacing = 0.8.sp
)

/**
 * Density-first Connectors register: hairlines, monospaced facts, and a single
 * green accent. Connector status is a labelled badge, and the policy rows state
 * the enforced model rather than a decorative "secure" chip.
 */
@Composable
fun LedgerConnectorsScreen(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        LedgerHead(state)
        Spacer(Modifier.height(14.dp))
        LedgerCapability(state, onAction)
        LedgerSectionLine(label = "Connectors", trailing = connectorGrantBreakdown(state.grants))
        LedgerGrants(state, onAction)
        LedgerSectionLine(label = ConnectorsCopy.POLICY_SECTION.uppercase(), trailing = "ENFORCED")
        LedgerPolicy(state.policy)
        LedgerSectionLine(
            label = ConnectorsCopy.AUDIT_SECTION.uppercase(),
            trailing = "${state.activityCount} EVENTS"
        )
        LedgerAudit(state)
        Spacer(Modifier.height(12.dp))
        Text(
            text = ConnectorsCopy.FOOTNOTE,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Faint)
        )
    }
}

@Composable
private fun LedgerHead(state: ConnectorsUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CONNECT · MCP",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.2.sp),
                color = Faint,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (state.mcpEnabled) "ON" else "OFF",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                color = if (state.mcpEnabled) Accent else Danger
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Connect",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        )
        Text(
            text = state.statusLine,
            style = mono.copy(fontSize = 10.sp, letterSpacing = 0.4.sp),
            color = Muted
        )
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LineStrong)
    }
}

@Composable
private fun LedgerCapability(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ConnectorsCopy.CAPABILITY_TITLE,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 15.sp,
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
                checkedTrackColor = Accent,
                uncheckedThumbColor = Faint,
                uncheckedTrackColor = Color(0xFFE7E4DC),
                uncheckedBorderColor = LineStrong
            ),
            modifier = Modifier.semantics {
                contentDescription = ConnectorsCopy.CAPABILITY_SWITCH_DESCRIPTION
            }
        )
    }
    HorizontalDivider(color = Line)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = ConnectorsCopy.ENDPOINT_LABEL.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.sp),
            color = Faint
        )
        SelectionContainer {
            Text(
                text = state.endpoint,
                style = mono.copy(fontSize = 10.sp, letterSpacing = 0.sp),
                color = Ink
            )
        }
        Text(
            text = state.capabilityExplanation,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
        )
        Text(
            text = state.approvalSummary,
            style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.3.sp),
            color = Muted
        )
        state.message?.let { message ->
            Text(
                text = message,
                style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.3.sp),
                color = Accent
            )
        }
    }
    HorizontalDivider(color = LineStrong)
}

@Composable
private fun LedgerSectionLine(label: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = mono.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
            color = Ink,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = trailing,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.6.sp),
            color = Faint
        )
    }
    HorizontalDivider(color = LineStrong)
}

@Composable
private fun LedgerGrants(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    if (!state.hasGrants) {
        Text(
            text = ConnectorsCopy.EMPTY_GRANTS,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Muted),
            modifier = Modifier.padding(vertical = 12.dp)
        )
        return
    }
    state.grants.forEach { grant ->
        LedgerGrantRow(grant) { onAction(ConnectorsAction.RevokeGrant(grant.clientId)) }
        HorizontalDivider(color = Line)
    }
    LedgerGhostAction(
        label = ConnectorsCopy.REVOKE_ALL,
        color = Danger,
        onClick = { onAction(ConnectorsAction.RevokeAll) }
    )
}

@Composable
private fun LedgerGrantRow(grant: ConnectorsGrantUi, onRevoke: () -> Unit) {
    val meta = connectorGrantMeta(grant.lastActivityLabel, grant.grantSuffix)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(AccentSoft, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "▣",
                style = mono.copy(fontSize = 12.sp),
                color = Accent
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = grant.displayName,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 0.2.sp),
                    color = Muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        LedgerBadge(label = grant.statusLabel, tone = grant.statusTone)
        LedgerGhostAction(
            label = ConnectorsCopy.REVOKE,
            color = Danger,
            onClick = onRevoke
        )
    }
}

@Composable
private fun LedgerBadge(label: String, tone: ConnectorsTone) {
    val color = tone.ledgerInk()
    Row(
        modifier = Modifier
            .background(AccentSoft.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = connectorsToneGlyph(tone),
            style = mono.copy(fontSize = 8.sp),
            color = color
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label.uppercase(),
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
            color = color
        )
    }
}

@Composable
private fun LedgerPolicy(policy: List<ConnectorsPolicyRowUi>) {
    policy.forEach { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                text = "${connectorsToneGlyph(row.tone)} ${row.value.uppercase()}",
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                color = row.tone.ledgerInk()
            )
        }
        HorizontalDivider(color = Line)
    }
}

@Composable
private fun LedgerAudit(state: ConnectorsUiState) {
    if (state.activity.isEmpty()) {
        Text(
            text = ConnectorsCopy.EMPTY_ACTIVITY,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = Muted),
            modifier = Modifier.padding(vertical = 12.dp)
        )
        return
    }
    state.activity.forEach { entry ->
        LedgerAuditRow(entry)
        HorizontalDivider(color = Line)
    }
}

@Composable
private fun LedgerAuditRow(entry: ConnectorsActivityUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = entry.timeLabel,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.2.sp),
            color = Faint,
            modifier = Modifier.width(92.dp)
        )
        Text(
            text = entry.operation,
            style = mono.copy(fontSize = 9.5.sp, letterSpacing = 0.2.sp),
            color = Ink,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${connectorsToneGlyph(entry.decisionTone)} ${entry.decisionLabel.uppercase()}",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
            color = entry.decisionTone.ledgerInk()
        )
    }
}

@Composable
private fun LedgerGhostAction(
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
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            style = mono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            color = color
        )
    }
}

private fun ConnectorsTone.ledgerInk(): Color = when (this) {
    ConnectorsTone.SUCCESS -> Accent
    ConnectorsTone.WARNING -> Danger
    ConnectorsTone.DANGER -> Danger
    ConnectorsTone.INFO -> Muted
    ConnectorsTone.NEUTRAL -> Faint
}
