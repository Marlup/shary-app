package com.shary.app.ui.screens.field.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.shary.app.ui.theme.SharyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class TagEditorDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun validDraftSubmitsTheNormalizedNameAndColor() {
        var submittedName: String? = null
        var submittedColor: Color? = null
        setDialog(onConfirm = { name, color ->
            submittedName = name
            submittedColor = color
        })

        composeTestRule.onNodeWithText("Work").performTextReplacement("  Projects  ")
        composeTestRule.onNodeWithText("Save").performClick()

        assertEquals("Projects", submittedName)
        assertEquals(Color(0xFFB4522F), submittedColor)
    }

    @Test
    fun blankNameKeepsSaveDisabled() {
        setDialog(initialName = "")

        composeTestRule.onNodeWithText("Save").assertIsNotEnabled()
    }

    @Test
    fun saveFailureStaysVisibleWithoutDismissing() {
        var dismissCount = 0
        setDialog(errorMessage = "Disk write failed", onDismiss = { dismissCount++ })

        composeTestRule.onNodeWithText("Disk write failed").assertExists()
        composeTestRule.onNodeWithText("Work").assertExists()
        assertEquals(0, dismissCount)
    }

    private fun setDialog(
        initialName: String = "Work",
        errorMessage: String? = null,
        onDismiss: () -> Unit = {},
        onConfirm: (String, Color) -> Unit = { _, _ -> }
    ) {
        composeTestRule.setContent {
            SharyTheme {
                TagEditorDialog(
                    title = "Create new tag",
                    confirmLabel = "Save",
                    initialName = initialName,
                    initialColor = Color(0xFFB4522F),
                    onConfirm = onConfirm,
                    onDismiss = onDismiss,
                    isSaving = false,
                    errorMessage = errorMessage,
                    onDraftChange = {}
                )
            }
        }
    }
}
