package com.shary.app.ui.connector.variants.baseline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsCopy
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.theme.SurfaceMid
import com.shary.app.ui.theme.TextMuted
import com.shary.app.ui.theme.Violet700

/**
 * The current production Connectors layout, expressed only through
 * [ConnectorsUiState] and [ConnectorsAction]. This is the parity reference for
 * every other variant: same cards, same copy, same one-line grant summaries,
 * same audit strings.
 */
@Composable
fun BaselineConnectorsScreen(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BaselineCapabilityCard(state, onAction)
        BaselineGrantsCard(state, onAction)
        BaselineActivityCard(state)

        Text(
            text = ConnectorsCopy.FOOTNOTE,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun BaselineCapabilityCard(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMid
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ConnectorsCopy.CAPABILITY_TITLE,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = ConnectorsCopy.CAPABILITY_DESCRIPTION,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.mcpEnabled,
                    onCheckedChange = { enabled -> onAction(ConnectorsAction.SetMcpEnabled(enabled)) },
                    modifier = Modifier.semantics {
                        contentDescription = ConnectorsCopy.CAPABILITY_SWITCH_DESCRIPTION
                    }
                )
            }
            HorizontalDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = ConnectorsCopy.ENDPOINT_LABEL,
                    style = MaterialTheme.typography.bodyMedium
                )
                SelectionContainer {
                    Text(
                        text = state.endpoint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = state.capabilityExplanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.approvalSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.message?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Violet700
                    )
                }
            }
        }
    }
}

@Composable
private fun BaselineGrantsCard(
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMid
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = state.grantsHeadline,
                style = MaterialTheme.typography.bodyMedium
            )
            if (!state.hasGrants) {
                Text(
                    text = ConnectorsCopy.EMPTY_GRANTS,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.grants.forEach { grant ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = grant.displayName,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = grant.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onAction(ConnectorsAction.RevokeGrant(grant.clientId)) }) {
                            Text(ConnectorsCopy.REVOKE)
                        }
                    }
                }
                Button(onClick = { onAction(ConnectorsAction.RevokeAll) }) {
                    Text(ConnectorsCopy.REVOKE_ALL)
                }
            }
        }
    }
}

@Composable
private fun BaselineActivityCard(state: ConnectorsUiState) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMid
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = state.activityHeadline,
                style = MaterialTheme.typography.bodyMedium
            )
            state.activity.forEach { entry ->
                Text(
                    text = "- ${entry.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.activity.isEmpty()) {
                Text(
                    text = ConnectorsCopy.EMPTY_ACTIVITY,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
