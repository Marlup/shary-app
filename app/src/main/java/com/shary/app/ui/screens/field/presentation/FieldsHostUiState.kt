package com.shary.app.ui.screens.field.presentation

import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.ui.screens.field.FieldTagCount

/**
 * Host-only dialog state. Variants never receive this type; it exists so the
 * shared dialogs/editor keep using domain snapshots exactly as before.
 */
data class FieldsHostUiState(
    val detailField: FieldDomain? = null,
    val editor: FieldsEditorTarget? = null,
    val editorSaving: Boolean = false,
    val editorError: String? = null,
    val canRecoverPreviousValue: Boolean = false,
    val tagEditorField: FieldDomain? = null,
    val stats: FieldsStatsUi? = null,
    val cloudInboxVisible: Boolean = false,
    val cloudInboxLoading: Boolean = false,
    val cloudInboxItems: List<CloudInboxItem> = emptyList(),
    val changePasswordVisible: Boolean = false,
    val changePasswordBusy: Boolean = false
)

/** Which shared editor dialog is open. Targets are immutable domain snapshots. */
sealed interface FieldsEditorTarget {
    data object Add : FieldsEditorTarget
    data class Copy(val source: FieldDomain) : FieldsEditorTarget
    data class Update(val target: FieldDomain) : FieldsEditorTarget
}

data class FieldsStatsUi(
    val total: Int,
    val visible: Int,
    val showVisible: Boolean,
    val tagCounts: List<FieldTagCount>
)
