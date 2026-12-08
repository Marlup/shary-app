package com.shary.app.ui.screens.request.variants

import com.shary.app.core.designsystem.SharyStatusTone
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsSectionTab
import com.shary.app.ui.screens.request.contract.RequestsStatusTone

/**
 * Shared, design-neutral helpers for the Requests variant layouts.
 *
 * Keep this file free of ViewModels, domain models, Hilt, and feature state.
 * Variants own their palette; only the contract-to-design-system mapping lives
 * here so the three layouts cannot drift on tone or copy semantics.
 */
internal fun RequestsStatusTone.toSharyStatusTone(): SharyStatusTone = when (this) {
    RequestsStatusTone.RECEIVED -> SharyStatusTone.Info
    RequestsStatusTone.PENDING -> SharyStatusTone.Warning
    RequestsStatusTone.SENT -> SharyStatusTone.Success
    RequestsStatusTone.PARTIAL -> SharyStatusTone.Warning
    RequestsStatusTone.FAILED -> SharyStatusTone.Danger
}

internal fun RequestsListMode.titleLabel(): String = when (this) {
    RequestsListMode.RECEIVED -> "Received"
    RequestsListMode.SENT -> "Sent"
}

internal fun fieldCountLabel(count: Int): String =
    if (count == 1) "1 field requested" else "$count fields requested"

internal fun compactFieldCountLabel(count: Int): String =
    if (count == 1) "1 FIELD" else "$count FIELDS"

/** "Received (2)" with the count only when there is something to count. */
internal fun receivedModeLabel(receivedCount: Int, mode: RequestsListMode): String {
    val base = when (mode) {
        RequestsListMode.RECEIVED -> "Received"
        RequestsListMode.SENT -> "Sent"
    }
    return if (mode == RequestsListMode.RECEIVED && receivedCount > 0) {
        "$base ($receivedCount)"
    } else {
        base
    }
}

internal fun RequestsSectionTab.navigationLabel(): String = when (this) {
    RequestsSectionTab.FIELDS -> "Fields"
    RequestsSectionTab.CONNECT -> "Connect"
    RequestsSectionTab.CONTACTS -> "Contacts"
    RequestsSectionTab.REQUESTS -> "Requests"
}

/**
 * Two-letter monogram for a sender label. Falls back to "?" so the avatar is
 * never an empty coloured circle that only carries meaning by colour.
 */
internal fun senderInitials(senderName: String): String {
    val words = senderName
        .trim()
        .split(' ', '.', '-', '_')
        .filter { it.isNotBlank() }
    if (words.isEmpty()) return "?"
    return words
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
}
