package com.shary.app.ui.screens.user.variants

import com.shary.app.core.designsystem.TagVisual
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactTagUi
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import com.shary.app.ui.screens.user.contract.ContactsUiState

/**
 * Shared, design-neutral helpers for the Contacts variant layouts. Keep this
 * file free of ViewModels, domain models, and feature state.
 */

/** Raw neutral projection: blank names and missing colours stay as supplied. */
internal fun ContactTagUi?.toVariantTagVisual(): TagVisual =
    TagVisual(name = this?.name.orEmpty(), colorArgb = this?.colorArgb)

/** Number of tag filters beyond the implicit "All" entry. */
internal fun ContactsUiState.tagFilterCount(): Int =
    filters.count { it != CONTACTS_FILTER_ALL }

/**
 * Tag colour for a filter entry, taken from the first visible row that owns the
 * same tag name. Returns the stored ARGB so layouts resolve their own fallback.
 */
internal fun ContactsUiState.tagColorArgbFor(filter: String): Int? {
    if (filter == CONTACTS_FILTER_ALL) return null
    return rows
        .firstOrNull { row -> row.tag?.name?.let { it.equals(filter, ignoreCase = true) } == true }
        ?.tag
        ?.colorArgb
}

/**
 * Baseline parity for the secondary dock actions: Edit and Duplicate are only
 * offered when the send CTA is not a field picker and exactly one contact is
 * selected.
 */
internal fun ContactsUiState.showContactSecondaryActions(): Boolean {
    val cta = sendCta ?: return false
    return cta.destination != ContactsSendDestination.FIELDS && hasSingleSelection
}

/** Two-letter monogram; falls back to the email local part, then "?". */
internal fun contactMonogram(name: String, email: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> email.trim().take(1).uppercase().ifBlank { "?" }
    }
}

/** Sort direction glyph for the currently selected sort option. */
internal fun ContactsUiState.sortArrow(): String {
    val selected = sort.options.firstOrNull { it.isSelected } ?: return ""
    return if (selected.ascending) "↑" else "↓"
}
