package com.shary.app.ui.connector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.shary.app.BuildConfig
import com.shary.app.core.domain.types.valueobjects.ConnectorClient
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsTone
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.presentation.ConnectorsPolicyProjection
import com.shary.app.ui.connector.presentation.connectorGrantUi
import com.shary.app.ui.connector.variants.baseline.BaselineConnectorsScreen

/**
 * Navigation entry point for the Connectors section.
 *
 * The screen resolves the variant host; all ViewModel, dialog, and navigation
 * work lives in [ConnectorsHost]. The navigation signature is unchanged.
 */
@Composable
fun ConnectorsScreen(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    ConnectorsHost(navController = navController, onLogout = onLogout)
}

/**
 * Baseline body kept for the existing instrumented Connectors test and for
 * callers that already hold display-ready values.
 *
 * Production goes through [ConnectorsHost]; this wrapper only rebuilds the
 * neutral state and delegates to [BaselineConnectorsScreen], so the baseline
 * layout has exactly one implementation.
 */
@Composable
internal fun ConnectorsContent(
    mcpEnabled: Boolean,
    connectorMessage: String?,
    pendingApprovalCount: Int,
    renewalRequiredCount: Int,
    activeRemoteConnectorClients: List<ConnectorClient>,
    recentActivityLabels: List<String>,
    onToggleMcp: (Boolean) -> Unit,
    onRevokeConnector: (String) -> Unit,
    onRevokeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = remember(
        mcpEnabled,
        connectorMessage,
        pendingApprovalCount,
        renewalRequiredCount,
        activeRemoteConnectorClients,
        recentActivityLabels
    ) {
        ConnectorsUiState(
            mcpEnabled = mcpEnabled,
            endpoint = BuildConfig.SHARY_MCP_BASE_URL,
            grants = activeRemoteConnectorClients.map { client ->
                connectorGrantUi(
                    clientId = client.clientId,
                    displayName = client.displayName,
                    status = client.status,
                    grantId = client.grantId,
                    lastActivityAt = client.lastActivityAt
                )
            },
            activity = recentActivityLabels.map { label ->
                ConnectorsActivityUi(
                    operation = label.substringBefore(" • "),
                    decisionLabel = label.substringAfter(" • ", ""),
                    decisionTone = ConnectorsTone.NEUTRAL,
                    timeLabel = "",
                    label = label
                )
            },
            policy = ConnectorsPolicyProjection.rows(),
            pendingApprovalCount = pendingApprovalCount,
            renewalRequiredCount = renewalRequiredCount,
            message = connectorMessage
        )
    }

    BaselineConnectorsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ConnectorsAction.SetMcpEnabled -> onToggleMcp(action.enabled)
                is ConnectorsAction.RevokeGrant -> onRevokeConnector(action.clientId)
                ConnectorsAction.RevokeAll -> onRevokeAll()
            }
        },
        modifier = modifier
    )
}
