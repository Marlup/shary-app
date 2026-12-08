package com.shary.app.ui.screens.logup.contract

/**
 * Variant-facing state for the Create-account screen.
 *
 * The host projects the existing `AuthenticationViewModel` form state, the
 * device credential-lock check, and the loading flag into this immutable,
 * display-ready shape. Layouts read the form and labels; they never touch the
 * ViewModel, credential store, cryptography manager, or Hilt.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
data class LogupUiState(
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val isLoading: Boolean = false,
    /**
     * False while account creation is in flight. The production screen only
     * disables email, username, and the submit action; passphrase fields stay
     * editable, so layouts must keep that split.
     */
    val fieldsEnabled: Boolean = true,
    /** "Create Account" or "Creating..." from the real loading state. */
    val submitLabel: String = "Create Account",
    val signInLabel: String = "Already have an account? Sign in",
    /** True when device credentials exist but cannot be unlocked. */
    val credentialsLocked: Boolean = false,
    val lockedMessage: String = LOCKED_CREDENTIALS_MESSAGE,
    val unlockLabel: String = "Retry unlock",
    /** Original hero copy, kept verbatim for the baseline layout. */
    val heroTitle: String = "Shary",
    val heroSubtitle: String = "Create your secure workspace.\nShare only what you choose."
)

/**
 * Exact production copy for the locked-credentials notice.
 *
 * Kept in the contract package so a layout can render it without importing the
 * host. The host still owns the actual unlock decision.
 */
const val LOCKED_CREDENTIALS_MESSAGE: String =
    "Existing credentials are locked on this device. " +
        "You can retry unlock or continue with a new account."
