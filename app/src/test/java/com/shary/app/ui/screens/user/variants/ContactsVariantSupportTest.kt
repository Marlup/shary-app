package com.shary.app.ui.screens.user.variants

import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import com.shary.app.ui.screens.user.contract.ContactsSortOptionUi
import com.shary.app.ui.screens.user.contract.ContactsSortUi
import com.shary.app.ui.screens.user.contract.ContactsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure helper coverage for the Contacts variants: monograms, tag filter counts,
 * sort direction, and the baseline parity rule for Edit/Duplicate.
 */
class ContactsVariantSupportTest {

    @Test
    fun monogramUsesFirstLettersOfTheFirstTwoWords() {
        assertEquals("MS", contactMonogram("Mara Solís", "mara@example.com"))
        assertEquals("DR", contactMonogram("Dr. Riera", "clinic@riera.es"))
    }

    @Test
    fun monogramFallsBackToSingleNameAndEmail() {
        assertEquals("NO", contactMonogram("Northwind", "billing@northwind.studio"))
        assertEquals("B", contactMonogram("", "billing@northwind.studio"))
        assertEquals("?", contactMonogram("   ", "   "))
    }

    @Test
    fun tagFilterCountExcludesTheAllEntry() {
        assertEquals(0, state(filters = listOf(CONTACTS_FILTER_ALL)).tagFilterCount())
        assertEquals(
            2,
            state(filters = listOf(CONTACTS_FILTER_ALL, "Family", "Work")).tagFilterCount()
        )
    }

    @Test
    fun sortArrowFollowsTheSelectedOption() {
        val ascending = ContactsSortOptionUi(
            parameterName = "NAME",
            label = "Name",
            ascending = true,
            isSelected = true
        )
        val descending = ascending.copy(ascending = false)
        assertEquals("↑", state(sortOptions = listOf(ascending)).sortArrow())
        assertEquals("↓", state(sortOptions = listOf(descending)).sortArrow())
        assertEquals("", state(sortOptions = emptyList()).sortArrow())
    }

    @Test
    fun secondaryActionsStayHiddenWithoutASendCta() {
        assertFalse(state(selectedCount = 1).showContactSecondaryActions())
    }

    @Test
    fun secondaryActionsMatchBaselineParity() {
        assertTrue(
            state(
                selectedCount = 1,
                sendDestination = ContactsSendDestination.FIELD_REVIEW
            ).showContactSecondaryActions()
        )
        assertTrue(
            state(
                selectedCount = 1,
                sendDestination = ContactsSendDestination.REQUEST_REVIEW
            ).showContactSecondaryActions()
        )
        assertFalse(
            state(
                selectedCount = 1,
                sendDestination = ContactsSendDestination.FIELDS
            ).showContactSecondaryActions()
        )
        assertFalse(
            state(
                selectedCount = 2,
                sendDestination = ContactsSendDestination.FIELD_REVIEW
            ).showContactSecondaryActions()
        )
    }

    private fun state(
        filters: List<String> = listOf(CONTACTS_FILTER_ALL),
        sortOptions: List<ContactsSortOptionUi> = emptyList(),
        selectedCount: Int = 0,
        sendDestination: ContactsSendDestination? = null
    ): ContactsUiState = ContactsUiState(
        filters = filters,
        sort = ContactsSortUi(options = sortOptions),
        selectedCount = selectedCount,
        singleSelectedKey = if (selectedCount == 1) "mara@example.com" else null,
        sendCta = sendDestination?.let { destination ->
            ContactsSendCtaUi(
                label = "Send",
                contentDescription = "Send selected contacts",
                destination = destination
            )
        }
    )
}
