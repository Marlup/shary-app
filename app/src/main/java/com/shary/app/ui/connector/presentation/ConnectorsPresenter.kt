package com.shary.app.ui.connector.presentation

import com.shary.app.core.domain.types.enums.ConnectorClientStatus
import com.shary.app.core.domain.types.valueobjects.ConnectorAuditEvent
import com.shary.app.core.domain.types.valueobjects.ConnectorClient
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Projects connector repository/coordinator state into [ConnectorsUiState] and
 * routes [ConnectorsAction]s back through [ConnectorsCommandSink].
 *
 * The projection keeps the pre-variant selection rules exactly: only remote
 * grants (a `grant_` id) that are not revoked are listed newest first, and the
 * audit trail shows the five most recent events newest first.
 */
class ConnectorsPresenter(
    private val source: ConnectorsStateSource,
    private val commands: ConnectorsCommandSink,
    private val endpoint: String,
    scope: CoroutineScope
) {
    private data class CatalogSnapshot(
        val grants: List<ConnectorsGrantUi>,
        val activity: List<ConnectorsActivityUi>
    )

    private data class EnvironmentSnapshot(
        val mcpEnabled: Boolean,
        val pendingApprovalCount: Int,
        val renewalRequiredCount: Int,
        val message: String?
    )

    private val catalog = combine(source.clients, source.auditEvents) { clients, audit ->
        CatalogSnapshot(
            grants = projectGrants(clients),
            activity = projectActivity(audit)
        )
    }

    private val environment = combine(
        source.mcpEnabled,
        source.pendingApprovalCount,
        source.renewalRequiredCount,
        source.message
    ) { mcpEnabled, pending, renewal, message ->
        EnvironmentSnapshot(
            mcpEnabled = mcpEnabled,
            pendingApprovalCount = pending,
            renewalRequiredCount = renewal,
            message = message
        )
    }

    val state: StateFlow<ConnectorsUiState> = combine(catalog, environment) { currentCatalog, currentEnvironment ->
        project(currentCatalog, currentEnvironment)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = project(
            CatalogSnapshot(
                grants = projectGrants(source.clients.value),
                activity = projectActivity(source.auditEvents.value)
            ),
            EnvironmentSnapshot(
                mcpEnabled = source.mcpEnabled.value,
                pendingApprovalCount = source.pendingApprovalCount.value,
                renewalRequiredCount = source.renewalRequiredCount.value,
                message = source.message.value
            )
        )
    )

    fun onAction(action: ConnectorsAction) {
        when (action) {
            is ConnectorsAction.SetMcpEnabled -> commands.setMcpEnabled(action.enabled)
            is ConnectorsAction.RevokeGrant -> commands.revokeConnector(action.clientId)
            ConnectorsAction.RevokeAll -> commands.revokeAllConnectors()
        }
    }

    private fun project(
        catalog: CatalogSnapshot,
        environment: EnvironmentSnapshot
    ): ConnectorsUiState = ConnectorsUiState(
        mcpEnabled = environment.mcpEnabled,
        endpoint = endpoint,
        grants = catalog.grants,
        activity = catalog.activity,
        policy = ConnectorsPolicyProjection.rows(),
        pendingApprovalCount = environment.pendingApprovalCount,
        renewalRequiredCount = environment.renewalRequiredCount,
        message = environment.message
    )

    private fun projectGrants(clients: List<ConnectorClient>): List<ConnectorsGrantUi> = clients
        .filter { client ->
            client.status != ConnectorClientStatus.REVOKED &&
                client.grantId.startsWith(GRANT_ID_PREFIX)
        }
        .sortedByDescending { it.createdAt }
        .map { client ->
            connectorGrantUi(
                clientId = client.clientId,
                displayName = client.displayName,
                status = client.status,
                grantId = client.grantId,
                lastActivityAt = client.lastActivityAt
            )
        }

    private fun projectActivity(events: List<ConnectorAuditEvent>): List<ConnectorsActivityUi> = events
        .takeLast(AUDIT_WINDOW)
        .reversed()
        .map { event ->
            connectorActivityUi(
                operation = event.operation,
                decision = event.decision,
                timestamp = event.timestamp
            )
        }

    private companion object {
        const val GRANT_ID_PREFIX = "grant_"
        const val AUDIT_WINDOW = 5
    }
}
