package com.shary.app.ui.screens.settings.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsChoiceGroup
import com.shary.app.ui.screens.settings.contract.SettingsToggle
import com.shary.app.ui.screens.settings.variants.harness.SettingsFixtures
import com.shary.app.ui.screens.settings.variants.harness.SettingsVariantControls
import com.shary.app.ui.screens.settings.variants.harness.SettingsVariantId
import com.shary.app.ui.screens.settings.variants.harness.SettingsVariantRenderState
import com.shary.app.ui.screens.settings.variants.harness.assertSettingsAction
import com.shary.app.ui.screens.settings.variants.harness.renderSettingsVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Settings variants dispatch the
 * same [SettingsAction]s. Controls are found through the labels and content
 * descriptions the production layouts already expose; see
 * [SettingsVariantControls] for the known selector gaps.
 *
 * Every test renders the real presenter output, so the assertions also lock the
 * presenter-to-contract row ids and ordering that the selectors depend on.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class SettingsVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<SettingsAction>()

    private fun render(
        variant: SettingsVariantId,
        state: SettingsVariantRenderState = SettingsFixtures.semanticsState
    ) {
        compose.renderSettingsVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
    }

    // region Back

    @Test
    fun baselineBackDispatchesBack() {
        render(SettingsVariantId.BASELINE)
        SettingsVariantControls.back(compose).performClick()
        assertSettingsAction(actions, SettingsAction.Back, "Baseline back")
    }

    @Test
    fun ledgerBackDispatchesBack() {
        render(SettingsVariantId.LEDGER)
        SettingsVariantControls.back(compose).performClick()
        assertSettingsAction(actions, SettingsAction.Back, "Ledger back")
    }

    @Test
    fun canvasBackDispatchesBack() {
        render(SettingsVariantId.CANVAS)
        SettingsVariantControls.back(compose).performClick()
        assertSettingsAction(actions, SettingsAction.Back, "Canvas back")
    }

    @Test
    fun consoleBackDispatchesBack() {
        render(SettingsVariantId.CONSOLE)
        SettingsVariantControls.back(compose).performClick()
        assertSettingsAction(actions, SettingsAction.Back, "Console back")
    }

    // endregion

    // region Open connectors

    @Test
    fun baselineOpenConnectorsDispatchesOpenConnectors() {
        render(SettingsVariantId.BASELINE)
        SettingsVariantControls.action(compose, OPEN_CONNECTORS_LABEL).performScrollTo().performClick()
        assertSettingsAction(actions, SettingsAction.OpenConnectors, "Baseline open connectors")
    }

    @Test
    fun ledgerOpenConnectorsDispatchesOpenConnectors() {
        render(SettingsVariantId.LEDGER)
        SettingsVariantControls.action(compose, OPEN_CONNECTORS_LABEL).performScrollTo().performClick()
        assertSettingsAction(actions, SettingsAction.OpenConnectors, "Ledger open connectors")
    }

    @Test
    fun canvasOpenConnectorsDispatchesOpenConnectors() {
        render(SettingsVariantId.CANVAS)
        SettingsVariantControls.action(compose, OPEN_CONNECTORS_LABEL).performScrollTo().performClick()
        assertSettingsAction(actions, SettingsAction.OpenConnectors, "Canvas open connectors")
    }

    @Test
    fun consoleOpenConnectorsDispatchesOpenConnectors() {
        render(SettingsVariantId.CONSOLE)
        SettingsVariantControls.action(compose, OPEN_CONNECTORS_LABEL).performScrollTo().performClick()
        assertSettingsAction(actions, SettingsAction.OpenConnectors, "Console open connectors")
    }

    // endregion

    // region Toggle

    @Test
    fun baselineFirstToggleDispatchesSetToggle() {
        render(SettingsVariantId.BASELINE)
        SettingsVariantControls.firstToggle(compose).performScrollTo().performClick()
        assertRememberEmailDisabled("Baseline first toggle")
    }

    @Test
    fun ledgerFirstToggleDispatchesSetToggle() {
        render(SettingsVariantId.LEDGER)
        SettingsVariantControls.firstToggle(compose).performScrollTo().performClick()
        assertRememberEmailDisabled("Ledger first toggle")
    }

    @Test
    fun canvasFirstToggleDispatchesSetToggle() {
        render(SettingsVariantId.CANVAS)
        SettingsVariantControls.firstToggle(compose).performScrollTo().performClick()
        assertRememberEmailDisabled("Canvas first toggle")
    }

    @Test
    fun consoleFirstToggleDispatchesSetToggle() {
        render(SettingsVariantId.CONSOLE)
        SettingsVariantControls.firstToggle(compose).performScrollTo().performClick()
        assertRememberEmailDisabled("Console first toggle")
    }

    private fun assertRememberEmailDisabled(control: String) {
        assertSettingsAction(
            actions,
            SettingsAction.SetToggle(SettingsToggle.RememberEmailAtLogin, false),
            control
        )
    }

    // endregion

    // region Choice

    @Test
    fun baselineCloudExpiryChoiceDispatchesSelectChoice() {
        render(SettingsVariantId.BASELINE)
        SettingsVariantControls.cloudExpiryChip(compose, CLOUD_EXPIRY_14_LABEL)
            .performScrollTo()
            .performClick()
        assertCloudExpiry14("Baseline cloud expiry choice")
    }

    @Test
    fun ledgerCloudExpiryChoiceDispatchesSelectChoice() {
        render(SettingsVariantId.LEDGER)
        SettingsVariantControls.cloudExpiryChip(compose, CLOUD_EXPIRY_14_LABEL)
            .performScrollTo()
            .performClick()
        assertCloudExpiry14("Ledger cloud expiry choice")
    }

    @Test
    fun canvasCloudExpiryChoiceDispatchesSelectChoice() {
        render(SettingsVariantId.CANVAS)
        SettingsVariantControls.cloudExpiryChip(compose, CLOUD_EXPIRY_14_LABEL)
            .performScrollTo()
            .performClick()
        assertCloudExpiry14("Canvas cloud expiry choice")
    }

    @Test
    fun consoleCloudExpiryChoiceDispatchesSelectChoice() {
        render(SettingsVariantId.CONSOLE)
        SettingsVariantControls.cloudExpiryChip(compose, CLOUD_EXPIRY_14_LABEL)
            .performScrollTo()
            .performClick()
        assertCloudExpiry14("Console cloud expiry choice")
    }

    private fun assertCloudExpiry14(control: String) {
        assertSettingsAction(
            actions,
            SettingsAction.SelectChoice(SettingsChoiceGroup.CloudExpiryDays, 14),
            control
        )
    }

    // endregion

    private companion object {
        const val OPEN_CONNECTORS_LABEL = "Open Connect"
        const val CLOUD_EXPIRY_14_LABEL = "14d"
    }
}
