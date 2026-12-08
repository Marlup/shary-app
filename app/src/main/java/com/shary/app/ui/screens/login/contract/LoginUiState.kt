package com.shary.app.ui.screens.login.contract

/**
 * Variant-facing state for the Sign-in screen.
 *
 * The host projects the existing `AuthenticationViewModel` form state into this
 * immutable, display-ready shape. Layouts read the credentials, enablement, and
 * labels; they never touch the ViewModel, security services, or Hilt.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    /**
     * Whether the passphrase is shown in clear text.
     *
     * The baseline layout keeps the original component-local toggle; the other
     * layouts drive their field from this host-owned value so the secure
     * transformation always stays under host control.
     */
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    /** False while a sign-in request is in flight. */
    val fieldsEnabled: Boolean = true,
    /** "Sign in" or "Checking..." from the real loading state. */
    val submitLabel: String = "Sign in",
    val signupLabel: String = "Create account",
    /** Original hero copy, kept verbatim for the baseline layout. */
    val heroTitle: String = "Shary",
    val heroSubtitle: String = "Your data. Your rules.\nShared only when you choose."
)
