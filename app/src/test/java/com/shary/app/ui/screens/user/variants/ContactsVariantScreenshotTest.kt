package com.shary.app.ui.screens.user.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.user.variants.harness.ContactsFixtures
import com.shary.app.ui.screens.user.variants.harness.ContactsVariantId
import com.shary.app.ui.screens.user.variants.harness.captureContactsVariant
import com.shary.app.ui.screens.user.variants.harness.contactsScreenshotRoot
import com.shary.app.ui.screens.user.variants.harness.renderContactsVariant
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
 * Renders every Contacts variant across the shared fixture matrix on the JVM and
 * writes PNGs under `app/build/reports/screenshots/contacts/<variant>/`.
 *
 * This class is test infrastructure only: it never touches production layouts
 * and never mutates app state. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*ContactsVariantScreenshotTest"`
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
class ContactsVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(ContactsVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(ContactsVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(ContactsVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(ContactsVariantId.CONSOLE)

    /**
     * Walks the matrix in one activity so Robolectric pays the activity set-up
     * cost once per variant. The clock is paused so the loading shimmer cannot
     * keep the test permanently busy.
     */
    private fun captureMatrix(variant: ContactsVariantId) {
        compose.pauseVariantClock()

        val first = ContactsFixtures.screenshotMatrix.first()
        val applyState = compose.renderContactsVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        ContactsFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureContactsVariant(variant, fixture.id)
        }

        val root = contactsScreenshotRoot()
        assertTrue(
            "Expected ${ContactsFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == ContactsFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
