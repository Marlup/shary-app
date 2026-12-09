package com.shary.app.ui.screens.settings.presentation

import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsActionLayout
import com.shary.app.ui.screens.settings.contract.SettingsActionsRowUi
import com.shary.app.ui.screens.settings.contract.SettingsChoiceGroup
import com.shary.app.ui.screens.settings.contract.SettingsChoiceRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteTone
import com.shary.app.ui.screens.settings.contract.SettingsSecretRowUi
import com.shary.app.ui.screens.settings.contract.SettingsSectionIds
import com.shary.app.ui.screens.settings.contract.SettingsSectionTone
import com.shary.app.ui.screens.settings.contract.SettingsToggle
import com.shary.app.ui.screens.settings.contract.SettingsToggleRowUi
import com.shary.app.viewmodels.configuration.AccountDeletionUiState
import com.shary.app.viewmodels.configuration.RecoveryRotationUiState
import com.shary.app.viewmodels.configuration.VaultTransferMode
import com.shary.app.viewmodels.configuration.VaultTransferUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsPresenterTest {

    @Test
    fun everySectionIsProjectedInProductionOrder() {
        val state = buildSettingsUiState(SettingsScreenInput())

        assertEquals(
            listOf(
                SettingsSectionIds.PREFERENCES,
                SettingsSectionIds.CONNECTORS,
                SettingsSectionIds.VAULT,
                SettingsSectionIds.RECOVERY,
                SettingsSectionIds.DANGER
            ),
            state.sections.map { it.id }
        )
        assertEquals("Settings", state.title)
        assertEquals("Privacy, cloud and local preferences", state.subtitle)
        assertEquals(SETTINGS_FOOTER_NOTE, state.footerNote)
        assertNull(state.labSlotAfterSectionId)
    }

    @Test
    fun debugBuildExposesTheVariantLabBelowPreferences() {
        val state = buildSettingsUiState(SettingsScreenInput(showVariantLab = true))

        assertEquals(SettingsSectionIds.PREFERENCES, state.labSlotAfterSectionId)
    }

    @Test
    fun accountEmailPrefersOwnerThenRememberedThenFallback() {
        val owner = buildSettingsUiState(
            SettingsScreenInput(
                settings = AppSettings(rememberedEmail = "remembered@shary.app"),
                ownerEmail = "owner@shary.app"
            )
        )
        val remembered = buildSettingsUiState(
            SettingsScreenInput(
                settings = AppSettings(rememberedEmail = "remembered@shary.app")
            )
        )
        val missing = buildSettingsUiState(SettingsScreenInput())

        assertEquals("owner@shary.app", owner.accountEmail)
        assertEquals("remembered@shary.app", remembered.accountEmail)
        assertEquals("No email available", missing.accountEmail)
    }

    @Test
    fun everyPersistedPreferenceIsProjectedWithItsCurrentValue() {
        val settings = AppSettings(
            rememberEmailAtLogin = false,
            rememberedEmail = "saved@shary.app",
            autoOpenCloudInboxOnStart = true,
            defaultCloudExpiryDays = 14,
            showFriendlySenderIdentity = false,
            requireBiometricForCloudInbox = true,
            compactListMode = true,
            wifiOnlyCloudSync = true,
            copyLongPressMillis = 900,
            clipboardAutoClearSeconds = 30
        )

        val preferences = preferences(buildSettingsUiState(SettingsScreenInput(settings = settings)))

        val toggles = preferences.filterIsInstance<SettingsToggleRowUi>()
        assertEquals(
            mapOf(
                SettingsToggle.RememberEmailAtLogin to false,
                SettingsToggle.AutoOpenCloudInboxOnStart to true,
                SettingsToggle.FriendlySenderLabels to false,
                SettingsToggle.BiometricCloudInbox to true,
                SettingsToggle.CompactListMode to true,
                SettingsToggle.WifiOnlyCloudSync to true
            ),
            toggles.associate { it.toggle to it.checked }
        )
        assertEquals(
            "saved@shary.app",
            toggles.single { it.toggle == SettingsToggle.RememberEmailAtLogin }.value
        )
        assertEquals(
            "",
            toggles.single { it.toggle == SettingsToggle.RememberEmailAtLogin }.subtitle
        )

        val expiry = preferences.single { it.id == "cloud_expiry" } as SettingsChoiceRowUi
        assertEquals(SettingsChoiceGroup.CloudExpiryDays, expiry.group)
        assertTrue(expiry.options.single { it.value == 14 }.selected)

        val copyLongPress = preferences.single { it.id == "copy_long_press" } as SettingsChoiceRowUi
        assertEquals(SettingsChoiceGroup.CopyLongPressMillis, copyLongPress.group)
        assertTrue(copyLongPress.options.single { it.value == 900 }.selected)
        assertEquals("Hold a card for 900ms to copy value or email", copyLongPress.subtitle)

        val clipboard = preferences.single { it.id == "clipboard_auto_clear" } as SettingsChoiceRowUi
        assertEquals(SettingsChoiceGroup.ClipboardAutoClearSeconds, clipboard.group)
        assertTrue(clipboard.options.single { it.value == 30 }.selected)
        assertEquals("Clear copied values after 30s", clipboard.subtitle)
        assertEquals(listOf("Off", "15s", "30s", "60s"), clipboard.options.map { it.label })
    }

    @Test
    fun togglesDispatchTheirToggleIdentity() {
        val preferences = preferences(buildSettingsUiState(SettingsScreenInput()))
        val toggle = preferences.first() as SettingsToggleRowUi

        assertEquals(SettingsToggle.RememberEmailAtLogin, toggle.toggle)
        assertEquals(true, toggle.checked)
    }

    @Test
    fun blankRecoverySecretShowsOnlyTheRevealAction() {
        val recovery = section(buildSettingsUiState(SettingsScreenInput()), SettingsSectionIds.RECOVERY)

        assertEquals(1, recovery.rows.size)
        val actions = recovery.rows.single() as SettingsActionsRowUi
        assertEquals(
            listOf(SettingsAction.RevealRecoverySecret to "Show recovery secret"),
            actions.actions.map { it.action to it.label }
        )
    }

    @Test
    fun revealedRecoverySecretShowsTheSecretCopyHideAndRotate() {
        val state = buildSettingsUiState(
            SettingsScreenInput(recoverySecret = "QUJDREVGR0g=")
        )
        val recovery = section(state, SettingsSectionIds.RECOVERY)

        assertEquals(
            "QUJDREVGR0g=",
            (recovery.rows.filterIsInstance<SettingsSecretRowUi>().single()).value
        )
        val rows = recovery.rows.filterIsInstance<SettingsActionsRowUi>()
        assertEquals(
            listOf(SettingsAction.CopyRecoverySecret, SettingsAction.HideRecoverySecret),
            rows.first().actions.map { it.action }
        )
        assertEquals(SettingsActionLayout.ROW, rows.first().layout)
        assertEquals(
            listOf(SettingsAction.BeginRecoveryRotation),
            rows.last().actions.map { it.action }
        )
    }

    @Test
    fun recoveryRotationMessageIsProjectedAsANote() {
        val state = buildSettingsUiState(
            SettingsScreenInput(
                recoveryRotation = RecoveryRotationUiState(
                    message = "Recovery secret rotated. Store the new secret now."
                )
            )
        )

        val note = section(state, SettingsSectionIds.RECOVERY)
            .rows.filterIsInstance<SettingsNoteRowUi>()
            .single()
        assertEquals("Recovery secret rotated. Store the new secret now.", note.text)
        assertEquals(SettingsNoteTone.MUTED, note.tone)
    }

    @Test
    fun vaultMessageIsAlwaysShownButErrorOnlyWhenNoModeIsActive() {
        val idle = buildSettingsUiState(
            SettingsScreenInput(
                transfer = VaultTransferUiState(
                    message = "Encrypted vault exported.",
                    error = "Could not write"
                )
            )
        )
        val idleNotes = section(idle, SettingsSectionIds.VAULT)
            .rows
            .filterIsInstance<SettingsNoteRowUi>()
        assertEquals(
            listOf("Encrypted vault exported.", "Could not write"),
            idleNotes.map { it.text }
        )
        assertEquals(SettingsNoteTone.ERROR, idleNotes.last().tone)

        val busy = buildSettingsUiState(
            SettingsScreenInput(
                transfer = VaultTransferUiState(
                    mode = VaultTransferMode.EXPORT,
                    error = "Passphrase too short"
                )
            )
        )
        val busyNotes = section(busy, SettingsSectionIds.VAULT)
            .rows
            .filterIsInstance<SettingsNoteRowUi>()
        assertEquals(emptyList<String>(), busyNotes.map { it.text })
    }

    @Test
    fun vaultActionsShareARowAndKeepTheirLabels() {
        val vault = section(buildSettingsUiState(SettingsScreenInput()), SettingsSectionIds.VAULT)
        val actions = vault.rows.single() as SettingsActionsRowUi

        assertEquals(SettingsActionLayout.ROW, actions.layout)
        assertEquals(
            listOf(
                SettingsAction.BeginExport to "Export vault",
                SettingsAction.BeginImport to "Import vault"
            ),
            actions.actions.map { it.action to it.label }
        )
    }

    @Test
    fun connectorsSectionOpensTheDedicatedTab() {
        val connectors = section(
            buildSettingsUiState(SettingsScreenInput()),
            SettingsSectionIds.CONNECTORS
        )
        val actions = connectors.rows.single() as SettingsActionsRowUi

        assertEquals(SettingsAction.OpenConnectors, actions.actions.single().action)
        assertEquals("Open Connect", actions.actions.single().label)
    }

    @Test
    fun dangerSectionIsIsolatedAndCarriesTheDestructiveAction() {
        val state = buildSettingsUiState(
            SettingsScreenInput(
                accountDeletion = AccountDeletionUiState(
                    message = "Cloud account erased.",
                    error = "Deletion failed."
                )
            )
        )
        val danger = section(state, SettingsSectionIds.DANGER)

        assertEquals(SettingsSectionTone.DANGER, danger.tone)
        val action = (danger.rows.first() as SettingsActionsRowUi).actions.single()
        assertEquals(SettingsAction.BeginAccountDeletion, action.action)
        assertTrue(action.destructive)
        val notes = danger.rows.filterIsInstance<SettingsNoteRowUi>()
        assertEquals(
            listOf("Cloud account erased.", "Deletion failed."),
            notes.map { it.text }
        )
        assertEquals(SettingsNoteTone.ERROR, notes.last().tone)
    }

    private fun preferences(state: com.shary.app.ui.screens.settings.contract.SettingsUiState) =
        section(state, SettingsSectionIds.PREFERENCES).rows

    private fun section(
        state: com.shary.app.ui.screens.settings.contract.SettingsUiState,
        id: String
    ): com.shary.app.ui.screens.settings.contract.SettingsSectionUi =
        state.sections.single { it.id == id }
}
