package com.shary.app.ui.screens.field.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.field.variants.harness.FieldsFixtures
import com.shary.app.ui.screens.field.variants.harness.FieldsVariantId
import com.shary.app.ui.screens.field.variants.harness.advanceFrames
import com.shary.app.ui.screens.field.variants.harness.captureFieldsVariant
import com.shary.app.ui.screens.field.variants.harness.fieldsScreenshotRoot
import com.shary.app.ui.screens.field.variants.harness.renderFieldsVariant
import com.shary.app.ui.screens.field.variants.harness.setupScreenshotClock
import com.shary.app.ui.screens.variants.harness.applyVariantState
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders every Fields variant across the shared fixture matrix on the JVM and
 * writes PNGs under `app/build/reports/screenshots/fields/<variant>/`.
 *
 * This class is test infrastructure only: it never touches production layouts
 * and never mutates app state. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*FieldsVariantScreenshotTest"`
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
class FieldsVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(FieldsVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(FieldsVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(FieldsVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(FieldsVariantId.CONSOLE)

    /**
     * Walks the matrix in one activity so Robolectric pays the activity set-up
     * cost once per variant. The clock is paused so the loading shimmer cannot
     * keep the test permanently busy.
     */
    private fun captureMatrix(variant: FieldsVariantId) {
        compose.setupScreenshotClock()

        val first = FieldsFixtures.screenshotMatrix.first()
        val applyState = compose.renderFieldsVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceFrames()

        val written = mutableListOf<File>()
        FieldsFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureFieldsVariant(variant, fixture.id)
        }

        val root = fieldsScreenshotRoot()
        assertTrue(
            "Expected ${FieldsFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == FieldsFixtures.screenshotMatrix.size
        )
        assertTrue(
            "Screenshot root $root does not exist",
            root.isDirectory
        )
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
