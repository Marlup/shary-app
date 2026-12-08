package com.shary.app.ui.connector.presentation

import com.shary.app.core.domain.types.enums.ConnectorAuditDecision
import com.shary.app.core.domain.types.enums.ConnectorClientStatus
import com.shary.app.core.domain.types.valueobjects.ConnectorAuditEvent
import com.shary.app.core.domain.types.valueobjects.ConnectorClient
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsCopy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectorsPresenterTest {

    private class FakeStateSource : ConnectorsStateSource {
        override val clients = MutableStateFlow<List<ConnectorClient>>(emptyList())
        override val auditEvents = MutableStateFlow<List<ConnectorAuditEvent>>(emptyList())
        override val pendingApprovalCount = MutableStateFlow(0)
        override val renewalRequiredCount = MutableStateFlow(0)
        override val mcpEnabled = MutableStateFlow(false)
        override val message = MutableStateFlow<String?>(null)
    }

    private class RecordingCommands : ConnectorsCommandSink {
        val events = mutableListOf<String>()

        override fun setMcpEnabled(enabled: Boolean) {
            events += "mcp:$enabled"
        }

        override fun revokeConnector(clientId: String) {
            events += "revoke:$clientId"
        }

        override fun revokeAllConnectors() {
            events += "revokeAll"
        }
    }

    private class Env {
        val source = FakeStateSource()
        val commands = RecordingCommands()
        val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        val presenter = ConnectorsPresenter(
            source = source,
            commands = commands,
            endpoint = "https://mcp.example.dev",
            scope = scope
        )

        fun dispose() = scope.cancel()
    }

    private fun runPresenterTest(block: (Env) -> Unit) = runBlocking {
        val env = Env()
        try {
            block(env)
        } finally {
            env.dispose()
        }
    }

    private fun client(
        clientId: String,
        displayName: String = clientId,
        createdAt: Long = 1_700_000_000L,
        status: ConnectorClientStatus = ConnectorClientStatus.PAIRED_FULL,
        grantId: String = "grant_$clientId",
        lastActivityAt: Long? = null
    ) = ConnectorClient(
        clientId = clientId,
        displayName = displayName,
        createdAt = createdAt,
        status = status,
        lastActivityAt = lastActivityAt,
        grantId = grantId
    )

    private fun audit(operation: String, timestamp: Long, clientId: String = "client_1") =
        ConnectorAuditEvent(
            eventId = "event_$timestamp",
            timestamp = timestamp,
            clientId = clientId,
            requestId = "request_$timestamp",
            operation = operation,
            targetType = "field",
            targetIds = listOf("field_1"),
            decision = ConnectorAuditDecision.ALLOWED,
            reasonCode = "allowed"
        )

    @Test
    fun grantsKeepOnlyActiveRemoteGrantsNewestFirst() = runPresenterTest { env ->
        env.source.clients.value = listOf(
            client("old", createdAt = 1_000L),
            client("revoked", createdAt = 5_000L, status = ConnectorClientStatus.REVOKED),
            client("local", createdAt = 6_000L, grantId = ""),
            client("new", createdAt = 9_000L)
        )

        val state = env.presenter.state.value

        assertEquals(listOf("new", "old"), state.grants.map { it.clientId })
        assertEquals(2, state.grantCount)
        assertTrue(state.hasGrants)
        assertEquals("Active vault grants: 2", state.grantsHeadline)
        assertEquals("https://mcp.example.dev", state.endpoint)
    }

    @Test
    fun auditShowsTheFiveMostRecentEventsNewestFirst() = runPresenterTest { env ->
        env.source.auditEvents.value = (1L..7L).map { index ->
            audit(operation = "op$index", timestamp = index)
        }

        val state = env.presenter.state.value

        assertEquals(listOf("op7", "op6", "op5", "op4", "op3"), state.activity.map { it.operation })
        assertEquals(5, state.activityCount)
        assertEquals("Recent MCP activity: 5", state.activityHeadline)
        assertEquals("op7 • allowed", state.activity.first().label)
    }

    @Test
    fun capabilityStateDrivesStatusLineAndDisabledReason() = runPresenterTest { env ->
        env.source.mcpEnabled.value = false
        var state = env.presenter.state.value
        assertEquals("MCP capability disabled", state.statusLine)
        assertEquals(ConnectorsCopy.DISABLED_EXPLANATION, state.capabilityExplanation)
        assertFalse(state.mcpEnabled)

        env.source.mcpEnabled.value = true
        state = env.presenter.state.value
        assertEquals("0 active grant(s)", state.statusLine)
        assertEquals(ConnectorsCopy.ENABLED_EXPLANATION, state.capabilityExplanation)
    }

    @Test
    fun countsAndMessageAreProjectedWithoutDomainTypes() = runPresenterTest { env ->
        env.source.pendingApprovalCount.value = 2
        env.source.renewalRequiredCount.value = 1
        env.source.message.value = "Vault grant revoked"

        val state = env.presenter.state.value

        assertEquals(2, state.pendingApprovalCount)
        assertEquals(1, state.renewalRequiredCount)
        assertEquals(
            "Pending owner approvals: 2 | Grants near renewal: 1",
            state.approvalSummary
        )
        assertEquals("Vault grant revoked", state.message)
    }

    @Test
    fun policyRowsAreAlwaysProjected() = runPresenterTest { env ->
        val state = env.presenter.state.value
        assertEquals(3, state.policy.size)
        assertEquals("Sensitive fields", state.policy.first().key)
    }

    @Test
    fun actionsAreRoutedToTheCommandSink() = runPresenterTest { env ->
        env.presenter.onAction(ConnectorsAction.SetMcpEnabled(true))
        env.presenter.onAction(ConnectorsAction.RevokeGrant("client_9"))
        env.presenter.onAction(ConnectorsAction.RevokeAll)

        assertEquals(
            listOf("mcp:true", "revoke:client_9", "revokeAll"),
            env.commands.events
        )
    }

    @Test
    fun initialSnapshotUsesCurrentFlowValuesWithoutWaitingForEmission() = runBlocking {
        val source = FakeStateSource()
        source.clients.value = listOf(client("client_1"))
        source.mcpEnabled.value = true
        val scope = CoroutineScope(SupervisorJob())
        try {
            val presenter = ConnectorsPresenter(
                source = source,
                commands = RecordingCommands(),
                endpoint = "https://mcp.example.dev",
                scope = scope
            )

            val state = presenter.state.value

            assertEquals(1, state.grantCount)
            assertEquals("1 active grant(s)", state.statusLine)
        } finally {
            scope.cancel()
        }
    }
}
