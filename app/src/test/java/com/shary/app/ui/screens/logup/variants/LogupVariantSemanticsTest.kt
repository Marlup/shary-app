package com.shary.app.ui.screens.logup.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.logup.variants.harness.LogupFixtures
import com.shary.app.ui.screens.logup.variants.harness.LogupVariantControls
import com.shary.app.ui.screens.logup.variants.harness.LogupVariantId
import com.shary.app.ui.screens.logup.variants.harness.assertLogupAction
import com.shary.app.ui.screens.logup.variants.harness.renderLogupVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Create-account variants dispatch
 * the same [LogupAction]s. Controls are found through the labels, content
 * descriptions, and text-field semantics the production layouts already expose;
 * see [LogupVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class LogupVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<LogupAction>()

    private fun render(
        variant: LogupVariantId,
        state: LogupUiState = LogupFixtures.idle.state
    ) {
        compose.renderLogupVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
    }

    // region Submit

    @Test
    fun baselineSubmitDispatchesSubmit() {
        render(LogupVariantId.BASELINE)
        LogupVariantControls.submit(compose).performClick()
        assertLogupAction(actions, LogupAction.Submit, "Baseline submit")
    }

    @Test
    fun ledgerSubmitDispatchesSubmit() {
        render(LogupVariantId.LEDGER)
        LogupVariantControls.submit(compose).performClick()
        assertLogupAction(actions, LogupAction.Submit, "Ledger submit")
    }

    @Test
    fun canvasSubmitDispatchesSubmit() {
        render(LogupVariantId.CANVAS)
        LogupVariantControls.submit(compose).performClick()
        assertLogupAction(actions, LogupAction.Submit, "Canvas submit")
    }

    @Test
    fun consoleSubmitDispatchesSubmit() {
        render(LogupVariantId.CONSOLE)
        LogupVariantControls.submit(compose).performClick()
        assertLogupAction(actions, LogupAction.Submit, "Console submit")
    }

    // endregion

    // region Back to sign-in

    @Test
    fun baselineBackToLoginDispatchesBackToLogin() {
        render(LogupVariantId.BASELINE)
        LogupVariantControls.backToLogin(compose).performClick()
        assertLogupAction(actions, LogupAction.BackToLogin, "Baseline back to login")
    }

    @Test
    fun ledgerBackToLoginDispatchesBackToLogin() {
        render(LogupVariantId.LEDGER)
        LogupVariantControls.backToLogin(compose).performClick()
        assertLogupAction(actions, LogupAction.BackToLogin, "Ledger back to login")
    }

    @Test
    fun canvasBackToLoginDispatchesBackToLogin() {
        render(LogupVariantId.CANVAS)
        LogupVariantControls.backToLogin(compose).performClick()
        assertLogupAction(actions, LogupAction.BackToLogin, "Canvas back to login")
    }

    @Test
    fun consoleBackToLoginDispatchesBackToLogin() {
        render(LogupVariantId.CONSOLE)
        LogupVariantControls.backToLogin(compose).performClick()
        assertLogupAction(actions, LogupAction.BackToLogin, "Console back to login")
    }

    // endregion

    // region Email

    @Test
    fun baselineEmailInputDispatchesUpdateEmail() {
        render(LogupVariantId.BASELINE)
        LogupVariantControls.emailField(compose).performTextInput(LogupFixtures.EMAIL)
        assertLogupAction(actions, LogupAction.UpdateEmail(LogupFixtures.EMAIL), "Baseline email")
    }

    @Test
    fun ledgerEmailInputDispatchesUpdateEmail() {
        render(LogupVariantId.LEDGER)
        LogupVariantControls.emailField(compose).performTextInput(LogupFixtures.EMAIL)
        assertLogupAction(actions, LogupAction.UpdateEmail(LogupFixtures.EMAIL), "Ledger email")
    }

    @Test
    fun canvasEmailInputDispatchesUpdateEmail() {
        render(LogupVariantId.CANVAS)
        LogupVariantControls.emailField(compose).performTextInput(LogupFixtures.EMAIL)
        assertLogupAction(actions, LogupAction.UpdateEmail(LogupFixtures.EMAIL), "Canvas email")
    }

    @Test
    fun consoleEmailInputDispatchesUpdateEmail() {
        render(LogupVariantId.CONSOLE)
        LogupVariantControls.emailField(compose).performTextInput(LogupFixtures.EMAIL)
        assertLogupAction(actions, LogupAction.UpdateEmail(LogupFixtures.EMAIL), "Console email")
    }

    // endregion

    // region Retry unlock

    @Test
    fun baselineRetryUnlockDispatchesRetryUnlock() {
        render(LogupVariantId.BASELINE, LogupFixtures.locked.state)
        LogupVariantControls.retryUnlock(compose).performClick()
        assertLogupAction(actions, LogupAction.RetryUnlock, "Baseline retry unlock")
    }

    @Test
    fun ledgerRetryUnlockDispatchesRetryUnlock() {
        render(LogupVariantId.LEDGER, LogupFixtures.locked.state)
        LogupVariantControls.retryUnlock(compose).performClick()
        assertLogupAction(actions, LogupAction.RetryUnlock, "Ledger retry unlock")
    }

    @Test
    fun canvasRetryUnlockDispatchesRetryUnlock() {
        render(LogupVariantId.CANVAS, LogupFixtures.locked.state)
        LogupVariantControls.retryUnlock(compose).performClick()
        assertLogupAction(actions, LogupAction.RetryUnlock, "Canvas retry unlock")
    }

    @Test
    fun consoleRetryUnlockDispatchesRetryUnlock() {
        render(LogupVariantId.CONSOLE, LogupFixtures.locked.state)
        LogupVariantControls.retryUnlock(compose).performClick()
        assertLogupAction(actions, LogupAction.RetryUnlock, "Console retry unlock")
    }

    // endregion

    // region Password visibility

    @Test
    fun baselinePasswordVisibilityDispatchesTogglePasswordVisibility() {
        render(LogupVariantId.BASELINE)
        LogupVariantControls.togglePasswordVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.TogglePasswordVisibility,
            "Baseline password visibility"
        )
    }

    @Test
    fun ledgerPasswordVisibilityDispatchesTogglePasswordVisibility() {
        render(LogupVariantId.LEDGER)
        LogupVariantControls.togglePasswordVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.TogglePasswordVisibility,
            "Ledger password visibility"
        )
    }

    @Test
    fun canvasPasswordVisibilityDispatchesTogglePasswordVisibility() {
        render(LogupVariantId.CANVAS)
        LogupVariantControls.togglePasswordVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.TogglePasswordVisibility,
            "Canvas password visibility"
        )
    }

    @Test
    fun consolePasswordVisibilityDispatchesTogglePasswordVisibility() {
        render(LogupVariantId.CONSOLE)
        LogupVariantControls.togglePasswordVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.TogglePasswordVisibility,
            "Console password visibility"
        )
    }

    // endregion

    // region Confirmation visibility

    @Test
    fun baselineConfirmVisibilityDispatchesToggleConfirmVisibility() {
        render(LogupVariantId.BASELINE)
        LogupVariantControls.toggleConfirmVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.ToggleConfirmVisibility,
            "Baseline confirm visibility"
        )
    }

    @Test
    fun ledgerConfirmVisibilityDispatchesToggleConfirmVisibility() {
        render(LogupVariantId.LEDGER)
        LogupVariantControls.toggleConfirmVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.ToggleConfirmVisibility,
            "Ledger confirm visibility"
        )
    }

    @Test
    fun canvasConfirmVisibilityDispatchesToggleConfirmVisibility() {
        render(LogupVariantId.CANVAS)
        LogupVariantControls.toggleConfirmVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.ToggleConfirmVisibility,
            "Canvas confirm visibility"
        )
    }

    @Test
    fun consoleConfirmVisibilityDispatchesToggleConfirmVisibility() {
        render(LogupVariantId.CONSOLE)
        LogupVariantControls.toggleConfirmVisibility(compose).performClick()
        assertLogupAction(
            actions,
            LogupAction.ToggleConfirmVisibility,
            "Console confirm visibility"
        )
    }

    // endregion
}
