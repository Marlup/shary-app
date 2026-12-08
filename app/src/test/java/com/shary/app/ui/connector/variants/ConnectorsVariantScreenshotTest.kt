package com.shary.app.ui.connector.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.connector.variants.harness.ConnectorsFixtures
import com.shary.app.ui.connector.variants.harness.ConnectorsVariantId
import com.shary.app.ui.connector.variants.harness.captureConnectorsVariant
import com.shary.app.ui.connector.variants.harness.connectorsScreenshotRoot
import com.shary.app.ui.connector.variants.harness.renderConnectorsVariant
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
 * Renders every Connectors variant across the shared fixture matrix on the JVM
 * and writes PNGs under `app/build/reports/screenshots/connectors/<variant>/`.
 *
 * This class is test infrastructure only. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*ConnectorsVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class ConnectorsVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(ConnectorsVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(ConnectorsVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(ConnectorsVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(ConnectorsVariantId.CONSOLE)

    /** Walks the matrix in one activity so Robolectric pays setup once per variant. */
    private fun captureMatrix(variant: ConnectorsVariantId) {
        compose.pauseVariantClock()

        val first = ConnectorsFixtures.screenshotMatrix.first()
        val applyState = compose.renderConnectorsVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        ConnectorsFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureConnectorsVariant(variant, fixture.id)
        }

        val root = connectorsScreenshotRoot()
        assertTrue(
            "Expected ${ConnectorsFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == ConnectorsFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
