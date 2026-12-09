package com.shary.app.ui.screens.logup.variants.harness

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
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.logup.variants.baseline.BaselineLogupScreen
import com.shary.app.ui.screens.logup.variants.canvas.CanvasLogupScreen
import com.shary.app.ui.screens.logup.variants.console.ConsoleLogupScreen
import com.shary.app.ui.screens.logup.variants.ledger.LedgerLogupScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Create-account variants, kept in the order used by reports. */
internal enum class LogupVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val LOGUP_HARNESS_ROOT_TAG = "logup-variant-harness-root"

/**
 * Renders one Create-account variant through a small state holder so a single
 * test can walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun LogupVariantHost(
    variant: LogupVariantId,
    state: LogupUiState,
    onAction: (LogupAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(LOGUP_HARNESS_ROOT_TAG)
    ) {
        when (variant) {
            LogupVariantId.BASELINE -> BaselineLogupScreen(state = state, onAction = onAction)

            LogupVariantId.LEDGER -> LedgerLogupScreen(state = state, onAction = onAction)

            LogupVariantId.CANVAS -> CanvasLogupScreen(state = state, onAction = onAction)

            LogupVariantId.CONSOLE -> ConsoleLogupScreen(state = state, onAction = onAction)
        }
    }
    }
}

/**
 * Renders [initialState] for [variant] with the real [SharyTheme] and returns a
 * setter used by screenshot tests to swap states.
 */
internal fun ComposeContentTestRule.renderLogupVariant(
    variant: LogupVariantId,
    initialState: LogupUiState,
    onAction: (LogupAction) -> Unit = {}
): (LogupUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            LogupVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun logupScreenshotRoot(): File = variantScreenshotRoot("logup")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/logup/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureLogupVariant(
    variant: LogupVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "logup",
    rootTag = LOGUP_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Create-account control dispatched. */
internal fun assertLogupAction(
    actions: List<LogupAction>,
    expected: LogupAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}