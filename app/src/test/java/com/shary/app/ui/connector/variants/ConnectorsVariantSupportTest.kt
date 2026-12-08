package com.shary.app.ui.connector.variants

import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsTone
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectorsVariantSupportTest {

    @Test
    fun everyToneHasAGlyphSoStatusIsNeverColourOnly() {
        assertEquals("✓", connectorsToneGlyph(ConnectorsTone.SUCCESS))
        assertEquals("i", connectorsToneGlyph(ConnectorsTone.INFO))
        assertEquals("!", connectorsToneGlyph(ConnectorsTone.WARNING))
        assertEquals("!", connectorsToneGlyph(ConnectorsTone.DANGER))
        assertEquals("•", connectorsToneGlyph(ConnectorsTone.NEUTRAL))
    }

    @Test
    fun monogramUsesTheFirstLettersAndFallsBackToAPlaceholder() {
        assertEquals("SD", connectorMonogram("Shary Desktop"))
        assertEquals("CL", connectorMonogram("Claude"))
        assertEquals("◇", connectorMonogram("   "))
    }

    @Test
    fun grantMetaSeparatesFactsAndDropsBlankParts() {
        assertEquals(
            "Last activity 2026-12-08 21:04 · Grant ...12345678",
            connectorGrantMeta("Last activity 2026-12-08 21:04", "Grant ...12345678")
        )
        assertEquals("Grant ...12345678", connectorGrantMeta(null, "Grant ...12345678"))
        assertEquals("", connectorGrantMeta(null, ""))
    }

    @Test
    fun grantBreakdownGroupsLabelsAndHandlesEmptyLists() {
        assertEquals("No active grants", connectorGrantBreakdown(emptyList()))
        assertEquals(
            "1 LOCKED · 2 PAIRED",
            connectorGrantBreakdown(
                listOf(
                    grant("Paired"),
                    grant("Paired"),
                    grant("Locked")
                )
            )
        )
    }

    private fun grant(statusLabel: String) = ConnectorsGrantUi(
        clientId = statusLabel,
        displayName = statusLabel,
        summary = statusLabel,
        statusLabel = statusLabel,
        statusTone = ConnectorsTone.SUCCESS
    )
}
