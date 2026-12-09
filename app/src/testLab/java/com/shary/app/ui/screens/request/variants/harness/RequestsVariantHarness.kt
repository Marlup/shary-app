package com.shary.app.ui.screens.request.variants.harness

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
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.baseline.BaselineRequestsScreen
import com.shary.app.ui.screens.request.variants.canvas.CanvasRequestsScreen
import com.shary.app.ui.screens.request.variants.console.ConsoleRequestsScreen
import com.shary.app.ui.screens.request.variants.ledger.LedgerRequestsScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Requests variants, kept in the order used by reports. */
internal enum class RequestsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val REQUESTS_HARNESS_ROOT_TAG = "requests-variant-harness-root"

/**
 * Renders one Requests variant through a small state holder so a single test
 * can walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun RequestsVariantHost(
    variant: RequestsVariantId,
    state: RequestsUiState,
    onAction: (RequestsAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(REQUESTS_HARNESS_ROOT_TAG)
    ) {
        val snackbarHost: @Composable () -> Unit = {}
        when (variant) {
            RequestsVariantId.BASELINE -> BaselineRequestsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            RequestsVariantId.LEDGER -> LedgerRequestsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            RequestsVariantId.CANVAS -> CanvasRequestsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            RequestsVariantId.CONSOLE -> ConsoleRequestsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )
        }
    }
    }
}

/**
 * Renders [initialState] for [variant] with the real [SharyTheme], exactly as
 * the host does, and returns a setter used by screenshot tests to swap states.
 *
 * Screenshot tests should pause the test clock before calling this so animated
 * mode switching cannot stall `waitForIdle`.
 */
internal fun ComposeContentTestRule.renderRequestsVariant(
    variant: RequestsVariantId,
    initialState: RequestsUiState,
    onAction: (RequestsAction) -> Unit = {}
): (RequestsUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            RequestsVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun requestsScreenshotRoot(): File = variantScreenshotRoot("requests")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/requests/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureRequestsVariant(
    variant: RequestsVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "requests",
    rootTag = REQUESTS_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Requests control dispatched. */
internal fun assertRequestsAction(
    actions: List<RequestsAction>,
    expected: RequestsAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}