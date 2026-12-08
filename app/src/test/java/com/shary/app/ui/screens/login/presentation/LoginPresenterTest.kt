package com.shary.app.ui.screens.login.presentation

import com.shary.app.ui.screens.login.contract.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginPresenterTest {

    @Test
    fun formFieldsAndHeroCopyAreProjectedUnchanged() {
        val state = buildLoginUiState(
            LoginScreenInput(
                email = "mara@northwind.studio",
                password = "correct horse battery",
                passwordVisible = true
            )
        )

        assertEquals("mara@northwind.studio", state.email)
        assertEquals("correct horse battery", state.password)
        assertTrue(state.passwordVisible)
        assertEquals("Shary", state.heroTitle)
        assertEquals("Your data. Your rules.\nShared only when you choose.", state.heroSubtitle)
        assertEquals("Create account", state.signupLabel)
    }

    @Test
    fun loadingDisablesFieldsAndSwapsTheSubmitLabel() {
        val state = buildLoginUiState(LoginScreenInput(isLoading = true))

        assertTrue(state.isLoading)
        assertFalse(state.fieldsEnabled)
        assertEquals("Checking...", state.submitLabel)
    }

    @Test
    fun idleStateEnablesFieldsAndUsesTheProductionLabel() {
        val state = buildLoginUiState(LoginScreenInput())

        assertFalse(state.isLoading)
        assertTrue(state.fieldsEnabled)
        assertEquals("Sign in", state.submitLabel)
    }

    @Test
    fun rememberedEmailOnlyFillsABlankField() {
        assertEquals(
            "remembered@shary.app",
            resolveLoginEmail(currentEmail = "", rememberedEmail = "remembered@shary.app")
        )
        assertEquals(
            "typed@shary.app",
            resolveLoginEmail(currentEmail = "typed@shary.app", rememberedEmail = "remembered@shary.app")
        )
        assertEquals("", resolveLoginEmail(currentEmail = "", rememberedEmail = ""))
        assertEquals(
            "typed@shary.app",
            resolveLoginEmail(currentEmail = "typed@shary.app", rememberedEmail = "")
        )
    }

    @Test
    fun passphraseVisibilityDescriptionIsExplicit() {
        assertEquals("Show password", passwordVisibilityDescription(visible = false))
        assertEquals("Hide password", passwordVisibilityDescription(visible = true))
    }

    @Test
    fun blankStateKeepsTheContractDefaults() {
        assertEquals(LoginUiState(), buildLoginUiState(LoginScreenInput()))
    }
}
