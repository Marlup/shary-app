package com.shary.app.ui.connector.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectorsUiStateTest {

    @Test
    fun defaultsAreEmptyOffAndCarryThePolicyFreeCopy() {
        val state = ConnectorsUiState()

        assertFalse(state.mcpEnabled)
        assertEquals("MCP capability off", state.statusLine)
        assertEquals(0, state.grantCount)
        assertEquals(0, state.activityCount)
        assertFalse(state.hasGrants)
        assertEquals("Vault grants: 0", state.grantsHeadline)
        assertEquals("Recent activity: 0", state.activityHeadline)
        assertEquals("", state.approvalSummary)
        assertFalse(state.hasApprovals)
    }

    @Test
    fun enabledStateUsesTheActiveGrantCount() {
        val state = ConnectorsUiState(
            mcpEnabled = true,
            grants = listOf(grant("a"), grant("b"))
        )

        assertEquals("2 active grants", state.statusLine)
        assertTrue(state.hasGrants)
    }

    @Test
    fun approvalSummaryOnlyMentionsNonZeroCounts() {
        val state = ConnectorsUiState(pendingApprovalCount = 1, renewalRequiredCount = 2)

        assertTrue(state.hasApprovals)
        assertEquals("1 pending approval · 2 renewals due", state.approvalSummary)
    }

    @Test
    fun copyKeepsTheCompactConnectWording() {
        assertEquals("MCP capability", ConnectorsCopy.CAPABILITY_TITLE)
        assertEquals("Endpoint", ConnectorsCopy.ENDPOINT_LABEL)
        assertEquals("Revoke all", ConnectorsCopy.REVOKE_ALL)
        assertEquals("No activity yet.", ConnectorsCopy.EMPTY_ACTIVITY)
        assertTrue(ConnectorsCopy.FOOTNOTE.contains("approval-gated"))
    }

    private fun grant(clientId: String) = ConnectorsGrantUi(
        clientId = clientId,
        displayName = clientId,
        summary = "paired full",
        statusLabel = "Paired",
        statusTone = ConnectorsTone.SUCCESS
    )
}
