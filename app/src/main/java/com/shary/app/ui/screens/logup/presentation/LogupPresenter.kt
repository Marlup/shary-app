package com.shary.app.ui.screens.logup.presentation

import com.shary.app.ui.screens.logup.contract.LOCKED_CREDENTIALS_MESSAGE
import com.shary.app.ui.screens.logup.contract.LogupUiState

/**
 * Host-side inputs for the create-account projection.
 *
 * These are plain values, not ViewModel types, so the presenter stays a pure
 * function that can be tested on the JVM without Android or Hilt.
 */
data class LogupScreenInput(
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val isLoading: Boolean = false,
    val credentialsLocked: Boolean = false
)

/** Projects the current auth form into the neutral variant contract. */
fun buildLogupUiState(input: LogupScreenInput): LogupUiState = LogupUiState(
    email = input.email,
    username = input.username,
    password = input.password,
    passwordConfirm = input.passwordConfirm,
    passwordVisible = input.passwordVisible,
    confirmVisible = input.confirmVisible,
    isLoading = input.isLoading,
    fieldsEnabled = !input.isLoading,
    submitLabel = logupSubmitLabel(input.isLoading),
    signInLabel = LOGUP_SIGN_IN_LABEL,
    credentialsLocked = input.credentialsLocked,
    lockedMessage = LOCKED_CREDENTIALS_MESSAGE,
    unlockLabel = LOGUP_UNLOCK_LABEL,
    heroTitle = LOGUP_HERO_TITLE,
    heroSubtitle = LOGUP_HERO_SUBTITLE
)

/** Mirrors the production button copy exactly. */
fun logupSubmitLabel(isLoading: Boolean): String =
    if (isLoading) "Creating..." else "Create Account"

/** Accessible description for a passphrase visibility control. */
fun passphraseVisibilityDescription(visible: Boolean): String =
    if (visible) "Hide password" else "Show password"

const val LOGUP_HERO_TITLE: String = "Shary"
const val LOGUP_HERO_SUBTITLE: String =
    "Create your secure workspace.\nShare only what you choose."
const val LOGUP_SIGN_IN_LABEL: String = "Already have an account? Sign in"
const val LOGUP_UNLOCK_LABEL: String = "Retry unlock"
