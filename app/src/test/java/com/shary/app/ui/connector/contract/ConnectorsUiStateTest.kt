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
        assertEquals("MCP capability disabled", state.statusLine)
        assertEquals(0, state.grantCount)
        assertEquals(0, state.activityCount)
        assertFalse(state.hasGrants)
        assertEquals("Active vault grants: 0", state.grantsHeadline)
        assertEquals("Recent MCP activity: 0", state.activityHeadline)
        assertEquals(
            "Pending owner approvals: 0 | Grants near renewal: 0",
            state.approvalSummary
        )
        assertEquals(ConnectorsCopy.DISABLED_EXPLANATION, state.capabilityExplanation)
    }

    @Test
    fun enabledStateUsesTheActiveGrantCount() {
        val state = ConnectorsUiState(
            mcpEnabled = true,
            grants = listOf(grant("a"), grant("b"))
        )

        assertEquals("2 active grant(s)", state.statusLine)
        assertTrue(state.hasGrants)
        assertEquals(ConnectorsCopy.ENABLED_EXPLANATION, state.capabilityExplanation)
    }

    @Test
    fun copyKeepsThePreVariantWording() {
        assertEquals("Enable MCP capability", ConnectorsCopy.CAPABILITY_TITLE)
        assertEquals("Public MCP endpoint", ConnectorsCopy.ENDPOINT_LABEL)
        assertEquals("Revoke all", ConnectorsCopy.REVOKE_ALL)
        assertEquals("No MCP activity yet.", ConnectorsCopy.EMPTY_ACTIVITY)
        assertTrue(ConnectorsCopy.FOOTNOTE.contains("approval-gated"))
        assertTrue(ConnectorsCopy.FOOTNOTE.contains("final 7 days"))
    }

    private fun grant(clientId: String) = ConnectorsGrantUi(
        clientId = clientId,
        displayName = clientId,
        summary = "paired full",
        statusLabel = "Paired",
        statusTone = ConnectorsTone.SUCCESS
    )
}
