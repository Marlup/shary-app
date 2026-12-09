package com.shary.app.ui.connector.variants.harness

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
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.baseline.BaselineConnectorsScreen
import com.shary.app.ui.connector.variants.canvas.CanvasConnectorsScreen
import com.shary.app.ui.connector.variants.console.ConsoleConnectorsScreen
import com.shary.app.ui.connector.variants.ledger.LedgerConnectorsScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Connectors variants, kept in the order used by reports. */
internal enum class ConnectorsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val CONNECTORS_HARNESS_ROOT_TAG = "connectors-variant-harness-root"

/**
 * Renders one Connectors variant through a small state holder so a single test
 * can walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun ConnectorsVariantHost(
    variant: ConnectorsVariantId,
    state: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(CONNECTORS_HARNESS_ROOT_TAG)
    ) {
        when (variant) {
            ConnectorsVariantId.BASELINE -> BaselineConnectorsScreen(
                state = state,
                onAction = onAction
            )

            ConnectorsVariantId.LEDGER -> LedgerConnectorsScreen(
                state = state,
                onAction = onAction
            )

            ConnectorsVariantId.CANVAS -> CanvasConnectorsScreen(
                state = state,
                onAction = onAction
            )

            ConnectorsVariantId.CONSOLE -> ConsoleConnectorsScreen(
                state = state,
                onAction = onAction
            )
        }
    }
    }
}

/**
 * Renders [initialState] for [variant] with the real [SharyTheme], exactly as
 * the host does, and returns a setter used by screenshot tests to swap states.
 */
internal fun ComposeContentTestRule.renderConnectorsVariant(
    variant: ConnectorsVariantId,
    initialState: ConnectorsUiState,
    onAction: (ConnectorsAction) -> Unit = {}
): (ConnectorsUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            ConnectorsVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun connectorsScreenshotRoot(): File = variantScreenshotRoot("connectors")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/connectors/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureConnectorsVariant(
    variant: ConnectorsVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "connectors",
    rootTag = CONNECTORS_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Connectors control dispatched. */
internal fun assertConnectorsAction(
    actions: List<ConnectorsAction>,
    expected: ConnectorsAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}