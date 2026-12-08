package com.shary.app.ui.screens.settings.presentation

/**
 * Pure formatting helpers for the Settings screen.
 *
 * The presenter uses these to keep a single source of truth for wording that
 * every layout renders identically. They are unit-tested separately because
 * they carry user-visible text and fallback rules.
 */

/** Label shown next to "Remember email at login". */
internal fun settingsAccountEmail(ownerEmail: String, rememberedEmail: String): String {
    val owner = ownerEmail.trim()
    if (owner.isNotBlank()) return owner
    val remembered = rememberedEmail.trim()
    if (remembered.isNotBlank()) return remembered
    return "No email available"
}

/** Subtitle for the copy long-press preference. */
internal fun settingsCopyLongPressSubtitle(millis: Int): String =
    "Hold a card for ${millis}ms to copy value or email"

/** Subtitle for the clipboard auto-clear preference. */
internal fun settingsClipboardAutoClearSubtitle(seconds: Int): String =
    if (seconds <= 0) {
        "Sensitive copied values stay until replaced"
    } else {
        "Clear copied values after ${seconds}s"
    }

/** Footer note about the allowed cloud-expiry choices. */
internal const val SETTINGS_FOOTER_NOTE: String =
    "Cloud expiry defaults support 7 or 14 days. Senders can still choose 14 days when needed."
