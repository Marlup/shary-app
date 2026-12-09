package com.shary.app.ui.screens.settings.presentation

import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsActionLayout
import com.shary.app.ui.screens.settings.contract.SettingsActionUi
import com.shary.app.ui.screens.settings.contract.SettingsChoiceGroup
import com.shary.app.ui.screens.settings.contract.SettingsChoiceOptionUi
import com.shary.app.ui.screens.settings.contract.SettingsChoiceRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteRowUi
import com.shary.app.ui.screens.settings.contract.SettingsNoteTone
import com.shary.app.ui.screens.settings.contract.SettingsSectionIds
import com.shary.app.ui.screens.settings.contract.SettingsSectionTone
import com.shary.app.ui.screens.settings.contract.SettingsSectionUi
import com.shary.app.ui.screens.settings.contract.SettingsSecretRowUi
import com.shary.app.ui.screens.settings.contract.SettingsToggle
import com.shary.app.ui.screens.settings.contract.SettingsToggleRowUi
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.screens.settings.contract.SettingsActionsRowUi
import com.shary.app.viewmodels.configuration.AccountDeletionUiState
import com.shary.app.viewmodels.configuration.RecoveryRotationUiState
import com.shary.app.viewmodels.configuration.VaultTransferUiState

/**
 * Host-layer input for the Settings screen.
 *
 * This type is presentation-internal and may hold domain/application state.
 * Variants only ever see the resulting [SettingsUiState].
 */
internal data class SettingsScreenInput(
    val settings: AppSettings = AppSettings(),
    val ownerEmail: String = "",
    val transfer: VaultTransferUiState = VaultTransferUiState(),
    val accountDeletion: AccountDeletionUiState = AccountDeletionUiState(),
    val recoverySecret: String = "",
    val recoveryRotation: RecoveryRotationUiState = RecoveryRotationUiState(),
    /** True only in debug builds. */
    val showVariantLab: Boolean = false
)

/**
 * Projects persisted preferences and transient host state into the neutral
 * Settings contract. Pure and unit-tested.
 */
internal fun buildSettingsUiState(input: SettingsScreenInput): SettingsUiState {
    val settings = input.settings
    val accountEmail = settingsAccountEmail(input.ownerEmail, settings.rememberedEmail)

    val connectors = SettingsSectionUi(
        id = SettingsSectionIds.CONNECTORS,
        title = "Assistant Connectors",
        description = "Manage MCP capability, agent approvals and vault grants from the " +
            "dedicated Connect tab.",
        rows = listOf(
            SettingsActionsRowUi(
                id = "connectors_actions",
                actions = listOf(
                    SettingsActionUi(
                        action = SettingsAction.OpenConnectors,
                        label = "Open Connect"
                    )
                )
            )
        )
    )

    val vault = SettingsSectionUi(
        id = SettingsSectionIds.VAULT,
        title = "Vault backup",
        description = "Export or import an encrypted copy of fields, contacts, requests, " +
            "tags, and safe preferences. Shary cannot recover the passphrase.",
        rows = buildList {
            add(
                SettingsActionsRowUi(
                    id = "vault_actions",
                    actions = listOf(
                        SettingsActionUi(SettingsAction.BeginExport, "Export vault"),
                        SettingsActionUi(SettingsAction.BeginImport, "Import vault")
                    ),
                    layout = SettingsActionLayout.ROW
                )
            )
            input.transfer.message?.let { message ->
                add(SettingsNoteRowUi(id = "vault_message", text = message))
            }
            if (input.transfer.mode == null) {
                input.transfer.error?.let { error ->
                    add(
                        SettingsNoteRowUi(
                            id = "vault_error",
                            text = error,
                            tone = SettingsNoteTone.ERROR
                        )
                    )
                }
            }
        }
    )

    val recovery = SettingsSectionUi(
        id = SettingsSectionIds.RECOVERY,
        title = "Recovery secret",
        description = "A 32-byte secret can authorize cloud identity rotation if you lose " +
            "your device. It does not decrypt your vault. Store it in a password manager. " +
            "Accounts created before this feature may not have one.",
        rows = buildList {
            if (input.recoverySecret.isBlank()) {
                add(
                    SettingsActionsRowUi(
                        id = "recovery_show",
                        actions = listOf(
                            SettingsActionUi(
                                SettingsAction.RevealRecoverySecret,
                                "Show recovery secret"
                            )
                        )
                    )
                )
            } else {
                add(SettingsSecretRowUi(id = "recovery_secret", value = input.recoverySecret))
                add(
                    SettingsActionsRowUi(
                        id = "recovery_copy_hide",
                        actions = listOf(
                            SettingsActionUi(SettingsAction.CopyRecoverySecret, "Copy"),
                            SettingsActionUi(SettingsAction.HideRecoverySecret, "Hide")
                        ),
                        layout = SettingsActionLayout.ROW
                    )
                )
                add(
                    SettingsActionsRowUi(
                        id = "recovery_rotate",
                        actions = listOf(
                            SettingsActionUi(
                                SettingsAction.BeginRecoveryRotation,
                                "Rotate recovery secret"
                            )
                        )
                    )
                )
            }
            input.recoveryRotation.message?.let { message ->
                add(SettingsNoteRowUi(id = "recovery_message", text = message))
            }
        }
    )

    val danger = SettingsSectionUi(
        id = SettingsSectionIds.DANGER,
        title = "Delete cloud account",
        description = "Erase the cloud identity, relay data, MCP grants, and Firebase " +
            "sign-in. Export your vault first. The local vault stays on this device but " +
            "becomes inaccessible after sign-out.",
        tone = SettingsSectionTone.DANGER,
        rows = buildList {
            add(
                SettingsActionsRowUi(
                    id = "danger_actions",
                    actions = listOf(
                        SettingsActionUi(
                            action = SettingsAction.BeginAccountDeletion,
                            label = "Delete cloud account",
                            destructive = true
                        )
                    )
                )
            )
            input.accountDeletion.message?.let { message ->
                add(SettingsNoteRowUi(id = "danger_message", text = message))
            }
            input.accountDeletion.error?.let { error ->
                add(
                    SettingsNoteRowUi(
                        id = "danger_error",
                        text = error,
                        tone = SettingsNoteTone.ERROR
                    )
                )
            }
        }
    )

    val preferences = SettingsSectionUi(
        id = SettingsSectionIds.PREFERENCES,
        title = "Preferences",
        rows = listOf(
            SettingsToggleRowUi(
                id = "remember_email",
                title = "Remember email at login",
                subtitle = "",
                checked = settings.rememberEmailAtLogin,
                toggle = SettingsToggle.RememberEmailAtLogin,
                value = accountEmail
            ),
            SettingsToggleRowUi(
                id = "auto_open_cloud_inbox",
                title = "Auto-open cloud inbox on start",
                subtitle = "Open pending cloud items when Fields screen starts",
                checked = settings.autoOpenCloudInboxOnStart,
                toggle = SettingsToggle.AutoOpenCloudInboxOnStart
            ),
            SettingsChoiceRowUi(
                id = "cloud_expiry",
                title = "Default cloud expiry",
                subtitle = "Sender-side default retention",
                group = SettingsChoiceGroup.CloudExpiryDays,
                options = listOf(
                    SettingsChoiceOptionUi(
                        value = 7,
                        label = "7d",
                        selected = settings.defaultCloudExpiryDays == 7
                    ),
                    SettingsChoiceOptionUi(
                        value = 14,
                        label = "14d",
                        selected = settings.defaultCloudExpiryDays == 14
                    )
                )
            ),
            SettingsToggleRowUi(
                id = "friendly_sender",
                title = "Friendly sender labels",
                subtitle = "Show known sender name or email instead of hash",
                checked = settings.showFriendlySenderIdentity,
                toggle = SettingsToggle.FriendlySenderLabels
            ),
            SettingsToggleRowUi(
                id = "biometric_inbox",
                title = "Require biometric for cloud inbox",
                subtitle = "Require biometric or device PIN before viewing cloud inbox",
                checked = settings.requireBiometricForCloudInbox,
                toggle = SettingsToggle.BiometricCloudInbox
            ),
            SettingsToggleRowUi(
                id = "compact_list",
                title = "Compact list mode",
                subtitle = "Reduce vertical spacing in fields, contacts and requests lists",
                checked = settings.compactListMode,
                toggle = SettingsToggle.CompactListMode
            ),
            SettingsToggleRowUi(
                id = "wifi_only",
                title = "Wi-Fi only cloud sync",
                subtitle = "Block cloud send and download actions outside Wi-Fi",
                checked = settings.wifiOnlyCloudSync,
                toggle = SettingsToggle.WifiOnlyCloudSync
            ),
            SettingsChoiceRowUi(
                id = "copy_long_press",
                title = "Copy long-press time",
                subtitle = settingsCopyLongPressSubtitle(settings.copyLongPressMillis),
                group = SettingsChoiceGroup.CopyLongPressMillis,
                options = listOf(400, 600, 900).map { millis ->
                    SettingsChoiceOptionUi(
                        value = millis,
                        label = "${millis}ms",
                        selected = settings.copyLongPressMillis == millis
                    )
                }
            ),
            SettingsChoiceRowUi(
                id = "clipboard_auto_clear",
                title = "Clipboard auto-clear",
                subtitle = settingsClipboardAutoClearSubtitle(
                    settings.clipboardAutoClearSeconds
                ),
                group = SettingsChoiceGroup.ClipboardAutoClearSeconds,
                options = listOf(0, 15, 30, 60).map { seconds ->
                    SettingsChoiceOptionUi(
                        value = seconds,
                        label = if (seconds == 0) "Off" else "${seconds}s",
                        selected = settings.clipboardAutoClearSeconds == seconds
                    )
                }
            )
        )
    )

    return SettingsUiState(
        title = "Settings",
        subtitle = "Privacy, cloud and local preferences",
        accountEmail = accountEmail,
        sections = listOf(preferences, connectors, vault, recovery, danger),
        footerNote = SETTINGS_FOOTER_NOTE,
        labSlotAfterSectionId = if (input.showVariantLab) {
            SettingsSectionIds.PREFERENCES
        } else {
            null
        }
    )
}
