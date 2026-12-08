package com.shary.app.ui.screens.logup.contract

/**
 * Every interaction a create-account layout can dispatch.
 *
 * Actions describe intent only. The host resolves them against the real
 * `AuthenticationViewModel`, credential store, cryptography manager,
 * navigation, and Android context. Variants never see those types.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
sealed interface LogupAction {

    data class UpdateEmail(val value: String) : LogupAction

    data class UpdateUsername(val value: String) : LogupAction

    data class UpdatePassword(val value: String) : LogupAction

    data class UpdatePasswordConfirm(val value: String) : LogupAction

    /** Flip the passphrase visibility without changing its value. */
    data object TogglePasswordVisibility : LogupAction

    /** Flip the confirmation-passphrase visibility. */
    data object ToggleConfirmVisibility : LogupAction

    /** Run the existing sign-up validation and authentication call. */
    data object Submit : LogupAction

    /** Re-run the existing device credential unlock check. */
    data object RetryUnlock : LogupAction

    /** Leave the create-account flow and return to sign-in. */
    data object BackToLogin : LogupAction
}
