package com.shary.app.ui.connector.presentation

import com.shary.app.core.domain.types.enums.ConnectorAuditDecision
import com.shary.app.core.domain.types.enums.ConnectorClientStatus
import com.shary.app.ui.connector.contract.ConnectorsActivityUi
import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsTone
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pure projection from connector domain values to variant display strings.
 *
 * The baseline screen built these strings inline; hoisting them here keeps all
 * four layouts identical and lets the formatting be unit-tested without Compose
 * or Android. The zone/locale parameters default to the device values and exist
 * so tests can pin them.
 */

/** Legacy status text: `PAIRED_FULL` -> `paired full`. */
fun connectorStatusText(status: ConnectorClientStatus): String =
    status.name.lowercase().replace('_', ' ')

/** Human badge label; the value is always shown next to the tone. */
fun connectorStatusLabel(status: ConnectorClientStatus): String = when (status) {
    ConnectorClientStatus.PAIRED_FULL -> "Paired"
    ConnectorClientStatus.PAIRED_LIMITED -> "Paired · limited"
    ConnectorClientStatus.LOCKED -> "Locked"
    ConnectorClientStatus.REVOKED -> "Revoked"
}

fun connectorStatusTone(status: ConnectorClientStatus): ConnectorsTone = when (status) {
    ConnectorClientStatus.PAIRED_FULL -> ConnectorsTone.SUCCESS
    ConnectorClientStatus.PAIRED_LIMITED -> ConnectorsTone.INFO
    ConnectorClientStatus.LOCKED -> ConnectorsTone.WARNING
    ConnectorClientStatus.REVOKED -> ConnectorsTone.NEUTRAL
}

fun connectorDecisionTone(decision: ConnectorAuditDecision): ConnectorsTone = when (decision) {
    ConnectorAuditDecision.ALLOWED -> ConnectorsTone.SUCCESS
    ConnectorAuditDecision.DENIED -> ConnectorsTone.WARNING
    ConnectorAuditDecision.ERROR -> ConnectorsTone.DANGER
}

/** `grant_12345678` -> `Grant ...12345678`; blank grant ids produce no suffix. */
fun connectorGrantSuffix(grantId: String): String =
    if (grantId.isBlank()) "" else "Grant ...${grantId.takeLast(8)}"

fun connectorLastActivityLabel(
    lastActivityAt: Long?,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): String? = lastActivityAt?.let {
    "Last activity ${formatConnectorEpochSeconds(it, zoneId, locale)}"
}

/**
 * The exact pre-variant one-line grant description, keeping the baseline layout
 * byte-for-byte identical.
 */
fun connectorGrantSummary(
    status: ConnectorClientStatus,
    grantId: String,
    lastActivityAt: Long?,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): String = listOf(
    connectorStatusText(status),
    connectorGrantSuffix(grantId),
    connectorLastActivityLabel(lastActivityAt, zoneId, locale).orEmpty()
).filter { it.isNotBlank() }.joinToString(" • ")

fun connectorGrantUi(
    clientId: String,
    displayName: String,
    status: ConnectorClientStatus,
    grantId: String,
    lastActivityAt: Long?,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): ConnectorsGrantUi = ConnectorsGrantUi(
    clientId = clientId,
    displayName = displayName,
    summary = connectorGrantSummary(status, grantId, lastActivityAt, zoneId, locale),
    statusLabel = connectorStatusLabel(status),
    statusTone = connectorStatusTone(status),
    grantSuffix = connectorGrantSuffix(grantId),
    lastActivityLabel = connectorLastActivityLabel(lastActivityAt, zoneId, locale)
)

/** Legacy audit label: `shary.fields.list • allowed`. */
fun connectorActivityLabel(
    operation: String,
    decision: ConnectorAuditDecision
): String = "$operation • ${decision.name.lowercase()}"

fun connectorActivityUi(
    operation: String,
    decision: ConnectorAuditDecision,
    timestamp: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): ConnectorsActivityUi = ConnectorsActivityUi(
    operation = operation,
    decisionLabel = decision.name.lowercase(),
    decisionTone = connectorDecisionTone(decision),
    timeLabel = formatConnectorEpochSeconds(timestamp, zoneId, locale),
    label = connectorActivityLabel(operation, decision)
)

/** `yyyy-MM-dd HH:mm` in the device zone, falling back to raw epoch seconds. */
fun formatConnectorEpochSeconds(
    epochSeconds: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): String = runCatching {
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", locale)
        .withZone(zoneId)
        .format(Instant.ofEpochSecond(epochSeconds))
}.getOrDefault(epochSeconds.toString())
