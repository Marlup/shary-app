package com.shary.app.ui.connector.variants

import com.shary.app.ui.connector.contract.ConnectorsGrantUi
import com.shary.app.ui.connector.contract.ConnectorsTone

/**
 * Pure display helpers shared by the Connectors variants.
 *
 * Variants may not depend on each other and must not import `presentation`, so
 * the tiny pieces of presentation math they all need live here. Everything is
 * pure Kotlin and unit-tested.
 */

/**
 * Text glyph paired with a tone so grant, policy, and audit status is never
 * conveyed by colour alone. Layouts render it next to the status label.
 */
fun connectorsToneGlyph(tone: ConnectorsTone): String = when (tone) {
    ConnectorsTone.SUCCESS -> "✓"
    ConnectorsTone.INFO -> "i"
    ConnectorsTone.WARNING -> "!"
    ConnectorsTone.DANGER -> "!"
    ConnectorsTone.NEUTRAL -> "•"
}

/** One or two letter monogram for a connector glyph badge. */
fun connectorMonogram(displayName: String): String {
    val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "◇"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

/** `Last activity 2026-… · Grant ...12345678` for variant meta lines. */
fun connectorGrantMeta(lastActivityLabel: String?, grantSuffix: String): String =
    listOf(lastActivityLabel.orEmpty(), grantSuffix)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

/** `1 PAIRED · 1 EXPIRED`-style summary of the grant states. */
fun connectorGrantBreakdown(grants: List<ConnectorsGrantUi>): String {
    if (grants.isEmpty()) return "No active grants"
    val grouped = grants.groupingBy { it.statusLabel }.eachCount()
    return grouped.entries
        .sortedBy { it.key }
        .joinToString(" · ") { (label, count) -> "$count ${label.uppercase()}" }
}
