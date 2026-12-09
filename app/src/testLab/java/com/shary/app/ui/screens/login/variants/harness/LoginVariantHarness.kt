package com.shary.app.ui.screens.login.variants.harness

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState
import com.shary.app.ui.screens.login.variants.baseline.BaselineLoginScreen
import com.shary.app.ui.screens.login.variants.canvas.CanvasLoginScreen
import com.shary.app.ui.screens.login.variants.console.ConsoleLoginScreen
import com.shary.app.ui.screens.login.variants.ledger.LedgerLoginScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Sign-in variants, kept in the order used by reports. */
internal enum class LoginVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val LOGIN_HARNESS_ROOT_TAG = "login-variant-harness-root"

/**
 * Renders one Sign-in variant through a small state holder so a single test can
 * walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun LoginVariantHost(
    variant: LoginVariantId,
    state: LoginUiState,
    onAction: (LoginAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(LOGIN_HARNESS_ROOT_TAG)
    ) {
        when (variant) {
            LoginVariantId.BASELINE -> BaselineLoginScreen(state = state, onAction = onAction)

            LoginVariantId.LEDGER -> LedgerLoginScreen(state = state, onAction = onAction)

            LoginVariantId.CANVAS -> CanvasLoginScreen(state = state, onAction = onAction)

            LoginVariantId.CONSOLE -> ConsoleLoginScreen(state = state, onAction = onAction)
        }
    }
    }
}

/**
 * Renders [initialState] for [variant] with the real [SharyTheme] and returns a
 * setter used by screenshot tests to swap states.
 */
internal fun ComposeContentTestRule.renderLoginVariant(
    variant: LoginVariantId,
    initialState: LoginUiState,
    onAction: (LoginAction) -> Unit = {}
): (LoginUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            LoginVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun loginScreenshotRoot(): File = variantScreenshotRoot("login")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/login/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureLoginVariant(
    variant: LoginVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "login",
    rootTag = LOGIN_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Sign-in control dispatched. */
internal fun assertLoginAction(
    actions: List<LoginAction>,
    expected: LoginAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}