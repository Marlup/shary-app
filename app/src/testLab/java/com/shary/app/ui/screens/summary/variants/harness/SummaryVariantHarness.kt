package com.shary.app.ui.screens.summary.variants.harness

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
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.baseline.BaselineSummaryScreen
import com.shary.app.ui.screens.summary.variants.canvas.CanvasSummaryScreen
import com.shary.app.ui.screens.summary.variants.console.ConsoleSummaryScreen
import com.shary.app.ui.screens.summary.variants.ledger.LedgerSummaryScreen
import com.shary.app.ui.screens.variants.harness.captureVariantFrame
import com.shary.app.ui.screens.variants.harness.variantScreenshotRoot
import com.shary.app.ui.theme.SharyTheme
import com.shary.app.ui.theme.VariantTheme
import java.io.File
import org.junit.Assert.assertEquals
import com.shary.app.core.variants.UiVariant

/**
 * The four Summary variants, kept in the order used by reports.
 *
 * Field-value review and requested-keys review share one contract and one set
 * of layouts, so this enum is shared by both harness sections:
 * `summary-field` and `summary-request`.
 */
internal enum class SummaryVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

/** Section folder names below `build/reports/screenshots/`. */
internal object SummaryScreenshotSections {
    const val FIELD = "summary-field"
    const val REQUEST = "summary-request"
}

internal const val SUMMARY_HARNESS_ROOT_TAG = "summary-variant-harness-root"

/**
 * Renders one Summary variant through a small state holder so a single test can
 * walk every fixture state without calling `setContent` twice.
 */
@Composable
internal fun SummaryVariantHost(
    variant: SummaryVariantId,
    state: SummaryUiState,
    onAction: (SummaryAction) -> Unit,
    snackbarHost: @Composable () -> Unit = {}
) {
    VariantTheme(variant = UiVariant.valueOf(variant.name)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(SUMMARY_HARNESS_ROOT_TAG)
    ) {
        when (variant) {
            SummaryVariantId.BASELINE -> BaselineSummaryScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            SummaryVariantId.LEDGER -> LedgerSummaryScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            SummaryVariantId.CANVAS -> CanvasSummaryScreen(
                state = state,
                onAction = onAction,
                snackbarHost = snackbarHost
            )

            SummaryVariantId.CONSOLE -> ConsoleSummaryScreen(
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
 */
internal fun ComposeContentTestRule.renderSummaryVariant(
    variant: SummaryVariantId,
    initialState: SummaryUiState,
    onAction: (SummaryAction) -> Unit = {}
): (SummaryUiState) -> Unit {
    var state by mutableStateOf(initialState)
    setContent {
        SharyTheme {
            SummaryVariantHost(
                variant = variant,
                state = state,
                onAction = onAction
            )
        }
    }
    return { next -> state = next }
}

/** Directory that receives generated PNGs; never committed (under `build/`). */
internal fun summaryScreenshotRoot(section: String): File = variantScreenshotRoot(section)

/** Captures a field-value review frame under `summary-field/<variant>/`. */
internal fun ComposeTestRule.captureSummaryFieldVariant(
    variant: SummaryVariantId,
    stateId: String
): File = captureVariantFrame(
    section = SummaryScreenshotSections.FIELD,
    rootTag = SUMMARY_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Captures a requested-keys review frame under `summary-request/<variant>/`. */
internal fun ComposeTestRule.captureSummaryRequestVariant(
    variant: SummaryVariantId,
    stateId: String
): File = captureVariantFrame(
    section = SummaryScreenshotSections.REQUEST,
    rootTag = SUMMARY_HARNESS_ROOT_TAG,
    variantDir = variant.dirName,
    stateId = stateId,
    label = "${variant.displayName}/$stateId"
)

/** Asserts the single action a Summary control dispatched. */
internal fun assertSummaryAction(
    actions: List<SummaryAction>,
    expected: SummaryAction,
    control: String
) {
    assertEquals(
        "$control should dispatch $expected exactly once, got $actions",
        listOf(expected),
        actions
    )
}