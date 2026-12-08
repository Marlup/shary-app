package com.shary.app.ui.screens.logup.presentation

import com.shary.app.ui.screens.logup.contract.LOCKED_CREDENTIALS_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogupPresenterTest {

    @Test
    fun allFourFormFieldsAndVisibilityAreProjected() {
        val state = buildLogupUiState(
            LogupScreenInput(
                email = "mara@northwind.studio",
                username = "mara",
                password = "correct horse battery",
                passwordConfirm = "correct horse battery",
                passwordVisible = true,
                confirmVisible = false
            )
        )

        assertEquals("mara@northwind.studio", state.email)
        assertEquals("mara", state.username)
        assertEquals("correct horse battery", state.password)
        assertEquals("correct horse battery", state.passwordConfirm)
        assertTrue(state.passwordVisible)
        assertFalse(state.confirmVisible)
        assertEquals("Create Account", state.submitLabel)
        assertEquals("Already have an account? Sign in", state.signInLabel)
    }

    @Test
    fun loadingDisablesProfileFieldsAndSubmitButKeepsProductionLabelSplit() {
        val state = buildLogupUiState(LogupScreenInput(isLoading = true))

        assertTrue(state.isLoading)
        assertFalse(state.fieldsEnabled)
        assertEquals("Creating...", state.submitLabel)
    }

    @Test
    fun lockedCredentialsCarryTheExactProductionMessage() {
        val state = buildLogupUiState(LogupScreenInput(credentialsLocked = true))

        assertTrue(state.credentialsLocked)
        assertEquals(
            "Existing credentials are locked on this device. " +
                "You can retry unlock or continue with a new account.",
            state.lockedMessage
        )
        assertEquals(LOCKED_CREDENTIALS_MESSAGE, state.lockedMessage)
        assertEquals("Retry unlock", state.unlockLabel)
    }

    @Test
    fun passphraseVisibilityDescriptionIsExplicit() {
        assertEquals("Show password", passphraseVisibilityDescription(visible = false))
        assertEquals("Hide password", passphraseVisibilityDescription(visible = true))
    }

    @Test
    fun heroCopyMatchesTheProductionSignupHeader() {
        val state = buildLogupUiState(LogupScreenInput())

        assertEquals("Shary", state.heroTitle)
        assertEquals(
            "Create your secure workspace.\nShare only what you choose.",
            state.heroSubtitle
        )
    }
}
