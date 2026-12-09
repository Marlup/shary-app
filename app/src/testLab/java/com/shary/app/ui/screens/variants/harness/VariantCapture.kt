package com.shary.app.ui.screens.variants.harness

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertTrue

/**
 * Shared PNG capture plumbing for the JVM variant harnesses (Fields, Contacts,
 * Requests).
 *
 * The section name is the folder below `build/reports/screenshots/`, so the
 * Fields/Contacts/Requests harnesses only supply their root tag, variant
 * directory, and state id. Capture logic, the blank-capture guard, and the
 * output-path resolution live here exactly once.
 */
internal fun variantScreenshotRoot(section: String): File {
    val workingDir = File(System.getProperty("user.dir") ?: ".")
    val moduleDir = if (File(workingDir, "build.gradle.kts").isFile) {
        workingDir
    } else {
        File(workingDir, "app")
    }
    return File(moduleDir, "build/reports/screenshots/$section")
}

/**
 * Captures [rootTag] and writes
 * `build/reports/screenshots/<section>/<variantDir>/<stateId>.png`.
 *
 * Fails the test when the capture is empty, when it contains too few distinct
 * colours to be a real layout (the Fields-style blank guard), or when the PNG
 * is suspiciously small.
 */
internal fun ComposeTestRule.captureVariantFrame(
    section: String,
    rootTag: String,
    variantDir: String,
    stateId: String,
    label: String
): File {
    val bitmap = onNodeWithTag(rootTag, useUnmergedTree = true)
        .captureToImage()
        .asAndroidBitmap()

    assertTrue("Captured $label has no pixels", bitmap.width > 0 && bitmap.height > 0)
    assertRenderedContent(bitmap, label)

    val directory = File(variantScreenshotRoot(section), variantDir)
    assertTrue(
        "Could not create screenshot directory $directory",
        directory.isDirectory || directory.mkdirs()
    )
    val file = File(directory, "$stateId.png")
    FileOutputStream(file).use { output ->
        assertTrue("Failed to encode $label", bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
    }
    assertTrue("Screenshot ${file.path} is suspiciously small", file.length() > 1_000L)
    return file
}

/**
 * Guards against a green-looking test that captured a blank surface: a real
 * variant frame always contains more than a handful of distinct colours.
 */
internal fun assertRenderedContent(bitmap: Bitmap, label: String) {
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
internal fun ComposeTestRule.advanceVariantFrames(frames: Int = 35) {
    repeat(frames) { mainClock.advanceTimeByFrame() }
}

/** Pauses the test clock before rendering a screenshot matrix. */
internal fun ComposeTestRule.pauseVariantClock() {
    mainClock.autoAdvance = false
}

/**
 * Applies the next fixture state and syncs composition before the caller
 * captures.
 *
 * `waitForIdle()` is required even on a paused clock: without it Compose can
 * consume only every other snapshot change under Robolectric and the capture
 * silently repeats the previous fixture. The paused clock keeps shimmer and
 * infinite animations from blocking the idle wait.
 */
internal fun ComposeTestRule.applyVariantState(apply: () -> Unit) {
    runOnUiThread(apply)
    waitForIdle()
    advanceVariantFrames()
}
