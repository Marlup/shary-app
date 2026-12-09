package com.shary.app.ui.screens.login.variants

import android.app.Application
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState
import com.shary.app.ui.screens.login.variants.harness.LoginFixtures
import com.shary.app.ui.screens.login.variants.harness.LoginVariantControls
import com.shary.app.ui.screens.login.variants.harness.LoginVariantId
import com.shary.app.ui.screens.login.variants.harness.assertLoginAction
import com.shary.app.ui.screens.login.variants.harness.renderLoginVariant
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Sign-in variants dispatch the same
 * [LoginAction]s. Controls are found through the labels, content descriptions,
 * and text-field semantics the production layouts already expose; see
 * [LoginVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class LoginVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<LoginAction>()

    private fun render(
        variant: LoginVariantId,
        state: LoginUiState = LoginFixtures.idle.state
    ) {
        compose.renderLoginVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
    }

    // region Submit

    @Test
    fun baselineSubmitDispatchesSubmit() {
        render(LoginVariantId.BASELINE)
        LoginVariantControls.submit(compose).performClick()
        assertLoginAction(actions, LoginAction.Submit, "Baseline submit")
    }

    @Test
    fun ledgerSubmitDispatchesSubmit() {
        render(LoginVariantId.LEDGER)
        LoginVariantControls.submit(compose).performClick()
        assertLoginAction(actions, LoginAction.Submit, "Ledger submit")
    }

    @Test
    fun canvasSubmitDispatchesSubmit() {
        render(LoginVariantId.CANVAS)
        LoginVariantControls.submit(compose).performClick()
        assertLoginAction(actions, LoginAction.Submit, "Canvas submit")
    }

    @Test
    fun consoleSubmitDispatchesSubmit() {
        render(LoginVariantId.CONSOLE)
        LoginVariantControls.submit(compose).performClick()
        assertLoginAction(actions, LoginAction.Submit, "Console submit")
    }

    // endregion

    // region Open signup

    @Test
    fun baselineSignupDispatchesOpenSignup() {
        render(LoginVariantId.BASELINE)
        LoginVariantControls.openSignup(compose).performClick()
        assertLoginAction(actions, LoginAction.OpenSignup, "Baseline signup")
    }

    @Test
    fun ledgerSignupDispatchesOpenSignup() {
        render(LoginVariantId.LEDGER)
        LoginVariantControls.openSignup(compose).performClick()
        assertLoginAction(actions, LoginAction.OpenSignup, "Ledger signup")
    }

    @Test
    fun canvasSignupDispatchesOpenSignup() {
        render(LoginVariantId.CANVAS)
        LoginVariantControls.openSignup(compose).performClick()
        assertLoginAction(actions, LoginAction.OpenSignup, "Canvas signup")
    }

    @Test
    fun consoleSignupDispatchesOpenSignup() {
        render(LoginVariantId.CONSOLE)
        LoginVariantControls.openSignup(compose).performClick()
        assertLoginAction(actions, LoginAction.OpenSignup, "Console signup")
    }

    // endregion

    // region Email

    @Test
    fun baselineEmailInputDispatchesUpdateEmail() {
        render(LoginVariantId.BASELINE)
        LoginVariantControls.emailField(compose).performTextInput(LoginFixtures.EMAIL)
        assertLoginAction(actions, LoginAction.UpdateEmail(LoginFixtures.EMAIL), "Baseline email")
    }

    @Test
    fun ledgerEmailInputDispatchesUpdateEmail() {
        render(LoginVariantId.LEDGER)
        LoginVariantControls.emailField(compose).performTextInput(LoginFixtures.EMAIL)
        assertLoginAction(actions, LoginAction.UpdateEmail(LoginFixtures.EMAIL), "Ledger email")
    }

    @Test
    fun canvasEmailInputDispatchesUpdateEmail() {
        render(LoginVariantId.CANVAS)
        LoginVariantControls.emailField(compose).performTextInput(LoginFixtures.EMAIL)
        assertLoginAction(actions, LoginAction.UpdateEmail(LoginFixtures.EMAIL), "Canvas email")
    }

    @Test
    fun consoleEmailInputDispatchesUpdateEmail() {
        render(LoginVariantId.CONSOLE)
        LoginVariantControls.emailField(compose).performTextInput(LoginFixtures.EMAIL)
        assertLoginAction(actions, LoginAction.UpdateEmail(LoginFixtures.EMAIL), "Console email")
    }

    // endregion

    // region Password

    @Test
    fun baselinePasswordInputDispatchesUpdatePassword() {
        render(LoginVariantId.BASELINE)
        LoginVariantControls.passwordField(compose).performTextInput(LoginFixtures.PASSPHRASE)
        assertLoginAction(
            actions,
            LoginAction.UpdatePassword(LoginFixtures.PASSPHRASE),
            "Baseline password"
        )
    }

    @Test
    fun ledgerPasswordInputDispatchesUpdatePassword() {
        render(LoginVariantId.LEDGER)
        LoginVariantControls.passwordField(compose).performTextInput(LoginFixtures.PASSPHRASE)
        assertLoginAction(
            actions,
            LoginAction.UpdatePassword(LoginFixtures.PASSPHRASE),
            "Ledger password"
        )
    }

    @Test
    fun canvasPasswordInputDispatchesUpdatePassword() {
        render(LoginVariantId.CANVAS)
        LoginVariantControls.passwordField(compose).performTextInput(LoginFixtures.PASSPHRASE)
        assertLoginAction(
            actions,
            LoginAction.UpdatePassword(LoginFixtures.PASSPHRASE),
            "Canvas password"
        )
    }

    @Test
    fun consolePasswordInputDispatchesUpdatePassword() {
        render(LoginVariantId.CONSOLE)
        LoginVariantControls.passwordField(compose).performTextInput(LoginFixtures.PASSPHRASE)
        assertLoginAction(
            actions,
            LoginAction.UpdatePassword(LoginFixtures.PASSPHRASE),
            "Console password"
        )
    }

    // endregion

    // region Password visibility

    @Test
    fun ledgerPasswordVisibilityDispatchesToggleVisibility() {
        render(LoginVariantId.LEDGER)
        LoginVariantControls.togglePasswordVisibility(compose).performClick()
        assertLoginAction(
            actions,
            LoginAction.TogglePasswordVisibility,
            "Ledger password visibility"
        )
    }

    @Test
    fun canvasPasswordVisibilityDispatchesToggleVisibility() {
        render(LoginVariantId.CANVAS)
        LoginVariantControls.togglePasswordVisibility(compose).performClick()
        assertLoginAction(
            actions,
            LoginAction.TogglePasswordVisibility,
            "Canvas password visibility"
        )
    }

    @Test
    fun consolePasswordVisibilityDispatchesToggleVisibility() {
        render(LoginVariantId.CONSOLE)
        LoginVariantControls.togglePasswordVisibility(compose).performClick()
        assertLoginAction(
            actions,
            LoginAction.TogglePasswordVisibility,
            "Console password visibility"
        )
    }

    /**
     * Documents the baseline gap: the legacy password component owns its own
     * visibility flag, so the same tap must not reach the contract.
     */
    @Test
    fun baselinePasswordVisibilityStaysLocal() {
        render(LoginVariantId.BASELINE)
        LoginVariantControls.togglePasswordVisibility(compose).performClick()
        assertTrue(
            "Baseline password visibility must stay component-local, got $actions",
            actions.isEmpty()
        )
    }

    // endregion

    // region Loading

    @Test
    fun baselineSubmitIsDisabledWhileLoading() {
        render(LoginVariantId.BASELINE, LoginFixtures.loading.state)
        LoginVariantControls.submit(compose, LoginFixtures.LOADING_LABEL).assertIsNotEnabled()
    }

    @Test
    fun ledgerSubmitIsDisabledWhileLoading() {
        render(LoginVariantId.LEDGER, LoginFixtures.loading.state)
        LoginVariantControls.submit(compose, LoginFixtures.LOADING_LABEL).assertIsNotEnabled()
    }

    @Test
    fun canvasSubmitIsDisabledWhileLoading() {
        render(LoginVariantId.CANVAS, LoginFixtures.loading.state)
        LoginVariantControls.submit(compose, LoginFixtures.LOADING_LABEL).assertIsNotEnabled()
    }

    @Test
    fun consoleSubmitIsDisabledWhileLoading() {
        render(LoginVariantId.CONSOLE, LoginFixtures.loading.state)
        LoginVariantControls.submit(compose, LoginFixtures.LOADING_LABEL).assertIsNotEnabled()
    }

    // endregion
}
