package com.shary.app.ui.screens.user.presentation

import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.SendFlowDestination
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsEffect
import com.shary.app.ui.screens.user.contract.ContactsLayoutUi
import com.shary.app.ui.screens.user.contract.ContactsNavigationTarget
import com.shary.app.ui.screens.user.contract.ContactsSectionTab
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import com.shary.app.ui.screens.user.contract.ContactsSortOptionUi
import com.shary.app.ui.screens.user.contract.ContactsSortUi
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.userSendFlowCta
import com.shary.app.viewmodels.user.ContactEditorOperation
import com.shary.app.viewmodels.user.ContactEditorOperationState
import com.shary.app.viewmodels.user.UserEvent
import com.shary.app.viewmodels.user.filterUsersByTag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Projects the Contacts ViewModel/state flows into [ContactsUiState] and routes
 * [ContactsAction]s back to the ViewModels.
 *
 * The presenter owns transient UI state (search, filter, dialogs, undo) so
 * every variant sees the same screen session. Android capabilities remain in
 * [ContactsHostGateway], and only the host renders the shared dialogs/editor
 * through [ContactsHostUiState].
 *
 * Selection keeps its legacy double source: [ContactsCommandSink.cacheUsers]
 * is the send-flow handoff while [ContactsCommandSink.persistSelectedUsers] is
 * the stop-time handoff. They must stay separate.
 */
class ContactsPresenter(
    private val source: ContactsStateSource,
    private val commands: ContactsCommandSink,
    private val host: ContactsHostGateway,
    private val scope: CoroutineScope
) {
    private data class Transient(
        val query: String = "",
        val activeFilter: String = CONTACTS_FILTER_ALL,
        val sortExpanded: Boolean = false,
        val detailEmail: String? = null,
        val editor: ContactsEditorTarget? = null,
        val quickTagUser: UserDomain? = null,
        val changePasswordVisible: Boolean = false,
        val pendingUndo: List<UserDomain> = emptyList()
    )

    private data class SendProbes(
        val hasFields: Boolean = false,
        val hasRequests: Boolean = false
    )

    private data class ListsSnapshot(
        val users: List<UserDomain>,
        val selected: List<UserDomain>,
        val filtered: List<UserDomain>,
        val sortBy: ContactSortByParameter,
        val ascending: Map<ContactSortByParameter, Boolean>,
        val loading: Boolean
    )

    private data class EnvironmentSnapshot(
        val settings: AppSettings,
        val probes: SendProbes
    )

    private val transient = MutableStateFlow(Transient())
    private val sendProbes = MutableStateFlow(SendProbes())
    private val _effects = MutableSharedFlow<ContactsEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<ContactsEffect> = _effects.asSharedFlow()

    private val lists = combine(
        source.users,
        source.selectedUsers,
        source.filteredUsers,
        source.sortByParameter,
        source.ascendingSortByMap
    ) { users, selected, filtered, sortBy, ascending ->
        ListsSnapshot(users, selected, filtered, sortBy, ascending, loading = false)
    }.combine(source.isLoading) { snapshot, loading ->
        snapshot.copy(loading = loading)
    }

    private val environment = combine(
        source.settings,
        sendProbes
    ) { settings, probes ->
        EnvironmentSnapshot(settings, probes)
    }

    val state: StateFlow<ContactsUiState> =
        combine(lists, environment, transient) { currentLists, currentEnvironment, currentTransient ->
            project(currentLists, currentEnvironment, currentTransient)
        }.stateIn(scope, SharingStarted.Eagerly, ContactsUiState())

    val hostState: StateFlow<ContactsHostUiState> =
        combine(
            lists,
            transient,
            source.editorOperationState,
            source.passwordChangeLoading,
            sendProbes
        ) { currentLists, currentTransient, editorState, passwordLoading, probes ->
            projectHost(currentLists, currentTransient, editorState, passwordLoading, probes)
        }.stateIn(scope, SharingStarted.Eagerly, ContactsHostUiState())

    init {
        scope.launch { source.userEvents.collect(::handleUserEvent) }
        scope.launch { source.fieldEvents.collect(::handleFieldEvent) }
        scope.launch {
            source.editorOperationState.collect { editorState ->
                if (editorState is ContactEditorOperationState.Saved) {
                    transient.update { current ->
                        val close = when (editorState.operation) {
                            ContactEditorOperation.ADD ->
                                current.editor is ContactsEditorTarget.Add ||
                                    current.editor is ContactsEditorTarget.Copy

                            ContactEditorOperation.UPDATE ->
                                current.editor is ContactsEditorTarget.Update
                        }
                        if (close) current.copy(editor = null) else current
                    }
                    commands.resetEditorOperationState()
                }
            }
        }
        scope.launch {
            source.users.collect { users ->
                val filters = dynamicFilters(users)
                transient.update { current ->
                    if (current.activeFilter == CONTACTS_FILTER_ALL ||
                        current.activeFilter in filters
                    ) {
                        current
                    } else {
                        current.copy(activeFilter = CONTACTS_FILTER_ALL)
                    }
                }
            }
        }
        refreshSendProbes()
        commands.updateSearch("")
    }

    // ---------------------------------------------------------------- actions

    fun onAction(action: ContactsAction) {
        when (action) {
            is ContactsAction.QueryChanged -> {
                transient.update { it.copy(query = action.query) }
                commands.updateSearch(action.query)
            }

            is ContactsAction.TagFilterChanged ->
                transient.update { it.copy(activeFilter = action.filter) }

            ContactsAction.FiltersCleared -> {
                transient.update { it.copy(query = "", activeFilter = CONTACTS_FILTER_ALL) }
                commands.updateSearch("")
            }

            ContactsAction.SortMenuToggled ->
                transient.update { it.copy(sortExpanded = !it.sortExpanded) }

            is ContactsAction.SortOptionSelected -> selectSort(action.parameterName)

            is ContactsAction.SelectionToggled ->
                findUser(action.key)?.let(commands::toggleUser)

            ContactsAction.SelectionCleared -> commands.clearSelectedUsers()

            is ContactsAction.CardTapped -> findUser(action.key)?.let { user ->
                transient.update { it.copy(detailEmail = user.email) }
            }

            is ContactsAction.CopyRequested -> findUser(action.key)?.let(::copyEmail)

            ContactsAction.AddContactRequested ->
                transient.update { it.copy(editor = ContactsEditorTarget.Add) }

            ContactsAction.EditSelectedRequested ->
                source.selectedUsers.value.singleOrNull()?.let { user ->
                    transient.update { it.copy(editor = ContactsEditorTarget.Update(user)) }
                }

            ContactsAction.DuplicateSelectedRequested ->
                source.selectedUsers.value.singleOrNull()?.let { user ->
                    transient.update { it.copy(editor = ContactsEditorTarget.Copy(user)) }
                }

            ContactsAction.DeleteSelectionRequested -> {
                val snapshot = source.selectedUsers.value
                if (snapshot.isNotEmpty()) {
                    commands.deleteUsers(snapshot)
                    commands.clearSelectedUsers()
                    transient.update { it.copy(pendingUndo = snapshot) }
                    emitEffect(ContactsEffect.ShowUndoMessage("Deleted ${snapshot.size} contacts"))
                }
            }

            ContactsAction.SendFlowPrimaryClicked ->
                advanceSendFlow(source.selectedUsers.value)

            ContactsAction.SettingsRequested ->
                emitEffect(ContactsEffect.Navigate(ContactsNavigationTarget.SETTINGS))

            ContactsAction.ChangePasswordRequested ->
                transient.update { it.copy(changePasswordVisible = true) }

            ContactsAction.LogoutRequested -> {
                commands.clearFieldSelection()
                emitEffect(ContactsEffect.Logout)
            }

            is ContactsAction.SectionSelected -> {
                val target = when (action.tab) {
                    ContactsSectionTab.FIELDS -> ContactsNavigationTarget.FIELDS_SECTION
                    ContactsSectionTab.CONNECT -> ContactsNavigationTarget.CONNECTORS
                    ContactsSectionTab.CONTACTS -> null
                    ContactsSectionTab.REQUESTS -> ContactsNavigationTarget.REQUESTS_SECTION
                }
                target?.let { emitEffect(ContactsEffect.Navigate(it)) }
            }
        }
    }

    // ------------------------------------------------------------ host events

    fun dismissDetail() {
        transient.update { it.copy(detailEmail = null) }
    }

    fun editDetailContact() {
        val user = detailUser() ?: return
        transient.update { it.copy(detailEmail = null, editor = ContactsEditorTarget.Update(user)) }
        commands.resetEditorOperationState()
    }

    fun copyDetailEmail() {
        val user = detailUser() ?: return
        copyEmail(user)
    }

    fun duplicateDetailContact() {
        val user = detailUser() ?: return
        transient.update { it.copy(detailEmail = null, editor = ContactsEditorTarget.Copy(user)) }
        commands.resetEditorOperationState()
    }

    fun deleteDetailContact() {
        val user = detailUser() ?: return
        transient.update { it.copy(detailEmail = null) }
        commands.deleteUsers(listOf(user))
        if (source.selectedUsers.value.any { it.email.equals(user.email, ignoreCase = true) }) {
            commands.clearSelectedUsers()
        }
        transient.update { it.copy(pendingUndo = listOf(user)) }
        emitEffect(ContactsEffect.ShowUndoMessage("Deleted 1 contact"))
    }

    fun changeDetailTag() {
        val user = detailUser() ?: return
        transient.update {
            it.copy(detailEmail = null, quickTagUser = user)
        }
    }

    fun detailFlowPrimaryClicked() {
        val user = detailUser() ?: return
        transient.update { it.copy(detailEmail = null) }
        advanceSendFlow(listOf(user))
    }

    fun dismissEditor() {
        transient.update { it.copy(editor = null) }
        commands.resetEditorOperationState()
    }

    fun submitEditor(user: UserDomain) {
        when (val target = transient.value.editor) {
            ContactsEditorTarget.Add,
            is ContactsEditorTarget.Copy -> commands.submitEditorAddUser(user)

            is ContactsEditorTarget.Update ->
                commands.submitEditorUpdateUser(target.target, user)

            null -> Unit
        }
    }

    fun submitTag(tag: Tag) {
        val user = transient.value.quickTagUser ?: return
        transient.update { it.copy(quickTagUser = null) }
        commands.updateTag(user, tag)
    }

    fun dismissTagEditor() {
        transient.update { it.copy(quickTagUser = null) }
    }

    fun dismissChangePassword() {
        transient.update { it.copy(changePasswordVisible = false) }
    }

    fun submitChangePassword(oldPassword: String, newPassword: String, repeatNewPassword: String) {
        host.changePassword(oldPassword, newPassword, repeatNewPassword)
    }

    /** Refresh the non-flow cache probes used by the send CTA. */
    fun refreshSendProbes() {
        sendProbes.value = SendProbes(
            hasFields = source.anyFieldCached(),
            hasRequests = source.anyDraftFieldCached()
        )
    }

    fun onScreenStarted() {
        commands.refreshUsers()
        refreshSendProbes()
    }

    fun onScreenStopped() {
        commands.persistSelectedUsers()
        transient.update { current ->
            current.copy(
                query = "",
                activeFilter = CONTACTS_FILTER_ALL,
                quickTagUser = null
            )
        }
        commands.updateSearch("")
    }

    fun onUndoDelete() {
        val pending = transient.value.pendingUndo
        if (pending.isEmpty()) return
        transient.update { it.copy(pendingUndo = emptyList()) }
        commands.restoreDeletedUsers(pending)
    }

    // ------------------------------------------------------------- projection

    private fun project(
        lists: ListsSnapshot,
        environment: EnvironmentSnapshot,
        transient: Transient
    ): ContactsUiState {
        val filters = dynamicFilters(lists.users)
        val activeFilter = if (transient.activeFilter in filters) {
            transient.activeFilter
        } else {
            CONTACTS_FILTER_ALL
        }
        val visible = filterUsersByTag(lists.filtered, activeFilter)
        val selectedKeys = lists.selected
            .mapTo(mutableSetOf()) { it.email.trim().lowercase() }
        val single = lists.selected.singleOrNull()

        return ContactsUiState(
            rows = visible.map { user ->
                user.toRowUi(isSelected = user.email.trim().lowercase() in selectedKeys)
            },
            totalCount = lists.users.size,
            visibleCount = visible.size,
            selectedCount = lists.selected.size,
            singleSelectedKey = single?.email,
            filters = filters,
            activeFilter = activeFilter,
            query = transient.query,
            sort = ContactsSortUi(
                selectedLabel = lists.sortBy.label,
                expanded = transient.sortExpanded,
                options = ContactSortByParameter.entries.map { parameter ->
                    ContactsSortOptionUi(
                        parameterName = parameter.name,
                        label = parameter.label,
                        ascending = lists.ascending[parameter] ?: true,
                        isSelected = parameter == lists.sortBy
                    )
                }
            ),
            loading = lists.loading,
            sendCta = if (lists.selected.isEmpty()) {
                null
            } else {
                sendCta(
                    hasFields = environment.probes.hasFields,
                    hasRequests = environment.probes.hasRequests
                )
            },
            layout = ContactsLayoutUi(
                compactList = environment.settings.compactListMode,
                copyLongPressMillis = environment.settings.copyLongPressMillis.toLong()
            )
        )
    }

    private fun projectHost(
        lists: ListsSnapshot,
        transient: Transient,
        editorState: ContactEditorOperationState,
        passwordLoading: Boolean,
        probes: SendProbes
    ): ContactsHostUiState {
        val detailEmail = transient.detailEmail
        val detailUser = detailEmail?.let { email ->
            lists.users.firstOrNull { it.email.trim().equals(email.trim(), ignoreCase = true) }
        }

        return ContactsHostUiState(
            detailUser = detailUser,
            detailFlowCta = sendCta(
                hasFields = probes.hasFields,
                hasRequests = probes.hasRequests
            ),
            editor = transient.editor,
            editorSaving = editorState is ContactEditorOperationState.Saving,
            editorError = (editorState as? ContactEditorOperationState.Failed)?.message,
            tagEditorUser = transient.quickTagUser,
            changePasswordVisible = transient.changePasswordVisible,
            changePasswordBusy = passwordLoading
        )
    }

    private fun dynamicFilters(users: List<UserDomain>): List<String> {
        val tags = users
            .map { it.tag.toTagString().trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
        return listOf(CONTACTS_FILTER_ALL) + tags
    }

    private fun selectSort(parameterName: String) {
        val parameter = ContactSortByParameter.entries
            .firstOrNull { it.name == parameterName } ?: return
        val selected = source.sortByParameter.value
        val currentAscending = source.ascendingSortByMap.value[parameter] ?: true
        val nextAscending = if (parameter == selected) !currentAscending else currentAscending
        commands.updateSort(parameter, nextAscending)
        transient.update { it.copy(sortExpanded = false) }
    }

    private fun advanceSendFlow(users: List<UserDomain>) {
        if (users.isEmpty()) return
        refreshSendProbes()
        val cta = sendCta(
            hasFields = sendProbes.value.hasFields,
            hasRequests = sendProbes.value.hasRequests
        ) ?: return
        commands.cacheUsers(users)
        when (cta.destination) {
            ContactsSendDestination.FIELDS ->
                emitEffect(ContactsEffect.Navigate(ContactsNavigationTarget.FIELDS))

            ContactsSendDestination.FIELD_REVIEW ->
                emitEffect(ContactsEffect.Navigate(ContactsNavigationTarget.FIELD_REVIEW))

            ContactsSendDestination.REQUEST_REVIEW -> scope.launch {
                val requestId = commands.setOutgoingRecipients(users)
                if (requestId == null) {
                    emitMessage("Unable to persist the request review draft")
                } else {
                    emitEffect(ContactsEffect.NavigateToRequestReview(requestId))
                }
            }
        }
    }

    private fun sendCta(hasFields: Boolean, hasRequests: Boolean): ContactsSendCtaUi? {
        val cta = userSendFlowCta(
            hasSelectedUsers = true,
            hasSelectedFields = hasFields,
            hasSelectedRequestFields = hasRequests
        ) ?: return null
        return ContactsSendCtaUi(
            label = cta.label,
            contentDescription = cta.contentDescription,
            destination = cta.destination.toContactsDestination()
        )
    }

    private fun SendFlowDestination.toContactsDestination(): ContactsSendDestination = when (this) {
        SendFlowDestination.FIELDS -> ContactsSendDestination.FIELDS
        SendFlowDestination.FIELD_REVIEW -> ContactsSendDestination.FIELD_REVIEW
        SendFlowDestination.REQUEST_REVIEW -> ContactsSendDestination.REQUEST_REVIEW
        SendFlowDestination.CONTACTS -> ContactsSendDestination.FIELDS
    }

    private fun copyEmail(user: UserDomain) {
        host.copyEmail(
            text = user.email,
            clearAfterSeconds = source.settings.value.clipboardAutoClearSeconds
        )
        emitMessage("Contact email copied")
    }

    private fun findUser(key: String): UserDomain? =
        source.users.value.firstOrNull {
            it.email.trim().equals(key.trim(), ignoreCase = true)
        }

    private fun detailUser(): UserDomain? {
        val email = transient.value.detailEmail ?: return null
        return source.users.value.firstOrNull {
            it.email.trim().equals(email.trim(), ignoreCase = true)
        }
    }

    // ----------------------------------------------------------------- events

    private fun handleUserEvent(event: UserEvent) {
        val message = when (event) {
            is UserEvent.Saved -> "Contact saved"
            is UserEvent.AlreadyExists -> "A contact with this email already exists"
            is UserEvent.Deleted -> "Deleted contact '${event.email}'"
            is UserEvent.Error -> "Error: ${event.throwable.message}"
        }
        emitMessage(message)
        commands.refreshUsers()
    }

    private fun handleFieldEvent(event: FieldEvent) {
        when (event) {
            FieldEvent.PasswordChanged -> {
                transient.update { it.copy(changePasswordVisible = false) }
                emitEffect(
                    ContactsEffect.Navigate(ContactsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE)
                )
            }

            is FieldEvent.Error -> {
                if (transient.value.changePasswordVisible) {
                    emitMessage(event.throwable.message ?: "Unable to change password")
                }
            }

            else -> Unit
        }
    }

    private fun emitMessage(message: String) {
        _effects.tryEmit(ContactsEffect.ShowMessage(message))
    }

    private fun emitEffect(effect: ContactsEffect) {
        _effects.tryEmit(effect)
    }
}
