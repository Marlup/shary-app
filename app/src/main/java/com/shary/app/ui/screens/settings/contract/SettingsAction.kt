package com.shary.app.ui.screens.settings.contract

/**
 * Every interaction a settings layout can dispatch.
 *
 * Actions describe intent only. The host resolves them against the real
 * ViewModels, clipboard, document launchers, and navigation. Variants never see
 * ViewModels, repositories, Hilt, or Android APIs.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
sealed interface SettingsAction {

    /** Leave Settings and return to the previous route. */
    data object Back : SettingsAction

    /** Open the dedicated Connect tab. */
    data object OpenConnectors : SettingsAction

    /** Open the export passphrase dialog. */
    data object BeginExport : SettingsAction

    /** Open the import passphrase dialog. */
    data object BeginImport : SettingsAction

    /** Reveal the recovery secret. */
    data object RevealRecoverySecret : SettingsAction

    /** Hide the recovery secret again. */
    data object HideRecoverySecret : SettingsAction

    /** Copy the currently revealed recovery secret. */
    data object CopyRecoverySecret : SettingsAction

    /** Open the recovery-secret rotation dialog. */
    data object BeginRecoveryRotation : SettingsAction

    /** Open the delete-cloud-account confirmation dialog. */
    data object BeginAccountDeletion : SettingsAction

    /** Flip a boolean preference. */
    data class SetToggle(
        val toggle: SettingsToggle,
        val enabled: Boolean
    ) : SettingsAction

    /** Pick one option in a choice group. */
    data class SelectChoice(
        val group: SettingsChoiceGroup,
        val value: Int
    ) : SettingsAction
}

/** Boolean preferences rendered as switches. */
enum class SettingsToggle {
    RememberEmailAtLogin,
    AutoOpenCloudInboxOnStart,
    FriendlySenderLabels,
    BiometricCloudInbox,
    CompactListMode,
    WifiOnlyCloudSync
}

/** Enumerated preferences rendered as a row of chips. */
enum class SettingsChoiceGroup {
    CloudExpiryDays,
    CopyLongPressMillis,
    ClipboardAutoClearSeconds
}

/** One selectable chip. */
data class SettingsChoiceOptionUi(
    val value: Int,
    val label: String,
    val selected: Boolean
)

/** One button. */
data class SettingsActionUi(
    val action: SettingsAction,
    val label: String,
    val destructive: Boolean = false,
    val enabled: Boolean = true
)

enum class SettingsActionLayout {
    /** Buttons share a row, each with equal weight. */
    ROW,

    /** Buttons stack vertically at full width. */
    STACK
}
