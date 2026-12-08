package com.shary.app.ui.screens.field.presentation

import com.shary.app.application.session.SessionDataState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.enums.SearchFieldBy
import com.shary.app.core.domain.types.enums.SortByParameter
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.viewmodels.field.FieldEditorOperationState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the Fields screen, implemented by the Hilt ViewModels and
 * faked in presenter tests.
 */
interface FieldsStateSource {
    val fields: StateFlow<List<FieldDomain>>
    val selectedFields: StateFlow<List<FieldDomain>>
    val filteredFields: StateFlow<List<FieldDomain>>
    val recoverableKeys: StateFlow<Set<String>>
    val sortByParameter: StateFlow<SortByParameter>
    val ascendingSortByMap: StateFlow<Map<SortByParameter, Boolean>>
    val isLoading: StateFlow<Boolean>
    val editorOperationState: StateFlow<FieldEditorOperationState>
    val sessionDataState: StateFlow<SessionDataState>
    val cloudInboxItems: StateFlow<List<CloudInboxItem>>
    val isCloudInboxLoading: StateFlow<Boolean>
    val cloudState: StateFlow<CloudState>
    val settings: StateFlow<AppSettings>
    val events: SharedFlow<FieldEvent>

    /** Non-flow cache probe; refreshed on start/resume through the presenter. */
    fun anyCachedUser(): Boolean
}

/** Write side of the Fields screen, implemented by [com.shary.app.viewmodels.field.FieldViewModel]. */
interface FieldsCommandSink {
    fun updateSearch(query: String, attribute: SearchFieldBy)
    fun toggleFieldSelection(field: FieldDomain)
    fun setSelectedFields(fields: List<FieldDomain>)
    fun clearSelectedFields()
    fun updateSort(parameter: SortByParameter, ascending: Boolean)
    fun deleteFields(fields: List<FieldDomain>)
    fun restoreDeletedFields(fields: List<FieldDomain>)
    fun setMcpShareable(field: FieldDomain, shareable: Boolean)
    fun submitEditorAddField(field: FieldDomain)
    fun submitEditorUpdateField(field: FieldDomain, newField: FieldDomain)
    fun resetEditorOperationState()
    fun recoverPreviousValue(field: FieldDomain)
    fun updateField(field: FieldDomain, newField: FieldDomain)
    fun loadCloudInbox(email: String)
    fun acceptCloudInboxItem(email: String, item: CloudInboxItem)
    fun rejectCloudInboxItem(email: String, item: CloudInboxItem)
}

/**
 * Android-only capabilities the host supplies: identity cache, connectivity,
 * biometrics, clipboard, and the password-rewrap entry point.
 */
interface FieldsHostGateway {
    fun ownerEmail(): String
    fun isOnWifi(): Boolean
    fun authenticateSensitive(onAuthorized: () -> Unit, onError: (String) -> Unit)
    fun authenticateCloudInbox(onAuthorized: () -> Unit, onError: (String) -> Unit)
    fun copyToClipboard(text: String, sensitive: Boolean, clearAfterSeconds: Int)
    fun changePassword(oldPassword: String, newPassword: String, repeatNewPassword: String)
}
