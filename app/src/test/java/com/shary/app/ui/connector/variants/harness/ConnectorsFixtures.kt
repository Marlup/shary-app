package com.shary.app.ui.connector.variants.harness

import com.shary.app.core.domain.types.enums.ConnectorAuditDecision
import com.shary.app.core.domain.types.enums.ConnectorClientStatus
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.presentation.ConnectorsPolicyProjection
import com.shary.app.ui.connector.presentation.connectorActivityUi
import com.shary.app.ui.connector.presentation.connectorGrantUi
import java.time.ZoneId
import java.util.Locale

/** One named [ConnectorsUiState] fixture used by the screenshot and semantics tests. */
internal data class ConnectorsVariantStateFixture(
    val id: String,
    val description: String,
    val state: ConnectorsUiState
)

/**
 * Deterministic Connectors fixtures.
 *
 * Grant and audit strings are produced by the production formatters with a
 * pinned UTC zone and `Locale.US`, so the rendered timestamps never depend on
 * the machine clock or locale. The policy rows come from the production
 * projection, so the security copy cannot drift between fixtures and screens.
 */
internal object ConnectorsFixtures {

    const val CLIENT_ALPHA = "client_alpha"
    const val CLIENT_BETA = "client_beta"

    const val ENDPOINT = "https://mcp.shary.app/relay/7f3c9a"

    private val zone: ZoneId = ZoneId.of("UTC")
    private val locale: Locale = Locale.US

    /** 2026-01-01T00:00:00Z, seconds. */
    private const val EPOCH_2026_01_01 = 1_767_225_600L

    /** 2025-12-30T09:30:00Z, seconds. */
    private const val EPOCH_2025_12_30 = 1_767_087_000L

    private fun grant(
        clientId: String,
        displayName: String,
        status: ConnectorClientStatus,
        grantId: String,
        lastActivityAt: Long?
    ): ConnectorsGrantUi = connectorGrantUi(
        clientId = clientId,
        displayName = displayName,
        status = status,
        grantId = grantId,
        lastActivityAt = lastActivityAt,
        zoneId = zone,
        locale = locale
    )

    private fun activity(
        operation: String,
        decision: ConnectorAuditDecision,
        timestamp: Long
    ): ConnectorsActivityUi = connectorActivityUi(
        operation = operation,
        decision = decision,
        timestamp = timestamp,
        zoneId = zone,
        locale = locale
    )

    val empty = ConnectorsVariantStateFixture(
        id = "empty",
        description = "MCP disabled with no grants and no audit trail",
        state = ConnectorsUiState(
            mcpEnabled = false,
            endpoint = ENDPOINT,
            grants = emptyList(),
            activity = emptyList(),
            policy = ConnectorsPolicyProjection.rows()
        )
    )

    val grants = ConnectorsVariantStateFixture(
        id = "grants",
        description = "MCP enabled with two active grants and audit activity",
        state = ConnectorsUiState(
            mcpEnabled = true,
            endpoint = ENDPOINT,
            grants = listOf(
                grant(
                    clientId = CLIENT_ALPHA,
                    displayName = "Claude Desktop",
                    status = ConnectorClientStatus.PAIRED_FULL,
                    grantId = "grant_alpha1a2b3c4d",
                    lastActivityAt = EPOCH_2026_01_01
                ),
                grant(
                    clientId = CLIENT_BETA,
                    displayName = "Codex CLI",
                    status = ConnectorClientStatus.PAIRED_LIMITED,
                    grantId = "grant_beta9f8e7d6c",
                    lastActivityAt = EPOCH_2025_12_30
                )
            ),
            activity = listOf(
                activity(
                    operation = "shary.fields.list",
                    decision = ConnectorAuditDecision.ALLOWED,
                    timestamp = EPOCH_2026_01_01
                ),
                activity(
                    operation = "shary.fields.update",
                    decision = ConnectorAuditDecision.DENIED,
                    timestamp = EPOCH_2025_12_30
                ),
                activity(
                    operation = "shary.connectors.pair",
                    decision = ConnectorAuditDecision.ALLOWED,
                    timestamp = EPOCH_2025_12_30
                )
            ),
            policy = ConnectorsPolicyProjection.rows(),
            pendingApprovalCount = 1,
            renewalRequiredCount = 1
        )
    )

    val revoked = ConnectorsVariantStateFixture(
        id = "revoked",
        description = "All grants revoked with an inline result message",
        state = ConnectorsUiState(
            mcpEnabled = true,
            endpoint = ENDPOINT,
            grants = emptyList(),
            activity = listOf(
                activity(
                    operation = "shary.grants.revoke_all",
                    decision = ConnectorAuditDecision.ALLOWED,
                    timestamp = EPOCH_2025_12_30
                )
            ),
            policy = ConnectorsPolicyProjection.rows(),
            message = "All vault grants revoked."
        )
    )

    /** Single-grant state so the per-grant Revoke selector matches exactly once. */
    val singleGrant = ConnectorsVariantStateFixture(
        id = "single-grant",
        description = "One active grant, used by the semantics tests",
        state = grants.state.copy(grants = grants.state.grants.take(1))
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<ConnectorsVariantStateFixture> = listOf(
        empty,
        grants,
        revoked
    )
}
