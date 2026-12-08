package com.shary.app.ui.connector.presentation

import com.shary.app.ui.connector.contract.ConnectorsCopy
import com.shary.app.ui.connector.contract.ConnectorsTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectorsPolicyProjectionTest {

    @Test
    fun policyRowsStateTheEnforcedModel() {
        val rows = ConnectorsPolicyProjection.rows()

        assertEquals(
            listOf("Sensitive fields", "Write access", "Local authentication"),
            rows.map { it.key }
        )
        assertEquals(
            listOf("Blocked", "Policy-gated", "Required to approve"),
            rows.map { it.value }
        )
        assertEquals(
            listOf(ConnectorsTone.SUCCESS, ConnectorsTone.WARNING, ConnectorsTone.INFO),
            rows.map { it.tone }
        )
        assertTrue(rows.all { it.detail.isNotBlank() })
    }

    @Test
    fun policyCopyDoesNotOverclaimTransportSecurity() {
        val text = (
            ConnectorsPolicyProjection.rows().joinToString(" ") { "${it.key} ${it.value} ${it.detail}" } +
                " " + ConnectorsCopy.FOOTNOTE
            ).lowercase()

        // The screen may promise approval gating and per-field sharing, but it
        // must never claim encryption, anonymity, or zero-knowledge delivery.
        assertTrue(!text.contains("encrypt"))
        assertTrue(!text.contains("anonymous"))
        assertTrue(!text.contains("zero-knowledge"))
        assertTrue(text.contains("approval"))
    }
}
