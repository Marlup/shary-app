package com.shary.app.ui.screens.summary.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.summary.variants.harness.SummaryRequestFixtures
import com.shary.app.ui.screens.summary.variants.harness.SummaryScreenshotSections
import com.shary.app.ui.screens.summary.variants.harness.SummaryVariantId
import com.shary.app.ui.screens.summary.variants.harness.captureSummaryRequestVariant
import com.shary.app.ui.screens.summary.variants.harness.renderSummaryVariant
import com.shary.app.ui.screens.summary.variants.harness.summaryScreenshotRoot
import com.shary.app.ui.screens.variants.harness.advanceVariantFrames
import com.shary.app.ui.screens.variants.harness.applyVariantState
import com.shary.app.ui.screens.variants.harness.pauseVariantClock
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders every requested-keys review variant across the shared fixture matrix
 * on the JVM and writes PNGs under
 * `app/build/reports/screenshots/summary-request/<variant>/`.
 *
 * This class is test infrastructure only: it never touches production layouts
 * and never mutates app state. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*SummaryRequestVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class SummaryRequestVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(SummaryVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(SummaryVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(SummaryVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(SummaryVariantId.CONSOLE)

    /** Walks the matrix in one activity so Robolectric pays setup once per variant. */
    private fun captureMatrix(variant: SummaryVariantId) {
        compose.pauseVariantClock()

        val first = SummaryRequestFixtures.screenshotMatrix.first()
        val applyState = compose.renderSummaryVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        SummaryRequestFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureSummaryRequestVariant(variant, fixture.id)
        }

        val root = summaryScreenshotRoot(SummaryScreenshotSections.REQUEST)
        assertTrue(
            "Expected ${SummaryRequestFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == SummaryRequestFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
