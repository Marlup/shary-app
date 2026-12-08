package com.shary.app.ui.connector.presentation

import com.shary.app.core.domain.types.valueobjects.ConnectorAuditEvent
import com.shary.app.core.domain.types.valueobjects.ConnectorClient
import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the host boundary.
 *
 * Counts are projected here instead of exposing the coordinator's pending
 * operation / renewal credential types, so the presenter only depends on the
 * facts the screen displays.
 */
interface ConnectorsStateSource {
    val clients: StateFlow<List<ConnectorClient>>
    val auditEvents: StateFlow<List<ConnectorAuditEvent>>
    val pendingApprovalCount: StateFlow<Int>
    val renewalRequiredCount: StateFlow<Int>
    val mcpEnabled: StateFlow<Boolean>
    val message: StateFlow<String?>
}

/** Write side of the host boundary; the host forwards to the ViewModel. */
interface ConnectorsCommandSink {
    fun setMcpEnabled(enabled: Boolean)
    fun revokeConnector(clientId: String)
    fun revokeAllConnectors()
}
