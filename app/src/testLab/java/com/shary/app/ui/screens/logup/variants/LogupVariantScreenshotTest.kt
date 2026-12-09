package com.shary.app.ui.screens.logup.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.logup.variants.harness.LogupFixtures
import com.shary.app.ui.screens.logup.variants.harness.LogupVariantId
import com.shary.app.ui.screens.logup.variants.harness.captureLogupVariant
import com.shary.app.ui.screens.logup.variants.harness.logupScreenshotRoot
import com.shary.app.ui.screens.logup.variants.harness.renderLogupVariant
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
 * Renders every Create-account variant across the shared fixture matrix on the
 * JVM and writes PNGs under `app/build/reports/screenshots/logup/<variant>/`.
 *
 * This class is test infrastructure only. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*LogupVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class LogupVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(LogupVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(LogupVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(LogupVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(LogupVariantId.CONSOLE)

    /** Walks the matrix in one activity so Robolectric pays setup once per variant. */
    private fun captureMatrix(variant: LogupVariantId) {
        compose.pauseVariantClock()

        val first = LogupFixtures.screenshotMatrix.first()
        val applyState = compose.renderLogupVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        LogupFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureLogupVariant(variant, fixture.id)
        }

        val root = logupScreenshotRoot()
        assertTrue(
            "Expected ${LogupFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == LogupFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
