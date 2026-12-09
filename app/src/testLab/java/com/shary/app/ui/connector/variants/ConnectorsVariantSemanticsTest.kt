package com.shary.app.ui.connector.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.harness.ConnectorsFixtures
import com.shary.app.ui.connector.variants.harness.ConnectorsVariantControls
import com.shary.app.ui.connector.variants.harness.ConnectorsVariantId
import com.shary.app.ui.connector.variants.harness.assertConnectorsAction
import com.shary.app.ui.connector.variants.harness.renderConnectorsVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Connectors variants dispatch the
 * same [ConnectorsAction]s. Controls are found through the text and content
 * descriptions the production layouts already expose; see
 * [ConnectorsVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class ConnectorsVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<ConnectorsAction>()

    private fun render(
        variant: ConnectorsVariantId,
        state: ConnectorsUiState = ConnectorsFixtures.singleGrant.state
    ) {
        compose.renderConnectorsVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
    }

    // region Capability switch

    @Test
    fun baselineCapabilitySwitchDispatchesSetMcpEnabled() {
        render(ConnectorsVariantId.BASELINE, ConnectorsFixtures.empty.state)
        ConnectorsVariantControls.capabilitySwitch(compose).performClick()
        assertEnabled("Baseline capability switch")
    }

    @Test
    fun ledgerCapabilitySwitchDispatchesSetMcpEnabled() {
        render(ConnectorsVariantId.LEDGER, ConnectorsFixtures.empty.state)
        ConnectorsVariantControls.capabilitySwitch(compose).performClick()
        assertEnabled("Ledger capability switch")
    }

    @Test
    fun canvasCapabilitySwitchDispatchesSetMcpEnabled() {
        render(ConnectorsVariantId.CANVAS, ConnectorsFixtures.empty.state)
        ConnectorsVariantControls.capabilitySwitch(compose).performClick()
        assertEnabled("Canvas capability switch")
    }

    @Test
    fun consoleCapabilitySwitchDispatchesSetMcpEnabled() {
        render(ConnectorsVariantId.CONSOLE, ConnectorsFixtures.empty.state)
        ConnectorsVariantControls.capabilitySwitch(compose).performClick()
        assertEnabled("Console capability switch")
    }

    private fun assertEnabled(control: String) {
        assertConnectorsAction(
            actions,
            ConnectorsAction.SetMcpEnabled(true),
            control
        )
    }

    // endregion

    // region Revoke one grant

    @Test
    fun baselineRevokeGrantDispatchesRevokeGrant() {
        render(ConnectorsVariantId.BASELINE)
        ConnectorsVariantControls.revokeGrant(compose).performScrollTo().performClick()
        assertRevokeGrant("Baseline revoke grant")
    }

    @Test
    fun ledgerRevokeGrantDispatchesRevokeGrant() {
        render(ConnectorsVariantId.LEDGER)
        ConnectorsVariantControls.revokeGrant(compose).performScrollTo().performClick()
        assertRevokeGrant("Ledger revoke grant")
    }

    @Test
    fun canvasRevokeGrantDispatchesRevokeGrant() {
        render(ConnectorsVariantId.CANVAS)
        ConnectorsVariantControls.revokeGrant(compose).performScrollTo().performClick()
        assertRevokeGrant("Canvas revoke grant")
    }

    @Test
    fun consoleRevokeGrantDispatchesRevokeGrant() {
        render(ConnectorsVariantId.CONSOLE)
        ConnectorsVariantControls.revokeGrant(compose).performScrollTo().performClick()
        assertRevokeGrant("Console revoke grant")
    }

    private fun assertRevokeGrant(control: String) {
        assertConnectorsAction(
            actions,
            ConnectorsAction.RevokeGrant(ConnectorsFixtures.CLIENT_ALPHA),
            control
        )
    }

    // endregion

    // region Revoke all

    @Test
    fun baselineRevokeAllDispatchesRevokeAll() {
        render(ConnectorsVariantId.BASELINE)
        ConnectorsVariantControls.revokeAll(compose).performScrollTo().performClick()
        assertConnectorsAction(actions, ConnectorsAction.RevokeAll, "Baseline revoke all")
    }

    @Test
    fun ledgerRevokeAllDispatchesRevokeAll() {
        render(ConnectorsVariantId.LEDGER)
        ConnectorsVariantControls.revokeAll(compose).performScrollTo().performClick()
        assertConnectorsAction(actions, ConnectorsAction.RevokeAll, "Ledger revoke all")
    }

    @Test
    fun canvasRevokeAllDispatchesRevokeAll() {
        render(ConnectorsVariantId.CANVAS)
        ConnectorsVariantControls.revokeAll(compose).performScrollTo().performClick()
        assertConnectorsAction(actions, ConnectorsAction.RevokeAll, "Canvas revoke all")
    }

    @Test
    fun consoleRevokeAllDispatchesRevokeAll() {
        render(ConnectorsVariantId.CONSOLE)
        ConnectorsVariantControls.revokeAll(compose).performScrollTo().performClick()
        assertConnectorsAction(actions, ConnectorsAction.RevokeAll, "Console revoke all")
    }

    // endregion
}
