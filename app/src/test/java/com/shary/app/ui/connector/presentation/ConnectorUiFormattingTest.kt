package com.shary.app.ui.connector.presentation

import com.shary.app.core.domain.types.enums.ConnectorAuditDecision
import com.shary.app.core.domain.types.enums.ConnectorClientStatus
import com.shary.app.ui.connector.contract.ConnectorsTone
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConnectorUiFormattingTest {

    private val utc = ZoneId.of("UTC")
    private val locale = Locale.US

    @Test
    fun statusLabelsKeepTheirModelMeaning() {
        assertEquals("Paired", connectorStatusLabel(ConnectorClientStatus.PAIRED_FULL))
        assertEquals("Paired · limited", connectorStatusLabel(ConnectorClientStatus.PAIRED_LIMITED))
        assertEquals("Locked", connectorStatusLabel(ConnectorClientStatus.LOCKED))
        assertEquals("Revoked", connectorStatusLabel(ConnectorClientStatus.REVOKED))

        assertEquals(ConnectorsTone.SUCCESS, connectorStatusTone(ConnectorClientStatus.PAIRED_FULL))
        assertEquals(ConnectorsTone.INFO, connectorStatusTone(ConnectorClientStatus.PAIRED_LIMITED))
        assertEquals(ConnectorsTone.WARNING, connectorStatusTone(ConnectorClientStatus.LOCKED))
        assertEquals(ConnectorsTone.NEUTRAL, connectorStatusTone(ConnectorClientStatus.REVOKED))
    }

    @Test
    fun legacyStatusTextMatchesThePreVariantSummary() {
        assertEquals("paired full", connectorStatusText(ConnectorClientStatus.PAIRED_FULL))
        assertEquals("paired limited", connectorStatusText(ConnectorClientStatus.PAIRED_LIMITED))
    }

    @Test
    fun grantSuffixUsesTheLastEightCharactersAndSkipsBlankIds() {
        assertEquals("Grant ...12345678", connectorGrantSuffix("grant_12345678"))
        assertEquals("", connectorGrantSuffix(""))
        assertEquals("", connectorGrantSuffix("   "))
    }

    @Test
    fun baselineGrantSummaryKeepsTheExactLegacyFormat() {
        assertEquals(
            "paired full • Grant ...12345678 • Last activity 2023-11-14 22:13",
            connectorGrantSummary(
                status = ConnectorClientStatus.PAIRED_FULL,
                grantId = "grant_12345678",
                lastActivityAt = 1_700_000_000L,
                zoneId = utc,
                locale = locale
            )
        )
        assertEquals(
            "locked",
            connectorGrantSummary(
                status = ConnectorClientStatus.LOCKED,
                grantId = "",
                lastActivityAt = null,
                zoneId = utc,
                locale = locale
            )
        )
    }

    @Test
    fun grantUiCarriesBadgeFactsNextToTheLegacySummary() {
        val grant = connectorGrantUi(
            clientId = "client_1",
            displayName = "Shary Desktop",
            status = ConnectorClientStatus.PAIRED_LIMITED,
            grantId = "grant_abcdefgh",
            lastActivityAt = 1_700_000_000L,
            zoneId = utc,
            locale = locale
        )

        assertEquals("client_1", grant.clientId)
        assertEquals("Shary Desktop", grant.displayName)
        assertEquals("Paired · limited", grant.statusLabel)
        assertEquals(ConnectorsTone.INFO, grant.statusTone)
        assertEquals("Grant ...abcdefgh", grant.grantSuffix)
        assertEquals("Last activity 2023-11-14 22:13", grant.lastActivityLabel)
        assertEquals(
            "paired limited • Grant ...abcdefgh • Last activity 2023-11-14 22:13",
            grant.summary
        )
    }

    @Test
    fun lastActivityLabelIsNullWithoutActivity() {
        assertNull(connectorLastActivityLabel(null))
    }

    @Test
    fun activityLabelMatchesThePreVariantStringAndDecisionTone() {
        val entry = connectorActivityUi(
            operation = "shary.fields.list",
            decision = ConnectorAuditDecision.ALLOWED,
            timestamp = 1_700_000_000L,
            zoneId = utc,
            locale = locale
        )

        assertEquals("shary.fields.list • allowed", entry.label)
        assertEquals("allowed", entry.decisionLabel)
        assertEquals(ConnectorsTone.SUCCESS, entry.decisionTone)
        assertEquals("2023-11-14 22:13", entry.timeLabel)

        assertEquals(
            ConnectorsTone.WARNING,
            connectorDecisionTone(ConnectorAuditDecision.DENIED)
        )
        assertEquals(
            ConnectorsTone.DANGER,
            connectorDecisionTone(ConnectorAuditDecision.ERROR)
        )
    }

    @Test
    fun timestampFormattingFallsBackToRawSecondsOutsideTheInstantRange() {
        assertEquals(
            "2023-11-14 22:13",
            formatConnectorEpochSeconds(1_700_000_000L, utc, locale)
        )
        assertEquals(
            Long.MIN_VALUE.toString(),
            formatConnectorEpochSeconds(Long.MIN_VALUE, utc, locale)
        )
    }
}
