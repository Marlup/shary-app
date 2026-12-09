package com.shary.app.ui.connector.variants.console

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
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

private val Background = Color(0xFF0E1116)
private val Panel = Color(0xFF151A20)
private val Line = Color(0xFF262F3A)
private val TextPrimary = Color(0xFFE9EEF3)
private val Muted = Color(0xFF94A1AE)
private val Faint = Color(0xFF6D7A87)
private val Lime = Color(0xFFC8F24E)
private val LimeInk = Color(0xFF16210A)
private val Cyan = Color(0xFF5AD7E8)
private val Amber = Color(0xFFF2C14E)
private val Danger = Color(0xFFFF7A6B)

private val mono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

/**
 * Dark action-first Connectors console: labelled state badges, a lime
 * capability switch, cyan trust values, and the audit trail in the same panel
 * language as the rest of the Console direction.
 */
@Composable
fun ConsoleConnectorsScreen(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ConsoleHead(state)
        ConsoleCapability(state, onAction)
        ConsoleGrants(state, onAction)
        ConsolePolicy(state.policy)
        ConsoleAudit(state)
        Text(
            text = ConnectorsCopy.FOOTNOTE,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
            color = Faint
        )
    }
}

@Composable
private fun ConsoleHead(state: ConnectorsUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "CONNECTIONS",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.2.sp),
                color = Faint,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (state.mcpEnabled) "MCP ON" else "MCP OFF",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                color = if (state.mcpEnabled) Lime else Danger
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Connect",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        )
        Text(
            text = "${state.statusLine.uppercase()} · ${connectorGrantBreakdown(state.grants)}",
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.6.sp),
            color = Muted
        )
    }
}

@Composable
private fun ConsoleCapability(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CAPABILITY",
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
                    color = Faint
                )
                Text(
                    text = ConnectorsCopy.CAPABILITY_TITLE,
                    style = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = ConnectorsCopy.CAPABILITY_DESCRIPTION,
                    style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Muted)
                )
            }
            Switch(
                checked = state.mcpEnabled,
                onCheckedChange = { enabled -> onAction(ConnectorsAction.SetMcpEnabled(enabled)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LimeInk,
                    checkedTrackColor = Lime,
                    uncheckedThumbColor = Faint,
                    uncheckedTrackColor = Line,
                    uncheckedBorderColor = Line
                ),
                modifier = Modifier.semantics {
                    contentDescription = ConnectorsCopy.CAPABILITY_SWITCH_DESCRIPTION
                }
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "ENDPOINT",
                style = mono.copy(fontSize = 8.sp, letterSpacing = 1.sp),
                color = Faint,
                modifier = Modifier.width(70.dp)
            )
            SelectionContainer {
                Text(
                    text = state.endpoint,
                    style = mono.copy(fontSize = 9.sp, letterSpacing = 0.sp),
                    color = Cyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = state.capabilityExplanation,
            style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.sp, color = Muted)
        )
        Text(
            text = state.approvalSummary.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.4.sp),
            color = Muted
        )
        state.message?.let { message ->
            Text(
                text = message,
                style = mono.copy(fontSize = 9.sp, letterSpacing = 0.3.sp),
                color = Lime
            )
        }
    }
}

@Composable
private fun ConsoleGrants(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "GRANTS",
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
                color = Faint,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${state.grantCount}",
                style = mono.copy(fontSize = 10.sp, letterSpacing = 0.4.sp),
                color = Cyan
            )
        }
        if (!state.hasGrants) {
            Text(
                text = ConnectorsCopy.EMPTY_GRANTS,
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
            )
        } else {
            state.grants.forEach { grant ->
                ConsoleGrantRow(grant) { onAction(ConnectorsAction.RevokeGrant(grant.clientId)) }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))
            ConsoleDangerAction(
                label = ConnectorsCopy.REVOKE_ALL,
                onClick = { onAction(ConnectorsAction.RevokeAll) }
            )
        }
    }
}

@Composable
private fun ConsoleGrantRow(grant: ConnectorsGrantUi, onRevoke: () -> Unit) {
    val meta = connectorGrantMeta(grant.lastActivityLabel, grant.grantSuffix)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(Background, RoundedCornerShape(7.dp))
                .border(1.dp, Line, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "▣",
                style = mono.copy(fontSize = 11.sp),
                color = Cyan
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = grant.displayName,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta.uppercase(),
                    style = mono.copy(fontSize = 8.sp, letterSpacing = 0.3.sp),
                    color = Faint,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        ConsoleBadge(label = grant.statusLabel, tone = grant.statusTone)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .widthIn(min = 60.dp)
                .clickable(role = Role.Button, onClick = onRevoke),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ConnectorsCopy.REVOKE.uppercase(),
                style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                color = Danger
            )
        }
    }
}

@Composable
private fun ConsoleBadge(label: String, tone: ConnectorsTone) {
    val color = tone.consoleInk()
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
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
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.5.sp),
            color = color
        )
    }
}

@Composable
private fun ConsolePolicy(policy: List<ConnectorsPolicyRowUi>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = ConnectorsCopy.POLICY_SECTION.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
        policy.forEachIndexed { index, row ->
            if (index > 0) {
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.key,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 12.sp, color = TextPrimary)
                    )
                    Text(
                        text = row.detail,
                        style = TextStyle(fontFamily = OutfitFamily, fontSize = 10.sp, color = Faint)
                    )
                }
                Text(
                    text = "${connectorsToneGlyph(row.tone)} ${row.value.uppercase()}",
                    style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                    color = row.tone.consoleInk()
                )
            }
        }
    }
}

@Composable
private fun ConsoleAudit(state: ConnectorsUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = ConnectorsCopy.AUDIT_SECTION.uppercase(),
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 1.1.sp),
            color = Faint
        )
        if (state.activity.isEmpty()) {
            Text(
                text = ConnectorsCopy.EMPTY_ACTIVITY,
                style = TextStyle(fontFamily = OutfitFamily, fontSize = 11.5.sp, color = Muted)
            )
        } else {
            state.activity.forEach { entry -> ConsoleAuditRow(entry) }
        }
    }
}

@Composable
private fun ConsoleAuditRow(entry: ConnectorsActivityUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = entry.timeLabel,
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.2.sp),
            color = Cyan,
            modifier = Modifier.widthIn(min = 92.dp)
        )
        Text(
            text = entry.operation,
            style = mono.copy(fontSize = 8.5.sp, letterSpacing = 0.2.sp),
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${connectorsToneGlyph(entry.decisionTone)} ${entry.decisionLabel.uppercase()}",
            style = mono.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
            color = entry.decisionTone.consoleInk()
        )
    }
}

@Composable
private fun ConsoleDangerAction(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .background(Danger.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .border(1.dp, Danger.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            style = mono.copy(fontSize = 9.sp, letterSpacing = 1.sp),
            color = Danger
        )
    }
}

private fun ConnectorsTone.consoleInk(): Color = when (this) {
    ConnectorsTone.SUCCESS -> Lime
    ConnectorsTone.INFO -> Cyan
    ConnectorsTone.WARNING -> Amber
    ConnectorsTone.DANGER -> Danger
    ConnectorsTone.NEUTRAL -> Muted
}
