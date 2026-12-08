package com.shary.app.ui.screens.summary.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.harness.SummaryFixtures
import com.shary.app.ui.screens.summary.variants.harness.SummaryVariantControls
import com.shary.app.ui.screens.summary.variants.harness.SummaryVariantId
import com.shary.app.ui.screens.summary.variants.harness.assertSummaryAction
import com.shary.app.ui.screens.summary.variants.harness.renderSummaryVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four field-value review variants
 * dispatch the same [SummaryAction]s. Controls are found through the text and
 * content descriptions the production layouts already expose; see
 * [SummaryVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class SummaryFieldVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<SummaryAction>()

    private fun render(
        variant: SummaryVariantId,
        state: SummaryUiState = SummaryFixtures.cloudReady.state
    ) {
        compose.renderSummaryVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
    }

    // region Back

    @Test
    fun baselineBackDispatchesBackRequested() {
        render(SummaryVariantId.BASELINE)
        SummaryVariantControls.back(compose).performClick()
        assertSummaryAction(actions, SummaryAction.BackRequested, "Baseline back")
    }

    @Test
    fun ledgerBackDispatchesBackRequested() {
        render(SummaryVariantId.LEDGER)
        SummaryVariantControls.back(compose).performClick()
        assertSummaryAction(actions, SummaryAction.BackRequested, "Ledger back")
    }

    @Test
    fun canvasBackDispatchesBackRequested() {
        render(SummaryVariantId.CANVAS)
        SummaryVariantControls.back(compose).performClick()
        assertSummaryAction(actions, SummaryAction.BackRequested, "Canvas back")
    }

    @Test
    fun consoleBackDispatchesBackRequested() {
        render(SummaryVariantId.CONSOLE)
        SummaryVariantControls.back(compose).performClick()
        assertSummaryAction(actions, SummaryAction.BackRequested, "Console back")
    }

    // endregion

    // region Method selection

    @Test
    fun baselineEmailMethodDispatchesMethodSelected() {
        render(SummaryVariantId.BASELINE)
        SummaryVariantControls.method(compose, "Email").performClick()
        assertEmailMethodSelected("Baseline email method")
    }

    @Test
    fun ledgerEmailMethodDispatchesMethodSelected() {
        render(SummaryVariantId.LEDGER)
        SummaryVariantControls.method(compose, "Email").performClick()
        assertEmailMethodSelected("Ledger email method")
    }

    @Test
    fun canvasEmailMethodDispatchesMethodSelected() {
        render(SummaryVariantId.CANVAS)
        SummaryVariantControls.method(compose, "Email").performClick()
        assertEmailMethodSelected("Canvas email method")
    }

    @Test
    fun consoleEmailMethodDispatchesMethodSelected() {
        render(SummaryVariantId.CONSOLE)
        SummaryVariantControls.method(compose, "Email").performClick()
        assertEmailMethodSelected("Console email method")
    }

    private fun assertEmailMethodSelected(control: String) {
        assertSummaryAction(
            actions,
            SummaryAction.MethodSelected(SummaryMethodKind.EMAIL),
            control
        )
    }

    // endregion

    // region Disabled method

    @Test
    fun baselineDisabledCloudCardDispatchesDisabledMethodClicked() {
        render(SummaryVariantId.BASELINE, SummaryFixtures.deliveryReceipt.state)
        SummaryVariantControls.method(compose, "Cloud").performClick()
        assertDisabledCloud("Baseline disabled cloud card")
    }

    @Test
    fun ledgerDisabledCloudCardDispatchesDisabledMethodClicked() {
        render(SummaryVariantId.LEDGER, SummaryFixtures.deliveryReceipt.state)
        SummaryVariantControls.method(compose, "Cloud").performClick()
        assertDisabledCloud("Ledger disabled cloud card")
    }

    @Test
    fun canvasDisabledCloudCardDispatchesDisabledMethodClicked() {
        render(SummaryVariantId.CANVAS, SummaryFixtures.deliveryReceipt.state)
        SummaryVariantControls.method(compose, "Cloud").performClick()
        assertDisabledCloud("Canvas disabled cloud card")
    }

    @Test
    fun consoleDisabledCloudCardDispatchesDisabledMethodClicked() {
        render(SummaryVariantId.CONSOLE, SummaryFixtures.deliveryReceipt.state)
        SummaryVariantControls.method(compose, "Cloud").performClick()
        assertDisabledCloud("Console disabled cloud card")
    }

    private fun assertDisabledCloud(control: String) {
        assertSummaryAction(
            actions,
            SummaryAction.DisabledMethodClicked(SummaryMethodKind.CLOUD),
            control
        )
    }

    // endregion

    // region Unlock sensitive fields

    @Test
    fun baselineUnlockSensitiveDispatchesUnlockRequested() {
        render(SummaryVariantId.BASELINE, SummaryFixtures.sensitiveLocked.state)
        SummaryVariantControls.unlockSensitive(compose).performClick()
        assertSummaryAction(
            actions,
            SummaryAction.UnlockSensitiveRequested,
            "Baseline unlock sensitive"
        )
    }

    @Test
    fun ledgerUnlockSensitiveDispatchesUnlockRequested() {
        render(SummaryVariantId.LEDGER, SummaryFixtures.sensitiveLocked.state)
        SummaryVariantControls.unlockSensitive(compose).performClick()
        assertSummaryAction(
            actions,
            SummaryAction.UnlockSensitiveRequested,
            "Ledger unlock sensitive"
        )
    }

    @Test
    fun canvasUnlockSensitiveDispatchesUnlockRequested() {
        render(SummaryVariantId.CANVAS, SummaryFixtures.sensitiveLocked.state)
        SummaryVariantControls.unlockSensitive(compose).performClick()
        assertSummaryAction(
            actions,
            SummaryAction.UnlockSensitiveRequested,
            "Canvas unlock sensitive"
        )
    }

    @Test
    fun consoleUnlockSensitiveDispatchesUnlockRequested() {
        render(SummaryVariantId.CONSOLE, SummaryFixtures.sensitiveLocked.state)
        SummaryVariantControls.unlockSensitive(compose).performClick()
        assertSummaryAction(
            actions,
            SummaryAction.UnlockSensitiveRequested,
            "Console unlock sensitive"
        )
    }

    // endregion

    // region Primary action

    @Test
    fun baselinePrimaryDispatchesPrimaryClicked() {
        render(SummaryVariantId.BASELINE)
        SummaryVariantControls.primary(compose, SummaryFixtures.CLOUD_PRIMARY_LABEL).performClick()
        assertSummaryAction(actions, SummaryAction.PrimaryClicked, "Baseline primary")
    }

    @Test
    fun ledgerPrimaryDispatchesPrimaryClicked() {
        render(SummaryVariantId.LEDGER)
        SummaryVariantControls.primary(compose, SummaryFixtures.CLOUD_PRIMARY_LABEL).performClick()
        assertSummaryAction(actions, SummaryAction.PrimaryClicked, "Ledger primary")
    }

    @Test
    fun canvasPrimaryDispatchesPrimaryClicked() {
        render(SummaryVariantId.CANVAS)
        SummaryVariantControls.primary(compose, SummaryFixtures.CLOUD_PRIMARY_LABEL).performClick()
        assertSummaryAction(actions, SummaryAction.PrimaryClicked, "Canvas primary")
    }

    @Test
    fun consolePrimaryDispatchesPrimaryClicked() {
        render(SummaryVariantId.CONSOLE)
        SummaryVariantControls.primary(compose, SummaryFixtures.CLOUD_PRIMARY_LABEL).performClick()
        assertSummaryAction(actions, SummaryAction.PrimaryClicked, "Console primary")
    }

    // endregion
}
