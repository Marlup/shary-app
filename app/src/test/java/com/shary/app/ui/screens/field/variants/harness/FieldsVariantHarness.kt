package com.shary.app.ui.screens.field.variants.harness

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.baseline.BaselineFieldsScreen
import com.shary.app.ui.screens.field.variants.canvas.CanvasFieldsScreen
import com.shary.app.ui.screens.field.variants.console.ConsoleFieldsScreen
import com.shary.app.ui.screens.field.variants.ledger.LedgerFieldsScreen
import com.shary.app.ui.theme.SharyTheme
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** The four Fields variants, kept in the order used by reports. */
internal enum class FieldsVariantId(val dirName: String, val displayName: String) {
    BASELINE("baseline", "Baseline"),
    LEDGER("ledger", "Ledger"),
    CANVAS("canvas", "Canvas"),
    CONSOLE("console", "Console")
}

internal const val FIELDS_HARNESS_ROOT_TAG = "fields-variant-harness-root"

private const val SCREENSHOT_RELATIVE_PATH = "build/reports/screenshots/fields"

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
internal fun fieldsScreenshotRoot(): File {
    val workingDir = File(System.getProperty("user.dir") ?: ".")
    val moduleDir = if (File(workingDir, "build.gradle.kts").isFile) workingDir else File(workingDir, "app")
    return File(moduleDir, SCREENSHOT_RELATIVE_PATH)
}

/**
 * Captures the harness root and writes a PNG under
 * `build/reports/screenshots/fields/<variant>/<state>.png`.
 */
internal fun ComposeTestRule.captureFieldsVariant(
    variant: FieldsVariantId,
    stateId: String
): File {
    val bitmap = onNodeWithTag(FIELDS_HARNESS_ROOT_TAG, useUnmergedTree = true)
        .captureToImage()
        .asAndroidBitmap()

    assertTrue(
        "Captured ${variant.displayName}/$stateId has no pixels",
        bitmap.width > 0 && bitmap.height > 0
    )
    assertRenderedContent(bitmap, "${variant.displayName}/$stateId")

    val directory = File(fieldsScreenshotRoot(), variant.dirName)
    assertTrue(
        "Could not create screenshot directory $directory",
        directory.isDirectory || directory.mkdirs()
    )
    val file = File(directory, "$stateId.png")
    FileOutputStream(file).use { output ->
        assertTrue(
            "Failed to encode ${variant.displayName}/$stateId",
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        )
    }
    assertTrue("Screenshot ${file.path} is suspiciously small", file.length() > 1_000L)
    return file
}

/**
 * Guards against a green-looking test that captured a blank surface: a real
 * variant frame always contains more than a handful of distinct colours.
 */
private fun assertRenderedContent(bitmap: Bitmap, label: String) {
    val stepX = (bitmap.width / 40).coerceAtLeast(1)
    val stepY = (bitmap.height / 60).coerceAtLeast(1)
    val colors = HashSet<Int>()
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            colors += bitmap.getPixel(x, y)
            x += stepX
        }
        y += stepY
    }
    assertTrue(
        "$label rendered only ${colors.size} distinct colour(s); capture looks blank",
        colors.size >= 5
    )
}

/**
 * Advances a fixed number of frames on a paused test clock. Keeps shimmer and
 * animated content deterministic without letting infinite animations block.
 */
internal fun ComposeTestRule.advanceFrames(frames: Int = 3) {
    repeat(frames) { mainClock.advanceTimeByFrame() }
}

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
internal fun ComposeContentTestRule.setupScreenshotClock() {
    mainClock.autoAdvance = false
}
