package com.shary.app.ui.screens.request.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.harness.RequestsFixtures
import com.shary.app.ui.screens.request.variants.harness.RequestsVariantControls
import com.shary.app.ui.screens.request.variants.harness.RequestsVariantId
import com.shary.app.ui.screens.request.variants.harness.assertRequestsAction
import com.shary.app.ui.screens.request.variants.harness.renderRequestsVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Requests variants dispatch the
 * same [RequestsAction]s. Controls are found through the text/content
 * descriptions the production layouts already expose; see
 * [RequestsVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class RequestsVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<RequestsAction>()

    private fun render(
        variant: RequestsVariantId,
        state: RequestsUiState = RequestsFixtures.receivedPopulated.state
    ): (RequestsUiState) -> Unit {
        val applyState = compose.renderRequestsVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
        return applyState
    }

    // region Mode switch

    @Test
    fun baselineModeSwitchDispatchesModeSelected() {
        render(RequestsVariantId.BASELINE)
        RequestsVariantControls.selectModeTab(compose, RequestsVariantId.BASELINE)
        assertModeSelected("Baseline Sent tab")
    }

    @Test
    fun ledgerModeSwitchDispatchesModeSelected() {
        render(RequestsVariantId.LEDGER)
        RequestsVariantControls.selectModeTab(compose, RequestsVariantId.LEDGER)
        assertModeSelected("Ledger SENT tab")
    }

    @Test
    fun canvasModeSwitchDispatchesModeSelected() {
        render(RequestsVariantId.CANVAS)
        RequestsVariantControls.selectModeTab(compose, RequestsVariantId.CANVAS)
        assertModeSelected("Canvas Sent tab")
    }

    @Test
    fun consoleModeSwitchDispatchesModeSelected() {
        render(RequestsVariantId.CONSOLE)
        RequestsVariantControls.selectModeTab(compose, RequestsVariantId.CONSOLE)
        assertModeSelected("Console SENT tab")
    }

    private fun assertModeSelected(control: String) {
        assertRequestsAction(
            actions,
            RequestsAction.ModeSelected(RequestsListMode.SENT),
            control
        )
    }

    // endregion

    // region Row selection

    @Test
    fun baselineRowSelectionDispatchesSelectionToggled() {
        render(RequestsVariantId.BASELINE)
        RequestsVariantControls.firstRowToggle(compose).performClick()
        assertSelectionToggled("Baseline row toggle")
    }

    @Test
    fun ledgerRowSelectionDispatchesSelectionToggled() {
        render(RequestsVariantId.LEDGER)
        RequestsVariantControls.firstRowToggle(compose).performClick()
        assertSelectionToggled("Ledger row toggle")
    }

    @Test
    fun canvasRowSelectionDispatchesSelectionToggled() {
        render(RequestsVariantId.CANVAS)
        RequestsVariantControls.firstRowToggle(compose).performClick()
        assertSelectionToggled("Canvas row toggle")
    }

    @Test
    fun consoleRowSelectionDispatchesSelectionToggled() {
        render(RequestsVariantId.CONSOLE)
        RequestsVariantControls.firstRowToggle(compose).performClick()
        assertSelectionToggled("Console row toggle")
    }

    private fun assertSelectionToggled(control: String) {
        val action = actions.singleOrNull()
        assertTrue(
            "$control should dispatch exactly one SelectionToggled, got $actions",
            action is RequestsAction.SelectionToggled
        )
        assertEquals(
            RequestsFixtures.FIRST_RECEIVED_ID,
            (action as RequestsAction.SelectionToggled).requestId
        )
    }

    // endregion

    // region Dock primary

    @Test
    fun baselineDockPrimaryDispatchesDockPrimaryClicked() {
        render(RequestsVariantId.BASELINE, RequestsFixtures.activeReceivedSelection.state)
        RequestsVariantControls.dockPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.DockPrimaryClicked, "Baseline dock primary")
    }

    @Test
    fun ledgerDockPrimaryDispatchesDockPrimaryClicked() {
        render(RequestsVariantId.LEDGER, RequestsFixtures.activeReceivedSelection.state)
        RequestsVariantControls.dockPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.DockPrimaryClicked, "Ledger dock primary")
    }

    @Test
    fun canvasDockPrimaryDispatchesDockPrimaryClicked() {
        render(RequestsVariantId.CANVAS, RequestsFixtures.activeReceivedSelection.state)
        RequestsVariantControls.dockPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.DockPrimaryClicked, "Canvas dock primary")
    }

    @Test
    fun consoleDockPrimaryDispatchesDockPrimaryClicked() {
        render(RequestsVariantId.CONSOLE, RequestsFixtures.activeReceivedSelection.state)
        RequestsVariantControls.dockPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.DockPrimaryClicked, "Console dock primary")
    }

    // endregion

    // region Shelf primary

    @Test
    fun baselineShelfPrimaryDispatchesShelfPrimaryClicked() {
        render(RequestsVariantId.BASELINE)
        RequestsVariantControls.shelfPrimary(compose).performClick()
        assertRequestsAction(
            actions,
            RequestsAction.ShelfPrimaryClicked,
            "Baseline shelf primary"
        )
    }

    @Test
    fun ledgerShelfPrimaryDispatchesShelfPrimaryClicked() {
        render(RequestsVariantId.LEDGER)
        RequestsVariantControls.shelfPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.ShelfPrimaryClicked, "Ledger shelf primary")
    }

    @Test
    fun canvasShelfPrimaryDispatchesShelfPrimaryClicked() {
        render(RequestsVariantId.CANVAS)
        RequestsVariantControls.shelfPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.ShelfPrimaryClicked, "Canvas shelf primary")
    }

    @Test
    fun consoleShelfPrimaryDispatchesShelfPrimaryClicked() {
        render(RequestsVariantId.CONSOLE)
        RequestsVariantControls.shelfPrimary(compose).performClick()
        assertRequestsAction(actions, RequestsAction.ShelfPrimaryClicked, "Console shelf primary")
    }

    // endregion

    // region Cloud inbox

    @Test
    fun baselineCloudInboxDispatchesCloudInboxClicked() {
        render(RequestsVariantId.BASELINE)
        RequestsVariantControls.cloudInbox(compose, RequestsVariantId.BASELINE).performClick()
        assertRequestsAction(
            actions,
            RequestsAction.CloudInboxClicked,
            "Baseline cloud inbox"
        )
    }

    @Test
    fun ledgerCloudInboxDispatchesCloudInboxClicked() {
        render(RequestsVariantId.LEDGER)
        RequestsVariantControls.cloudInbox(compose, RequestsVariantId.LEDGER).performClick()
        assertRequestsAction(actions, RequestsAction.CloudInboxClicked, "Ledger cloud inbox")
    }

    @Test
    fun canvasCloudInboxDispatchesCloudInboxClicked() {
        render(RequestsVariantId.CANVAS)
        RequestsVariantControls.cloudInbox(compose, RequestsVariantId.CANVAS).performClick()
        assertRequestsAction(actions, RequestsAction.CloudInboxClicked, "Canvas cloud inbox")
    }

    @Test
    fun consoleCloudInboxDispatchesCloudInboxClicked() {
        render(RequestsVariantId.CONSOLE)
        RequestsVariantControls.cloudInbox(compose, RequestsVariantId.CONSOLE).performClick()
        assertRequestsAction(actions, RequestsAction.CloudInboxClicked, "Console cloud inbox")
    }

    // endregion
}
