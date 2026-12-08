package com.shary.app.ui.screens.user.presentation

import androidx.compose.ui.graphics.Color
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.user.contract.ContactsEffect
import com.shary.app.viewmodels.user.ContactEditorOperationState
import com.shary.app.viewmodels.user.UserEvent
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

internal class FakeContactsStateSource : ContactsStateSource {
    override val users = MutableStateFlow<List<UserDomain>>(emptyList())
    override val selectedUsers = MutableStateFlow<List<UserDomain>>(emptyList())
    override val filteredUsers = MutableStateFlow<List<UserDomain>>(emptyList())
    override val sortByParameter = MutableStateFlow(ContactSortByParameter.NAME)
    override val ascendingSortByMap =
        MutableStateFlow(ContactSortByParameter.entries.associateWith { true })
    override val isLoading = MutableStateFlow(false)
    override val editorOperationState =
        MutableStateFlow<ContactEditorOperationState>(ContactEditorOperationState.Idle)
    override val settings = MutableStateFlow(AppSettings())
    override val passwordChangeLoading = MutableStateFlow(false)
    override val userEvents = MutableSharedFlow<UserEvent>(extraBufferCapacity = 32)
    override val fieldEvents = MutableSharedFlow<FieldEvent>(extraBufferCapacity = 32)

    var fieldsCached: Boolean = false
    var draftFieldsCached: Boolean = false

    override fun anyFieldCached(): Boolean = fieldsCached

    override fun anyDraftFieldCached(): Boolean = draftFieldsCached
}

internal class RecordingContactsCommands : ContactsCommandSink {
    val searches = mutableListOf<String>()
    val toggles = mutableListOf<UserDomain>()
    var clearSelectionCount: Int = 0
    val caches = mutableListOf<List<UserDomain>>()
    var persistCount: Int = 0
    val sorts = mutableListOf<Pair<ContactSortByParameter, Boolean>>()
    var refreshCount: Int = 0
    val editorAdds = mutableListOf<UserDomain>()
    val editorUpdates = mutableListOf<Pair<UserDomain, UserDomain>>()
    var resetEditorCount: Int = 0
    val tagUpdates = mutableListOf<Pair<UserDomain, Tag>>()
    val deletes = mutableListOf<List<UserDomain>>()
    val restores = mutableListOf<List<UserDomain>>()
    var clearFieldSelectionCount: Int = 0
    val outgoingCalls = mutableListOf<List<UserDomain>>()
    var outgoingRequestId: String? = "request-1"

    override fun updateSearch(query: String) {
        searches += query
    }

    override fun toggleUser(user: UserDomain) {
        toggles += user
    }

    override fun clearSelectedUsers() {
        clearSelectionCount += 1
    }

    override fun cacheUsers(users: List<UserDomain>) {
        caches += users
    }

    override fun persistSelectedUsers() {
        persistCount += 1
    }

    override fun updateSort(parameter: ContactSortByParameter, ascending: Boolean) {
        sorts += parameter to ascending
    }

    override fun refreshUsers() {
        refreshCount += 1
    }

    override fun submitEditorAddUser(user: UserDomain) {
        editorAdds += user
    }

    override fun submitEditorUpdateUser(original: UserDomain, updated: UserDomain) {
        editorUpdates += original to updated
    }

    override fun resetEditorOperationState() {
        resetEditorCount += 1
    }

    override fun updateTag(user: UserDomain, newTag: Tag) {
        tagUpdates += user to newTag
    }

    override fun deleteUsers(users: List<UserDomain>) {
        deletes += users
    }

    override fun restoreDeletedUsers(users: List<UserDomain>) {
        restores += users
    }

    override fun clearFieldSelection() {
        clearFieldSelectionCount += 1
    }

    override suspend fun setOutgoingRecipients(users: List<UserDomain>): String? {
        outgoingCalls += users
        return outgoingRequestId
    }
}

internal data class EmailCopyCall(
    val text: String,
    val clearAfterSeconds: Int
)

internal class FakeContactsHostGateway : ContactsHostGateway {
    val copies = mutableListOf<EmailCopyCall>()
    val passwordChanges = mutableListOf<Triple<String, String, String>>()

    override fun copyEmail(text: String, clearAfterSeconds: Int) {
        copies += EmailCopyCall(text, clearAfterSeconds)
    }

    override fun changePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        passwordChanges += Triple(oldPassword, newPassword, repeatNewPassword)
    }
}

internal class PresenterTestEnv {
    val source = FakeContactsStateSource()
    val commands = RecordingContactsCommands()
    val host = FakeContactsHostGateway()
    val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
    val presenter = ContactsPresenter(source, commands, host, scope)
    val effects = mutableListOf<ContactsEffect>()

    init {
        scope.launch { presenter.effects.collect { effects += it } }
    }

    fun contact(
        email: String,
        username: String = email.substringBefore("@"),
        tag: Tag = Tag.Unknown,
        dateAdded: Instant = DEFAULT_DATE
    ): UserDomain = UserDomain(
        username = username,
        email = email,
        dateAdded = dateAdded,
        tag = tag
    )

    fun publishUsers(
        vararg users: UserDomain,
        selected: List<UserDomain> = emptyList()
    ) {
        source.users.value = users.toList()
        source.filteredUsers.value = users.toList()
        source.selectedUsers.value = selected
    }

    fun dispose() {
        scope.cancel()
    }

    companion object {
        val DEFAULT_DATE: Instant = Instant.parse("2026-01-15T10:00:00Z")
    }
}

internal fun runPresenterTest(block: (PresenterTestEnv) -> Unit) = runBlocking {
    val env = PresenterTestEnv()
    try {
        block(env)
    } finally {
        env.dispose()
    }
}

internal fun workTag(): Tag = Tag.fromString("Work", Color(0xFF3366FF))
