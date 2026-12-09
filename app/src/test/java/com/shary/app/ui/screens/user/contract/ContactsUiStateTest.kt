package com.shary.app.ui.screens.user.contract

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactsUiStateTest {
    @Test
    fun reportsNoFilteringForTheDefaultList() {
        assertFalse(ContactsUiState().isFiltering)
    }

    @Test
    fun reportsFilteringForASearchQuery() {
        assertTrue(ContactsUiState(query = "ada").isFiltering)
    }

    @Test
    fun reportsFilteringForATagSelection() {
        assertTrue(ContactsUiState(activeFilter = "Work").isFiltering)
    }
}
