package com.shary.app.ui.screens.login.presentation

import com.shary.app.ui.screens.login.contract.LoginUiState

/**
 * Host-side inputs for the sign-in projection.
 *
 * These are plain values, not ViewModel types, so the presenter stays a pure
 * function that can be tested on the JVM without Android or Hilt.
 */
data class LoginScreenInput(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false
)

/** Projects the current auth form into the neutral variant contract. */
fun buildLoginUiState(input: LoginScreenInput): LoginUiState = LoginUiState(
    email = input.email,
    password = input.password,
    passwordVisible = input.passwordVisible,
    isLoading = input.isLoading,
    fieldsEnabled = !input.isLoading,
    submitLabel = loginSubmitLabel(input.isLoading),
    signupLabel = LOGIN_SIGNUP_LABEL,
    heroTitle = LOGIN_HERO_TITLE,
    heroSubtitle = LOGIN_HERO_SUBTITLE
)

/** Mirrors the production button copy exactly. */
fun loginSubmitLabel(isLoading: Boolean): String =
    if (isLoading) "Checking..." else "Sign in"

/**
 * Returns the email the form should show when the screen opens.
 *
 * The production screen prefills the remembered address only when the current
 * field is still blank; an address the user already typed always wins.
 */
fun resolveLoginEmail(currentEmail: String, rememberedEmail: String): String =
    if (currentEmail.isBlank() && rememberedEmail.isNotBlank()) rememberedEmail else currentEmail

/** Accessible description for the passphrase visibility control. */
fun passwordVisibilityDescription(visible: Boolean): String =
    if (visible) "Hide password" else "Show password"

const val LOGIN_HERO_TITLE: String = "Shary"
const val LOGIN_HERO_SUBTITLE: String = "Your data. Your rules.\nShared only when you choose."
const val LOGIN_SIGNUP_LABEL: String = "Create account"
