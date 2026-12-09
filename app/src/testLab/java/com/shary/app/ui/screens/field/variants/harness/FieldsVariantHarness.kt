package com.shary.app.ui.screens.field.variants.harness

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
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.baseline.BaselineFieldsScreen
import com.shary.app.ui.screens.field.variants.canvas.CanvasFieldsScreen
import com.shary.app.ui.screens.field.variants.console.ConsoleFieldsScreen
import com.shary.app.ui.screens.field.variants.ledger.LedgerFieldsScreen
import com.shary.app.ui.screens.variants.harness.advanceVariantFrames
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.pauseVariantClock
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/** The four Fields variants, kept in the order used by reports. */
internal enum class FieldsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val FIELDS_HARNESS_ROOT_TAG = "fields-variant-harness-root"

/**
 * Renders one variant through a small state holder so a single test can walk
 * every fixture state without calling `setContent` twice.
 */
@Composable
internal fun FieldsVariantHost(
    variant: FieldsVariantId,
    state: FieldsUiState,
    onAction: (FieldsAction) -> Unit
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(FIELDS_HARNESS_ROOT_TAG)
    ) {
        val snackbarHost: @Composable () -> Unit = {}
        when (variant) {
            FieldsVariantId.BASELINE -> BaselineFieldsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            FieldsVariantId.LEDGER -> LedgerFieldsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            FieldsVariantId.CANVAS -> CanvasFieldsScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            FieldsVariantId.CONSOLE -> ConsoleFieldsScreen(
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
 * Screenshot tests should set `mainClock.autoAdvance = false` before calling
 * this so the infinite shimmer animation in the loading state cannot stall
 * `waitForIdle`.
 */
internal fun ComposeContentTestRule.renderFieldsVariant(
    variant: FieldsVariantId,
    initialState: FieldsUiState,
    onAction: (FieldsAction) -> Unit = {}
): (FieldsUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            FieldsVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun fieldsScreenshotRoot(): File = variantScreenshotRoot("fields")

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/fields/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureFieldsVariant(
    variant: FieldsVariantId,
    stateId: String
): File = captureVariantFrame(
    section = "fields",
    rootTag = FIELDS_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/**
 * Advances a fixed number of frames on a paused test clock. Keeps shimmer and
 * animated content deterministic without letting infinite animations block.
 */
internal fun ComposeTestRule.advanceFrames(frames: Int = 3) = advanceVariantFrames(frames)

/** Convenience for asserting the single action a control dispatched. */
internal fun assertSingleAction(
    actions: List<FieldsAction>,
    expected: FieldsAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}

/** Small helper so screenshot tests read as a matrix walk. */
internal fun ComposeContentTestRule.setupScreenshotClock() = pauseVariantClock()