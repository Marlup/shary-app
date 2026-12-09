package com.shary.app.ui.screens.field.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AddNewTagDialog(
    initialName: String,
    initialColor: Color,
    onConfirm: (String, Color) -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onDraftChange: () -> Unit = {}
) {
    TagEditorDialog(
        title = if (initialName.isBlank()) "Create new tag" else "Edit tag",
        confirmLabel = "Save",
        initialName = initialName,
        initialColor = initialColor,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onDraftChange = onDraftChange
    )
}
