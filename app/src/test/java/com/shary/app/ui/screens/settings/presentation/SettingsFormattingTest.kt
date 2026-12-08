package com.shary.app.ui.screens.settings.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsFormattingTest {

    @Test
    fun accountEmailPrefersTheOwnerAddressAndTrimsIt() {
        assertEquals(
            "owner@shary.app",
            settingsAccountEmail("  owner@shary.app  ", "remembered@shary.app")
        )
    }

    @Test
    fun accountEmailFallsBackToTheRememberedAddress() {
        assertEquals(
            "remembered@shary.app",
            settingsAccountEmail("   ", "  remembered@shary.app  ")
        )
    }

    @Test
    fun accountEmailFallsBackToALabelWhenBothAreBlank() {
        assertEquals("No email available", settingsAccountEmail("", "   "))
    }

    @Test
    fun copyLongPressSubtitleNamesTheExactDelay() {
        assertEquals("Hold a card for 400ms to copy value or email", settingsCopyLongPressSubtitle(400))
        assertEquals("Hold a card for 600ms to copy value or email", settingsCopyLongPressSubtitle(600))
        assertEquals("Hold a card for 900ms to copy value or email", settingsCopyLongPressSubtitle(900))
    }

    @Test
    fun clipboardSubtitleExplainsOffAndTimedBehaviour() {
        assertEquals(
            "Sensitive copied values stay until replaced",
            settingsClipboardAutoClearSubtitle(0)
        )
        assertEquals(
            "Sensitive copied values stay until replaced",
            settingsClipboardAutoClearSubtitle(-5)
        )
        assertEquals("Clear copied values after 15s", settingsClipboardAutoClearSubtitle(15))
        assertEquals("Clear copied values after 30s", settingsClipboardAutoClearSubtitle(30))
        assertEquals("Clear copied values after 60s", settingsClipboardAutoClearSubtitle(60))
    }

    @Test
    fun footerNoteKeepsTheSupportedExpiryChoices() {
        assertEquals(
            "Cloud expiry defaults support 7 or 14 days. " +
                "Senders can still choose 14 days when needed.",
            SETTINGS_FOOTER_NOTE
        )
    }
}
