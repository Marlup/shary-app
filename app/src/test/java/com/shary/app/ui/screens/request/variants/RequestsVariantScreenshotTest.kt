package com.shary.app.ui.screens.request.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.request.variants.harness.RequestsFixtures
import com.shary.app.ui.screens.request.variants.harness.RequestsVariantId
import com.shary.app.ui.screens.request.variants.harness.captureRequestsVariant
import com.shary.app.ui.screens.request.variants.harness.renderRequestsVariant
import com.shary.app.ui.screens.request.variants.harness.requestsScreenshotRoot
import com.shary.app.ui.screens.variants.harness.applyVariantState
import com.shary.app.ui.screens.variants.harness.advanceVariantFrames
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
 * Renders every Requests variant across the shared fixture matrix on the JVM and
 * writes PNGs under `app/build/reports/screenshots/requests/<variant>/`.
 *
 * This class is test infrastructure only: it never touches production layouts
 * and never mutates app state. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*RequestsVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    // The production App initializes Firebase/Hilt; the harness only needs a
    // plain Application so rendering stays hermetic.
    application = Application::class
)
class RequestsVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(RequestsVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(RequestsVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(RequestsVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(RequestsVariantId.CONSOLE)

    /**
     * Walks the matrix in one activity so Robolectric pays the activity set-up
     * cost once per variant. The clock is paused so the animated mode switcher
     * cannot keep the test permanently busy.
     */
    private fun captureMatrix(variant: RequestsVariantId) {
        compose.pauseVariantClock()

        val first = RequestsFixtures.screenshotMatrix.first()
        val applyState = compose.renderRequestsVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        RequestsFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureRequestsVariant(variant, fixture.id)
        }

        val root = requestsScreenshotRoot()
        assertTrue(
            "Expected ${RequestsFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == RequestsFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
