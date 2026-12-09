package com.shary.app.ui.screens.settings.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.settings.variants.harness.SettingsFixtures
import com.shary.app.ui.screens.settings.variants.harness.SettingsVariantId
import com.shary.app.ui.screens.settings.variants.harness.captureSettingsVariant
import com.shary.app.ui.screens.settings.variants.harness.renderSettingsVariant
import com.shary.app.ui.screens.settings.variants.harness.settingsScreenshotRoot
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
 * Renders every Settings variant across the shared fixture matrix on the JVM
 * and writes PNGs under `app/build/reports/screenshots/settings/<variant>/`.
 *
 * This class is test infrastructure only. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*SettingsVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class SettingsVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(SettingsVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(SettingsVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(SettingsVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(SettingsVariantId.CONSOLE)

    /** Walks the matrix in one activity so Robolectric pays setup once per variant. */
    private fun captureMatrix(variant: SettingsVariantId) {
        compose.pauseVariantClock()

        val first = SettingsFixtures.screenshotMatrix.first()
        val applyState = compose.renderSettingsVariant(
            variant = variant,
            initialState = first.renderState
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        SettingsFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.renderState) }
            written += compose.captureSettingsVariant(variant, fixture.id)
        }

        val root = settingsScreenshotRoot()
        assertTrue(
            "Expected ${SettingsFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == SettingsFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
