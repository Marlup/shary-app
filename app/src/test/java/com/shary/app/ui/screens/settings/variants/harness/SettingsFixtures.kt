package com.shary.app.ui.screens.settings.variants.harness

import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.settings.presentation.SettingsScreenInput
import com.shary.app.ui.screens.settings.presentation.buildSettingsUiState

/** One named Settings frame used by the screenshot and semantics tests. */
internal data class SettingsVariantStateFixture(
    val id: String,
    val description: String,
    val renderState: SettingsVariantRenderState
)

/**
 * Deterministic Settings fixtures.
 *
 * The states are produced by the pure presenter from a fixed [AppSettings]
 * snapshot, so every row, label, and selection matches production wording
 * without duplicating it in the harness. No value is clock- or device-derived;
 * the owner email is literal.
 */
internal object SettingsFixtures {

    const val OWNER_EMAIL = "ada@example.com"

    private val defaultSettings = AppSettings(
        rememberEmailAtLogin = true,
        autoOpenCloudInboxOnStart = false,
        defaultCloudExpiryDays = 7,
        showFriendlySenderIdentity = true,
        requireBiometricForCloudInbox = false,
        compactListMode = false,
        wifiOnlyCloudSync = false,
        copyLongPressMillis = 600,
        clipboardAutoClearSeconds = 0
    )

    private fun state(
        settings: AppSettings = defaultSettings,
        recoverySecret: String = ""
    ) = buildSettingsUiState(
        SettingsScreenInput(
            settings = settings,
            ownerEmail = OWNER_EMAIL,
            recoverySecret = recoverySecret,
            showVariantLab = false
        )
    )

    /** Full settings screen in the production light theme. */
    val light = SettingsVariantStateFixture(
        id = "light",
        description = "Every section with default preferences in the light scheme",
        renderState = SettingsVariantRenderState(
            ui = state(),
            theme = SettingsSurfaceTheme.LIGHT
        )
    )

    /** Same screen rendered through a dark Material colour scheme. */
    val dark = SettingsVariantStateFixture(
        id = "dark-scheme",
        description = "Same state rendered through a dark Material colour scheme",
        renderState = SettingsVariantRenderState(
            ui = state(),
            theme = SettingsSurfaceTheme.DARK
        )
    )

    /** Recovery secret revealed, which swaps the reveal action for copy/hide/rotate. */
    val recoveryRevealed = SettingsVariantStateFixture(
        id = "recovery-revealed",
        description = "Recovery secret revealed with copy, hide, and rotate actions",
        renderState = SettingsVariantRenderState(
            ui = state(
                settings = defaultSettings.copy(rememberEmailAtLogin = false),
                recoverySecret = "shary-recovery-3f9a1c7e5b2d4a60"
            ),
            theme = SettingsSurfaceTheme.LIGHT
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<SettingsVariantStateFixture> = listOf(
        light,
        dark,
        recoveryRevealed
    )

    /** Render state used by semantics tests; the theme does not change actions. */
    val semanticsState: SettingsVariantRenderState = light.renderState
}
