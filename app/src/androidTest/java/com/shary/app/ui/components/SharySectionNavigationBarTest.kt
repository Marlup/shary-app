package com.shary.app.ui.components

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SharySectionNavigationBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsConnectTabAndDispatchesSelection() {
        var selected = SectionTab.FIELDS

        composeTestRule.setContent {
            SharySectionNavigationBar(
                currentTab = selected,
                onTabSelected = { selected = it }
            )
        }

        composeTestRule.onNodeWithText("Connect").assertExists()
        composeTestRule.onNodeWithText("Connect").performClick()

        assertEquals(SectionTab.CONNECT, selected)
    }

    @Test
    fun keepsConnectAsTheRightmostTab() {
        composeTestRule.setContent {
            SharySectionNavigationBar(
                currentTab = SectionTab.FIELDS,
                onTabSelected = {}
            )
        }

        val fields = composeTestRule.onNodeWithText("Fields").getUnclippedBoundsInRoot()
        val contacts = composeTestRule.onNodeWithText("Contacts").getUnclippedBoundsInRoot()
        val requests = composeTestRule.onNodeWithText("Requests").getUnclippedBoundsInRoot()
        val connect = composeTestRule.onNodeWithText("Connect").getUnclippedBoundsInRoot()

        assertTrue(fields.left < contacts.left)
        assertTrue(contacts.left < requests.left)
        assertTrue(requests.left < connect.left)
    }
}
