package com.shary.app.ui.screens.login.contract

/**
 * Every interaction a sign-in layout can dispatch.
 *
 * Actions describe intent only. The host resolves them against the real
 * `AuthenticationViewModel`, navigation, and Android context. Variants never
 * see ViewModels, security services, Hilt, or the Android context.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
sealed interface LoginAction {

    data class UpdateEmail(val value: String) : LoginAction

    data class UpdatePassword(val value: String) : LoginAction

    /** Flip the passphrase visibility without changing its value. */
    data object TogglePasswordVisibility : LoginAction

    /** Run the existing sign-in validation and authentication call. */
    data object Submit : LoginAction

    /** Navigate to the existing sign-up route. */
    data object OpenSignup : LoginAction
}
