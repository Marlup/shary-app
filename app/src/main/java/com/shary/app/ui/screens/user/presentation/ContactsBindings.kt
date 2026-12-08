package com.shary.app.ui.screens.user.presentation

import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.viewmodels.user.ContactEditorOperationState
import com.shary.app.viewmodels.user.UserEvent
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the Contacts screen, implemented by the Hilt ViewModels and
 * faked in presenter tests.
 */
interface ContactsStateSource {
    val users: StateFlow<List<UserDomain>>
    val selectedUsers: StateFlow<List<UserDomain>>
    val filteredUsers: StateFlow<List<UserDomain>>
    val sortByParameter: StateFlow<ContactSortByParameter>
    val ascendingSortByMap: StateFlow<Map<ContactSortByParameter, Boolean>>
    val isLoading: StateFlow<Boolean>
    val editorOperationState: StateFlow<ContactEditorOperationState>
    val settings: StateFlow<AppSettings>

    /** FieldViewModel loading drives the password-change dialog busy state. */
    val passwordChangeLoading: StateFlow<Boolean>
    val userEvents: SharedFlow<UserEvent>
    val fieldEvents: SharedFlow<FieldEvent>

    /** Non-flow cache probes; refreshed on start/send through the presenter. */
    fun anyFieldCached(): Boolean
    fun anyDraftFieldCached(): Boolean
}

/**
 * Write side of the Contacts screen, implemented by
 * [com.shary.app.viewmodels.user.UserViewModel] plus the handoff ViewModels.
 */
interface ContactsCommandSink {
    fun updateSearch(query: String)
    fun toggleUser(user: UserDomain)
    fun clearSelectedUsers()
    fun cacheUsers(users: List<UserDomain>)

    /** Synchronous selection source handoff; see [UserViewModel.persistSelectedUsers]. */
    fun persistSelectedUsers()
    fun updateSort(parameter: ContactSortByParameter, ascending: Boolean)
    fun refreshUsers()
    fun submitEditorAddUser(user: UserDomain)
    fun submitEditorUpdateUser(original: UserDomain, updated: UserDomain)
    fun resetEditorOperationState()
    fun updateTag(user: UserDomain, newTag: Tag)
    fun deleteUsers(users: List<UserDomain>)
    fun restoreDeletedUsers(users: List<UserDomain>)
    fun clearFieldSelection()

    /** Suspend/nullable by contract: null means the review draft could not persist. */
    suspend fun setOutgoingRecipients(users: List<UserDomain>): String?
}

/** Android-only capabilities the host supplies: clipboard and password rewrap. */
interface ContactsHostGateway {
    fun copyEmail(text: String, clearAfterSeconds: Int)
    fun changePassword(oldPassword: String, newPassword: String, repeatNewPassword: String)
}
