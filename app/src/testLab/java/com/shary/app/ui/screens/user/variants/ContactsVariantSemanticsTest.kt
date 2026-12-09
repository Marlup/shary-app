package com.shary.app.ui.screens.user.variants

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.harness.ContactsFixtures
import com.shary.app.ui.screens.user.variants.harness.ContactsVariantControls
import com.shary.app.ui.screens.user.variants.harness.ContactsVariantId
import com.shary.app.ui.screens.user.variants.harness.assertContactsAction
import com.shary.app.ui.screens.user.variants.harness.renderContactsVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Proves that equivalent controls in the four Contacts variants dispatch the
 * same [ContactsAction]s. Controls are found through the text/content
 * descriptions the production layouts already expose; see
 * [ContactsVariantControls] for the known selector gaps.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = Application::class
)
class ContactsVariantSemanticsTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<ContactsAction>()

    private fun render(
        variant: ContactsVariantId,
        state: ContactsUiState = ContactsFixtures.populated.state
    ): (ContactsUiState) -> Unit {
        val applyState = compose.renderContactsVariant(
            variant = variant,
            initialState = state,
            onAction = { actions += it }
        )
        compose.waitForIdle()
        return applyState
    }

    // region Add contact

    @Test
    fun baselineAddContactDispatchesAddContactRequested() {
        render(ContactsVariantId.BASELINE)
        ContactsVariantControls.addContact(compose).performClick()
        assertContactsAction(
            actions,
            ContactsAction.AddContactRequested,
            "Baseline Add contact"
        )
    }

    @Test
    fun ledgerAddContactDispatchesAddContactRequested() {
        render(ContactsVariantId.LEDGER)
        ContactsVariantControls.addContact(compose).performClick()
        assertContactsAction(actions, ContactsAction.AddContactRequested, "Ledger Add contact")
    }

    @Test
    fun canvasAddContactDispatchesAddContactRequested() {
        render(ContactsVariantId.CANVAS)
        ContactsVariantControls.addContact(compose).performClick()
        assertContactsAction(actions, ContactsAction.AddContactRequested, "Canvas Add contact")
    }

    @Test
    fun consoleAddContactDispatchesAddContactRequested() {
        render(ContactsVariantId.CONSOLE)
        ContactsVariantControls.addContact(compose).performClick()
        assertContactsAction(actions, ContactsAction.AddContactRequested, "Console Add contact")
    }

    // endregion

    // region Tag filter

    @Test
    fun baselineTagFilterDispatchesTagFilterChanged() {
        render(ContactsVariantId.BASELINE)
        ContactsVariantControls.tagFilter(compose).performClick()
        assertTagFilterChanged("Baseline tag filter")
    }

    @Test
    fun ledgerTagFilterDispatchesTagFilterChanged() {
        render(ContactsVariantId.LEDGER)
        ContactsVariantControls.tagFilter(compose).performClick()
        assertTagFilterChanged("Ledger tag filter")
    }

    @Test
    fun canvasTagFilterDispatchesTagFilterChanged() {
        render(ContactsVariantId.CANVAS)
        ContactsVariantControls.tagFilter(compose).performClick()
        assertTagFilterChanged("Canvas tag filter")
    }

    @Test
    fun consoleTagFilterDispatchesTagFilterChanged() {
        render(ContactsVariantId.CONSOLE)
        ContactsVariantControls.tagFilter(compose).performClick()
        assertTagFilterChanged("Console tag filter")
    }

    private fun assertTagFilterChanged(control: String) {
        assertContactsAction(
            actions,
            ContactsAction.TagFilterChanged(ContactsFixtures.FILTER_ONLY),
            control
        )
    }

    // endregion

    // region Selection toggle

    @Test
    fun baselineSelectionToggleDispatchesSelectionToggled() {
        render(ContactsVariantId.BASELINE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun ledgerSelectionToggleDispatchesSelectionToggled() {
        render(ContactsVariantId.LEDGER, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun canvasSelectionToggleDispatchesSelectionToggled() {
        render(ContactsVariantId.CANVAS, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    @Test
    fun consoleSelectionToggleDispatchesSelectionToggled() {
        render(ContactsVariantId.CONSOLE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.firstSelectionToggle(compose).performClick()
        assertSelectionToggled()
    }

    private fun assertSelectionToggled() {
        val action = actions.singleOrNull()
        assertTrue(
            "Expected exactly one SelectionToggled action, got $actions",
            action is ContactsAction.SelectionToggled
        )
        assertEquals(
            ContactsFixtures.FIRST_ROW_KEY,
            (action as ContactsAction.SelectionToggled).key
        )
    }

    // endregion

    // region Clear selection

    @Test
    fun baselineClearSelectionDispatchesSelectionCleared() {
        render(ContactsVariantId.BASELINE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.clearSelection(compose, ContactsVariantId.BASELINE).performClick()
        assertContactsAction(actions, ContactsAction.SelectionCleared, "Baseline clear selection")
    }

    @Test
    fun ledgerClearSelectionDispatchesSelectionCleared() {
        render(ContactsVariantId.LEDGER, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.clearSelection(compose, ContactsVariantId.LEDGER).performClick()
        assertContactsAction(actions, ContactsAction.SelectionCleared, "Ledger clear selection")
    }

    @Test
    fun canvasClearSelectionDispatchesSelectionCleared() {
        render(ContactsVariantId.CANVAS, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.clearSelection(compose, ContactsVariantId.CANVAS).performClick()
        assertContactsAction(actions, ContactsAction.SelectionCleared, "Canvas clear selection")
    }

    @Test
    fun consoleClearSelectionDispatchesSelectionCleared() {
        render(ContactsVariantId.CONSOLE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.clearSelection(compose, ContactsVariantId.CONSOLE).performClick()
        assertContactsAction(actions, ContactsAction.SelectionCleared, "Console clear selection")
    }

    // endregion

    // region Send primary

    @Test
    fun baselineSendPrimaryDispatchesSendFlowPrimaryClicked() {
        render(ContactsVariantId.BASELINE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.sendPrimary(compose).performClick()
        assertContactsAction(
            actions,
            ContactsAction.SendFlowPrimaryClicked,
            "Baseline send primary"
        )
    }

    @Test
    fun ledgerSendPrimaryDispatchesSendFlowPrimaryClicked() {
        render(ContactsVariantId.LEDGER, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.sendPrimary(compose).performClick()
        assertContactsAction(actions, ContactsAction.SendFlowPrimaryClicked, "Ledger send primary")
    }

    @Test
    fun canvasSendPrimaryDispatchesSendFlowPrimaryClicked() {
        render(ContactsVariantId.CANVAS, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.sendPrimary(compose).performClick()
        assertContactsAction(actions, ContactsAction.SendFlowPrimaryClicked, "Canvas send primary")
    }

    @Test
    fun consoleSendPrimaryDispatchesSendFlowPrimaryClicked() {
        render(ContactsVariantId.CONSOLE, ContactsFixtures.singleSelected.state)
        ContactsVariantControls.sendPrimary(compose).performClick()
        assertContactsAction(actions, ContactsAction.SendFlowPrimaryClicked, "Console send primary")
    }

    // endregion
}
