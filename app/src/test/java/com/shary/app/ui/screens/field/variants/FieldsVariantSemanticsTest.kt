package com.shary.app.ui.screens.field.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.harness.FieldsFixtures
import com.shary.app.ui.screens.field.variants.harness.FieldsVariantControls
import com.shary.app.ui.screens.field.variants.harness.FieldsVariantId
import com.shary.app.ui.screens.field.variants.harness.assertSingleAction
import com.shary.app.ui.screens.field.variants.harness.renderFieldsVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Fields variants dispatch the same
 * [FieldsAction]s. Controls are found through the text/content descriptions the
 * production layouts already expose; see [FieldsVariantControls] for the known
 * selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class FieldsVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<FieldsAction>()

    private fun render(
        variant: FieldsVariantId,
        state: FieldsUiState = FieldsFixtures.populated.state
    ): (FieldsUiState) -> Unit {
        val applyState = compose.renderFieldsVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
        return applyState
    }

    /**
     * Baseline opens its sort menu through [FieldsAction.SortMenuToggled], so the
     * harness mirrors the presenter by feeding the expanded flag back into state.
     * Ledger/Canvas/Console keep menu visibility in local layout state.
     */
    private fun renderWithSortMenuWiring(variant: FieldsVariantId) {
        val state = FieldsFixtures.populated.state
        var applyState: ((FieldsUiState) -> Unit)? = null
        applyState = compose.renderFieldsVariant(
            variant = variant,
            initialState = state,
            onAction = { action ->
                actions += action
                if (action is FieldsAction.SortMenuToggled) {
                    applyState?.invoke(state.copy(sort = state.sort.copy(expanded = true)))
                }
            }
        )
        compose.waitForIdle()
    }

    // region Add field

    @Test
    fun baselineAddFieldDispatchesAddFieldRequested() {
        render(FieldsVariantId.BASELINE)
        FieldsVariantControls.addField(compose).performClick()
        assertSingleAction(actions, FieldsAction.AddFieldRequested, "Baseline Add field")
    }

    @Test
    fun ledgerAddFieldDispatchesAddFieldRequested() {
        render(FieldsVariantId.LEDGER)
        FieldsVariantControls.addField(compose).performClick()
        assertSingleAction(actions, FieldsAction.AddFieldRequested, "Ledger Add field")
    }

    @Test
    fun canvasAddFieldDispatchesAddFieldRequested() {
        render(FieldsVariantId.CANVAS)
        FieldsVariantControls.addField(compose).performClick()
        assertSingleAction(actions, FieldsAction.AddFieldRequested, "Canvas Add field")
    }

    @Test
    fun consoleAddFieldDispatchesAddFieldRequested() {
        render(FieldsVariantId.CONSOLE)
        FieldsVariantControls.addField(compose).performClick()
        assertSingleAction(actions, FieldsAction.AddFieldRequested, "Console Add field")
    }

    // endregion

    // region Cloud inbox

    @Test
    fun baselineCloudInboxDispatchesCloudInboxRequested() {
        render(FieldsVariantId.BASELINE)
        FieldsVariantControls.cloudInbox(compose, FieldsVariantId.BASELINE).performClick()
        assertSingleAction(actions, FieldsAction.CloudInboxRequested, "Baseline Cloud inbox")
    }

    @Test
    fun ledgerCloudInboxDispatchesCloudInboxRequested() {
        render(FieldsVariantId.LEDGER)
        FieldsVariantControls.cloudInbox(compose, FieldsVariantId.LEDGER).performClick()
        assertSingleAction(actions, FieldsAction.CloudInboxRequested, "Ledger Cloud inbox")
    }

    @Test
    fun canvasCloudInboxDispatchesCloudInboxRequested() {
        render(FieldsVariantId.CANVAS)
        FieldsVariantControls.cloudInbox(compose, FieldsVariantId.CANVAS).performClick()
        assertSingleAction(actions, FieldsAction.CloudInboxRequested, "Canvas Cloud inbox")
    }

    @Test
    fun consoleCloudInboxDispatchesCloudInboxRequested() {
        render(FieldsVariantId.CONSOLE)
        FieldsVariantControls.cloudInbox(compose, FieldsVariantId.CONSOLE).performClick()
        assertSingleAction(actions, FieldsAction.CloudInboxRequested, "Console Cloud inbox")
    }

    // endregion

    // region Tag filter

    @Test
    fun baselineTagFilterDispatchesTagFilterChanged() {
        render(FieldsVariantId.BASELINE)
        FieldsVariantControls.tagFilter(compose).performClick()
        assertSingleAction(
            actions,
            FieldsAction.TagFilterChanged(FieldsFixtures.FILTER_ONLY),
            "Baseline tag filter"
        )
    }

    @Test
    fun ledgerTagFilterDispatchesTagFilterChanged() {
        render(FieldsVariantId.LEDGER)
        FieldsVariantControls.tagFilter(compose).performClick()
        assertSingleAction(
            actions,
            FieldsAction.TagFilterChanged(FieldsFixtures.FILTER_ONLY),
            "Ledger tag filter"
        )
    }

    @Test
    fun canvasTagFilterDispatchesTagFilterChanged() {
        render(FieldsVariantId.CANVAS)
        FieldsVariantControls.tagFilter(compose).performClick()
        assertSingleAction(
            actions,
            FieldsAction.TagFilterChanged(FieldsFixtures.FILTER_ONLY),
            "Canvas tag filter"
        )
    }

    @Test
    fun consoleTagFilterDispatchesTagFilterChanged() {
        render(FieldsVariantId.CONSOLE)
        FieldsVariantControls.tagFilter(compose).performClick()
        assertSingleAction(
            actions,
            FieldsAction.TagFilterChanged(FieldsFixtures.FILTER_ONLY),
            "Console tag filter"
        )
    }

    // endregion

    // region Selection toggle

    @Test
    fun baselineSelectionToggleDispatchesSelectionToggled() {
        render(FieldsVariantId.BASELINE, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun ledgerSelectionToggleDispatchesSelectionToggled() {
        render(FieldsVariantId.LEDGER, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun canvasSelectionToggleDispatchesSelectionToggled() {
        render(FieldsVariantId.CANVAS, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun consoleSelectionToggleDispatchesSelectionToggled() {
        render(FieldsVariantId.CONSOLE, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    private fun assertSelectionToggled() {
        val action = actions.singleOrNull()
        assertTrue(
            "Expected exactly one SelectionToggled action, got $actions",
            action is FieldsAction.SelectionToggled
        )
        assertEquals(
            FieldsFixtures.FIRST_ROW_KEY,
            (action as FieldsAction.SelectionToggled).key
        )
    }

    // endregion

    // region Clear selection

    @Test
    fun baselineClearSelectionDispatchesSelectionCleared() {
        render(FieldsVariantId.BASELINE, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.clearSelection(compose, FieldsVariantId.BASELINE).performClick()
        assertSingleAction(actions, FieldsAction.SelectionCleared, "Baseline clear selection")
    }

    @Test
    fun ledgerClearSelectionDispatchesSelectionCleared() {
        render(FieldsVariantId.LEDGER, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.clearSelection(compose, FieldsVariantId.LEDGER).performClick()
        assertSingleAction(actions, FieldsAction.SelectionCleared, "Ledger clear selection")
    }

    @Test
    fun canvasClearSelectionDispatchesSelectionCleared() {
        render(FieldsVariantId.CANVAS, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.clearSelection(compose, FieldsVariantId.CANVAS).performClick()
        assertSingleAction(actions, FieldsAction.SelectionCleared, "Canvas clear selection")
    }

    @Test
    fun consoleClearSelectionDispatchesSelectionCleared() {
        render(FieldsVariantId.CONSOLE, FieldsFixtures.oneSelected.state)
        FieldsVariantControls.clearSelection(compose, FieldsVariantId.CONSOLE).performClick()
        assertSingleAction(actions, FieldsAction.SelectionCleared, "Console clear selection")
    }

    // endregion

    // region Sort option

    @Test
    fun baselineSortOptionDispatchesSortOptionSelected() {
        renderWithSortMenuWiring(FieldsVariantId.BASELINE)
        FieldsVariantControls.sortTrigger(compose).performClick()
        compose.waitForIdle()
        FieldsVariantControls.sortOption(compose).performClick()
        assertSortOptionSelected(expectedMenuToggle = true)
    }

    @Test
    fun ledgerSortOptionDispatchesSortOptionSelected() {
        renderWithSortMenuWiring(FieldsVariantId.LEDGER)
        FieldsVariantControls.sortTrigger(compose).performClick()
        compose.waitForIdle()
        FieldsVariantControls.sortOption(compose).performClick()
        assertSortOptionSelected(expectedMenuToggle = false)
    }

    @Test
    fun canvasSortOptionDispatchesSortOptionSelected() {
        renderWithSortMenuWiring(FieldsVariantId.CANVAS)
        FieldsVariantControls.sortTrigger(compose).performClick()
        compose.waitForIdle()
        FieldsVariantControls.sortOption(compose).performClick()
        assertSortOptionSelected(expectedMenuToggle = false)
    }

    @Test
    fun consoleSortOptionDispatchesSortOptionSelected() {
        renderWithSortMenuWiring(FieldsVariantId.CONSOLE)
        FieldsVariantControls.sortTrigger(compose).performClick()
        compose.waitForIdle()
        FieldsVariantControls.sortOption(compose).performClick()
        assertSortOptionSelected(expectedMenuToggle = false)
    }

    private fun assertSortOptionSelected(expectedMenuToggle: Boolean) {
        assertEquals(
            "Expected the last action to be the selected sort option, got $actions",
            FieldsAction.SortOptionSelected(FieldsFixtures.SORT_OPTION_PARAMETER),
            actions.last()
        )
        if (expectedMenuToggle) {
            assertTrue(
                "Baseline should request the menu toggle through state, got $actions",
                actions.contains(FieldsAction.SortMenuToggled)
            )
        } else {
            assertFalse(
                "Variant keeps menu visibility local and must not dispatch SortMenuToggled, got $actions",
                actions.contains(FieldsAction.SortMenuToggled)
            )
        }
    }

    // endregion
}
