package com.shary.app.ui.screens.field.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun UpdateTagDialog(
    currentName: String,
    currentColor: Color,
    onConfirm: (String, Color) -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onDraftChange: () -> Unit = {}
) {
    TagEditorDialog(
        title = "Update tag",
        confirmLabel = "Update",
        initialName = currentName,
        initialColor = currentColor,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onDraftChange = onDraftChange
    )
}
