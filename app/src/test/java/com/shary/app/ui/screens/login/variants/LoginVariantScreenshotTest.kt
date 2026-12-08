package com.shary.app.ui.screens.login.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.shary.app.ui.screens.login.variants.harness.LoginFixtures
import com.shary.app.ui.screens.login.variants.harness.LoginVariantId
import com.shary.app.ui.screens.login.variants.harness.captureLoginVariant
import com.shary.app.ui.screens.login.variants.harness.loginScreenshotRoot
import com.shary.app.ui.screens.login.variants.harness.renderLoginVariant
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
 * Renders every Sign-in variant across the shared fixture matrix on the JVM and
 * writes PNGs under `app/build/reports/screenshots/login/<variant>/`.
 *
 * This class is test infrastructure only. Run it with:
 *
 * `.\gradlew.bat :app:testDebugUnitTest --tests "*LoginVariantScreenshotTest"`
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class LoginVariantScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun baselineScreenshotMatrix() = captureMatrix(LoginVariantId.BASELINE)

    @Test
    fun ledgerScreenshotMatrix() = captureMatrix(LoginVariantId.LEDGER)

    @Test
    fun canvasScreenshotMatrix() = captureMatrix(LoginVariantId.CANVAS)

    @Test
    fun consoleScreenshotMatrix() = captureMatrix(LoginVariantId.CONSOLE)

    /** Walks the matrix in one activity so Robolectric pays setup once per variant. */
    private fun captureMatrix(variant: LoginVariantId) {
        compose.pauseVariantClock()

        val first = LoginFixtures.screenshotMatrix.first()
        val applyState = compose.renderLoginVariant(
            variant = variant,
            initialState = first.state
        )
        compose.advanceVariantFrames()

        val written = mutableListOf<File>()
        LoginFixtures.screenshotMatrix.forEach { fixture ->
            compose.applyVariantState { applyState(fixture.state) }
            written += compose.captureLoginVariant(variant, fixture.id)
        }

        val root = loginScreenshotRoot()
        assertTrue(
            "Expected ${LoginFixtures.screenshotMatrix.size} screenshots for " +
                "${variant.displayName}, wrote ${written.size}",
            written.size == LoginFixtures.screenshotMatrix.size
        )
        assertTrue("Screenshot root $root does not exist", root.isDirectory)
        written.forEach { file ->
            assertTrue("Missing generated screenshot ${file.path}", file.isFile)
        }
    }
}
