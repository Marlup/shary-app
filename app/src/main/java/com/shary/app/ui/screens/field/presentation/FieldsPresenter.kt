package com.shary.app.ui.screens.field.presentation

import com.shary.app.application.session.SessionDataState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.types.enums.AddFlow
import com.shary.app.core.domain.types.enums.SearchFieldBy
import com.shary.app.core.domain.types.enums.SortByParameter
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.enums.getSafeTag
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.core.domain.types.valueobjects.FieldValueContract
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.core.domain.types.valueobjects.SENSITIVE_MASK
import com.shary.app.ui.screens.field.buildFieldTagCounts
import com.shary.app.ui.screens.field.contract.FIELDS_FILTER_ALL
import com.shary.app.ui.screens.field.contract.FieldRowUi
import com.shary.app.ui.screens.field.contract.FieldTagUi
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsCloudUi
import com.shary.app.ui.screens.field.contract.FieldsEffect
import com.shary.app.ui.screens.field.contract.FieldsLayoutUi
import com.shary.app.ui.screens.field.contract.FieldsLoadUi
import com.shary.app.ui.screens.field.contract.FieldsNavigationTarget
import com.shary.app.ui.screens.field.contract.FieldsSectionTab
import com.shary.app.ui.screens.field.contract.FieldsSendCtaUi
import com.shary.app.ui.screens.field.contract.FieldsSendDestination
import com.shary.app.ui.screens.field.contract.FieldsSortOptionUi
import com.shary.app.ui.screens.field.contract.FieldsSortUi
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.shouldShowBuildVaultNudge
import com.shary.app.ui.screens.utils.cloudErrorMessage
import com.shary.app.ui.utils.cloudUiStatus
import com.shary.app.utils.log.AppLogger
import com.shary.app.utils.log.StartupTrace
import com.shary.app.viewmodels.field.FieldEditorOperationState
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
 * Projects the Fields ViewModel/state flows into [FieldsUiState] and routes
 * [FieldsAction]s back to the ViewModel.
 *
 * The presenter owns transient UI state (search, filter, dialogs, undo,
 * last-submitted flow) so every variant sees the same screen session. Android
 * capabilities remain in [FieldsHostGateway], and only the host renders the
 * shared dialogs/editor through [FieldsHostUiState].
 */
class FieldsPresenter(
    private val source: FieldsStateSource,
    private val commands: FieldsCommandSink,
    private val host: FieldsHostGateway,
    private val scope: CoroutineScope
) {
    private data class Transient(
        val query: String = "",
        val activeFilter: String = FIELDS_FILTER_ALL,
        val sortExpanded: Boolean = false,
        val detail: FieldDomain? = null,
        val editor: FieldsEditorTarget? = null,
        val quickTag: FieldDomain? = null,
        val statsVisible: Boolean = false,
        val cloudInboxVisible: Boolean = false,
        val changePasswordVisible: Boolean = false,
        val suppressNextMultiDeleted: Boolean = false,
        val lastSubmittedKey: String? = null,
        val lastFlow: AddFlow = AddFlow.NONE,
        val pendingUndo: List<FieldDomain> = emptyList()
    )

    private data class ListsSnapshot(
        val all: List<FieldDomain>,
        val selected: List<FieldDomain>,
        val filtered: List<FieldDomain>,
        val sortBy: SortByParameter,
        val ascending: Map<SortByParameter, Boolean>
    )

    private data class EnvironmentSnapshot(
        val session: SessionDataState,
        val cloud: CloudState,
        val settings: AppSettings,
        val hasCachedUser: Boolean
    )

    private data class HostChrome(
        val editorState: FieldEditorOperationState,
        val loading: Boolean,
        val recoverableKeys: Set<String>,
        val cloudInboxItems: List<CloudInboxItem>,
        val cloudInboxLoading: Boolean
    )

    private val transient = MutableStateFlow(Transient())
    private val hasCachedUser = MutableStateFlow(source.anyCachedUser())
    private val _effects = MutableSharedFlow<FieldsEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<FieldsEffect> = _effects.asSharedFlow()
    private var hasLoggedFirstBatchRender = false

    private val lists = combine(
        source.fields,
        source.selectedFields,
        source.filteredFields,
        source.sortByParameter,
        source.ascendingSortByMap
    ) { all, selected, filtered, sortBy, ascending ->
        ListsSnapshot(all, selected, filtered, sortBy, ascending)
    }

    private val environment = combine(
        source.sessionDataState,
        source.cloudState,
        source.settings,
        hasCachedUser
    ) { session, cloud, settings, cachedUser ->
        EnvironmentSnapshot(session, cloud, settings, cachedUser)
    }

    private val hostChrome = combine(
        source.editorOperationState,
        source.isLoading,
        source.recoverableKeys,
        source.cloudInboxItems,
        source.isCloudInboxLoading
    ) { editorState, loading, recoverable, inboxItems, inboxLoading ->
        HostChrome(editorState, loading, recoverable, inboxItems, inboxLoading)
    }

    val state: StateFlow<FieldsUiState> =
        combine(lists, environment, transient) { currentLists, currentEnvironment, currentTransient ->
            project(currentLists, currentEnvironment, currentTransient)
        }.stateIn(scope, SharingStarted.Eagerly, FieldsUiState())

    val hostState: StateFlow<FieldsHostUiState> =
        combine(lists, transient, hostChrome) { currentLists, currentTransient, chrome ->
            projectHost(currentLists, currentTransient, chrome)
        }.stateIn(scope, SharingStarted.Eagerly, FieldsHostUiState())

    init {
        scope.launch { source.events.collect(::handleEvent) }
        scope.launch {
            source.editorOperationState.collect { editorState ->
                if (editorState is FieldEditorOperationState.Saved) {
                    transient.update { it.copy(editor = null) }
                    commands.resetEditorOperationState()
                }
            }
        }
        scope.launch {
            source.fields.collect { fields ->
                val filters = dynamicFilters(fields)
                transient.update { current ->
                    if (current.activeFilter == FIELDS_FILTER_ALL ||
                        current.activeFilter in filters
                    ) {
                        current
                    } else {
                        current.copy(activeFilter = FIELDS_FILTER_ALL)
                    }
                }
            }
        }
        scope.launch {
            state.collect { ui ->
                if (!hasLoggedFirstBatchRender && ui.rows.isNotEmpty()) {
                    hasLoggedFirstBatchRender = true
                    val elapsed = StartupTrace.elapsedSinceLoginStartMsOrNull()
                    if (elapsed != null) {
                        AppLogger.info(
                            "StartupTrace",
                            "event=fields_first_batch_rendered count=${ui.rows.size} elapsed_ms=$elapsed"
                        )
                    } else {
                        AppLogger.info(
                            "StartupTrace",
                            "event=fields_first_batch_rendered count=${ui.rows.size}"
                        )
                    }
                }
            }
        }
        commands.updateSearch("", SearchFieldBy.KEY)
    }

    // ---------------------------------------------------------------- actions

    fun onAction(action: FieldsAction) {
        when (action) {
            is FieldsAction.QueryChanged -> {
                transient.update { it.copy(query = action.query) }
                commands.updateSearch(action.query, SearchFieldBy.KEY)
            }

            is FieldsAction.TagFilterChanged ->
                transient.update { it.copy(activeFilter = action.filter) }

            FieldsAction.SortMenuToggled ->
                transient.update { it.copy(sortExpanded = !it.sortExpanded) }

            is FieldsAction.SortOptionSelected -> selectSort(action.parameterName)

            is FieldsAction.SelectionToggled ->
                findField(action.key)?.let(commands::toggleFieldSelection)

            FieldsAction.SelectionCleared -> commands.clearSelectedFields()

            is FieldsAction.CardTapped -> findField(action.key)?.let { field ->
                withSensitiveAccess(field) {
                    transient.update { it.copy(detail = field) }
                }
            }

            is FieldsAction.CopyRequested -> findField(action.key)?.let { field ->
                withSensitiveAccess(field) {
                    copyToClipboard(field)
                }
            }

            FieldsAction.AddFieldRequested ->
                transient.update { it.copy(editor = FieldsEditorTarget.Add) }

            FieldsAction.DeleteSelectionRequested -> {
                val snapshot = source.selectedFields.value
                if (snapshot.isNotEmpty()) {
                    deleteFields(snapshot, "Deleted ${snapshot.size} fields")
                }
            }

            FieldsAction.SendFlowPrimaryClicked -> advanceSendFlow()

            FieldsAction.CloudInboxRequested -> requestCloudInbox()

            FieldsAction.SettingsRequested ->
                emitEffect(FieldsEffect.Navigate(FieldsNavigationTarget.SETTINGS))

            FieldsAction.ChangePasswordRequested ->
                transient.update { it.copy(changePasswordVisible = true) }

            FieldsAction.StatsRequested ->
                transient.update { it.copy(statsVisible = true) }

            FieldsAction.LogoutRequested -> {
                commands.clearSelectedFields()
                emitEffect(FieldsEffect.Logout)
            }

            is FieldsAction.SectionSelected -> {
                val target = when (action.tab) {
                    FieldsSectionTab.FIELDS -> null
                    FieldsSectionTab.CONNECT -> FieldsNavigationTarget.CONNECTORS
                    FieldsSectionTab.CONTACTS -> FieldsNavigationTarget.USERS_SECTION
                    FieldsSectionTab.REQUESTS -> FieldsNavigationTarget.REQUESTS_SECTION
                }
                target?.let { emitEffect(FieldsEffect.Navigate(it)) }
            }
        }
    }

    // ------------------------------------------------------------ host events

    fun dismissDetail() {
        transient.update { it.copy(detail = null) }
    }

    fun duplicateDetailField() {
        val field = transient.value.detail ?: return
        transient.update { it.copy(editor = FieldsEditorTarget.Copy(field)) }
    }

    fun editDetailField() {
        val field = transient.value.detail ?: return
        transient.update { it.copy(detail = null, editor = FieldsEditorTarget.Update(field)) }
    }

    fun editDetailTag() {
        val field = transient.value.detail ?: return
        transient.update { it.copy(detail = null, quickTag = field) }
    }

    fun deleteDetailField() {
        val field = transient.value.detail ?: return
        deleteFields(listOf(field), "Deleted 1 field")
    }

    fun copyDetailValue() {
        val field = transient.value.detail ?: return
        copyToClipboard(field)
    }

    fun setDetailMcpShareable(shareable: Boolean) {
        val field = transient.value.detail ?: return
        commands.setMcpShareable(field, shareable)
        transient.update { it.copy(detail = field.copy(isMcpShareable = shareable)) }
    }

    fun dismissEditor() {
        transient.update { it.copy(editor = null) }
        commands.resetEditorOperationState()
    }

    fun submitEditor(field: FieldDomain) {
        when (val target = transient.value.editor) {
            FieldsEditorTarget.Add -> {
                transient.update {
                    it.copy(lastFlow = AddFlow.ADD, lastSubmittedKey = field.key)
                }
                commands.submitEditorAddField(field)
            }

            is FieldsEditorTarget.Copy -> {
                transient.update {
                    it.copy(lastFlow = AddFlow.COPY, lastSubmittedKey = field.key)
                }
                commands.submitEditorAddField(field)
            }

            is FieldsEditorTarget.Update -> {
                transient.update { it.copy(lastFlow = AddFlow.NONE) }
                commands.submitEditorUpdateField(
                    target.target,
                    field.copy(dateAdded = target.target.dateAdded)
                )
            }

            null -> Unit
        }
    }

    fun recoverPreviousValue() {
        val target = (transient.value.editor as? FieldsEditorTarget.Update)?.target ?: return
        commands.recoverPreviousValue(target)
    }

    fun submitTag(tagName: Tag) {
        val field = transient.value.quickTag ?: return
        transient.update { it.copy(quickTag = null) }
        commands.updateField(field, field.copy(tag = tagName.getSafeTag()))
    }

    fun dismissTagEditor() {
        transient.update { it.copy(quickTag = null) }
    }

    fun dismissStats() {
        transient.update { it.copy(statsVisible = false) }
    }

    fun dismissCloudInbox() {
        transient.update { it.copy(cloudInboxVisible = false) }
    }

    fun acceptCloudInbox(item: CloudInboxItem) {
        val ownerEmail = host.ownerEmail()
        if (ownerEmail.isBlank()) {
            emitMessage("User not logged in")
            return
        }
        commands.acceptCloudInboxItem(ownerEmail, item)
    }

    fun rejectCloudInbox(item: CloudInboxItem) {
        val ownerEmail = host.ownerEmail()
        if (ownerEmail.isBlank()) {
            emitMessage("User not logged in")
            return
        }
        commands.rejectCloudInboxItem(ownerEmail, item)
    }

    fun dismissChangePassword() {
        transient.update { it.copy(changePasswordVisible = false) }
    }

    fun submitChangePassword(oldPassword: String, newPassword: String, repeatNewPassword: String) {
        host.changePassword(oldPassword, newPassword, repeatNewPassword)
    }

    /** Refresh the non-flow cached-user probe used by the send CTA. */
    fun refreshCachedUsers() {
        hasCachedUser.value = source.anyCachedUser()
    }

    fun onScreenStopped() {
        commands.setSelectedFields(source.selectedFields.value)
        transient.update { current ->
            current.copy(
                query = "",
                detail = null,
                quickTag = null,
                editor = if (current.editor is FieldsEditorTarget.Copy) null else current.editor
            )
        }
        commands.updateSearch("", SearchFieldBy.KEY)
    }

    fun onUndoDelete() {
        val pending = transient.value.pendingUndo
        if (pending.isEmpty()) return
        transient.update { it.copy(pendingUndo = emptyList()) }
        commands.restoreDeletedFields(pending)
    }

    // ------------------------------------------------------------- projection

    private fun project(
        lists: ListsSnapshot,
        environment: EnvironmentSnapshot,
        transient: Transient
    ): FieldsUiState {
        val filters = dynamicFilters(lists.all)
        val activeFilter = if (transient.activeFilter in filters) {
            transient.activeFilter
        } else {
            FIELDS_FILTER_ALL
        }
        val visible = lists.filtered.filter { field ->
            activeFilter == FIELDS_FILTER_ALL ||
                field.tag.toTagString().equals(activeFilter, ignoreCase = true)
        }
        val selectedKeys = lists.selected
            .mapTo(mutableSetOf()) { it.key.trim().lowercase() }
        val fieldsLoading = environment.session.started && !environment.session.fieldsComplete
        val cloudStatus = cloudUiStatus(environment.cloud)

        return FieldsUiState(
            rows = visible.map { field ->
                field.toRow(isSelected = field.key.trim().lowercase() in selectedKeys)
            },
            totalCount = lists.all.size,
            visibleCount = visible.size,
            selectedCount = lists.selected.size,
            filters = filters,
            filterCounts = filterCounts(lists.all, filters),
            activeFilter = activeFilter,
            query = transient.query,
            sort = FieldsSortUi(
                selectedLabel = lists.sortBy.label,
                expanded = transient.sortExpanded,
                options = SortByParameter.entries.map { parameter ->
                    FieldsSortOptionUi(
                        parameterName = parameter.name,
                        label = parameter.label,
                        ascending = lists.ascending[parameter] ?: true,
                        isSelected = parameter == lists.sortBy
                    )
                }
            ),
            load = FieldsLoadUi(
                showPartialBanner = fieldsLoading && visible.isNotEmpty(),
                showSkeleton = fieldsLoading && visible.isEmpty() &&
                    transient.query.isBlank() && activeFilter == FIELDS_FILTER_ALL
            ),
            cloud = FieldsCloudUi(
                ready = cloudStatus.ready,
                disabledDetail = cloudStatus.detail,
                accessibilityLabel = if (cloudStatus.ready) {
                    "Open cloud inbox"
                } else {
                    "Cloud unavailable"
                },
                statusLabel = cloudStatus.label
            ),
            sendCta = sendCta(
                hasSelectedFields = lists.selected.isNotEmpty(),
                hasSelectedUsers = environment.hasCachedUser
            ),
            showBuildVaultNudge = shouldShowBuildVaultNudge(
                totalFieldCount = lists.all.size,
                query = transient.query,
                activeFilter = activeFilter
            ),
            layout = FieldsLayoutUi(
                compactList = environment.settings.compactListMode,
                copyLongPressMillis = environment.settings.copyLongPressMillis.toLong()
            )
        )
    }

    private fun projectHost(
        lists: ListsSnapshot,
        transient: Transient,
        chrome: HostChrome
    ): FieldsHostUiState {
        val filters = dynamicFilters(lists.all)
        val activeFilter = if (transient.activeFilter in filters) {
            transient.activeFilter
        } else {
            FIELDS_FILTER_ALL
        }
        val visible = lists.filtered.count { field ->
            activeFilter == FIELDS_FILTER_ALL ||
                field.tag.toTagString().equals(activeFilter, ignoreCase = true)
        }
        val editor = transient.editor
        val editorTarget = (editor as? FieldsEditorTarget.Update)?.target
        val editorState = chrome.editorState

        return FieldsHostUiState(
            detailField = transient.detail,
            editor = editor,
            editorSaving = editorState is FieldEditorOperationState.Saving,
            editorError = (editorState as? FieldEditorOperationState.Failed)?.message,
            canRecoverPreviousValue = editorTarget != null && chrome.recoverableKeys.contains(
                editorTarget.key.trim().lowercase()
            ),
            tagEditorField = transient.quickTag,
            stats = if (transient.statsVisible) {
                FieldsStatsUi(
                    total = lists.all.size,
                    visible = visible,
                    showVisible = visible != lists.all.size ||
                        activeFilter != FIELDS_FILTER_ALL ||
                        transient.query.isNotBlank(),
                    tagCounts = buildFieldTagCounts(lists.all)
                )
            } else {
                null
            },
            cloudInboxVisible = transient.cloudInboxVisible,
            cloudInboxLoading = chrome.cloudInboxLoading,
            cloudInboxItems = chrome.cloudInboxItems,
            changePasswordVisible = transient.changePasswordVisible,
            changePasswordBusy = chrome.loading
        )
    }

    private fun FieldDomain.toRow(isSelected: Boolean): FieldRowUi {
        val sensitive = FieldValueTypes.isSensitive(value)
        return FieldRowUi(
            key = key,
            valueDisplay = FieldValueTypes.displayData(value),
            tag = tag.toFieldTagUi(),
            typedValueLabel = typedValueLabel(),
            alias = if (sensitive) SENSITIVE_MASK else keyAlias.takeIf { it.isNotBlank() },
            isSensitive = sensitive,
            isSelected = isSelected,
            dateAddedEpochMs = dateAdded.toEpochMilli()
        )
    }

    private fun filterCounts(fields: List<FieldDomain>, filters: List<String>): Map<String, Int> {
        if (fields.isEmpty()) return mapOf(FIELDS_FILTER_ALL to 0)
        val counts = mutableMapOf<String, Int>(FIELDS_FILTER_ALL to fields.size)
        fields.forEach { field ->
            val name = field.tag.toTagString().trim()
            if (name.isBlank()) return@forEach
            val match = filters.firstOrNull { it.equals(name, ignoreCase = true) } ?: return@forEach
            counts[match] = (counts[match] ?: 0) + 1
        }
        return counts
    }

    private fun dynamicFilters(fields: List<FieldDomain>): List<String> {
        val tags = fields
            .map { it.tag.toTagString().trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
        return listOf(FIELDS_FILTER_ALL) + tags
    }

    private fun selectSort(parameterName: String) {
        val parameter = SortByParameter.entries.firstOrNull { it.name == parameterName } ?: return
        val selected = source.sortByParameter.value
        val currentAscending = source.ascendingSortByMap.value[parameter] ?: true
        val nextAscending = if (parameter == selected) !currentAscending else currentAscending
        commands.updateSort(parameter, nextAscending)
        transient.update { it.copy(sortExpanded = false) }
    }

    private fun advanceSendFlow() {
        val selected = source.selectedFields.value
        if (selected.isEmpty()) return
        commands.setSelectedFields(selected)
        val destination = if (hasCachedUser.value) {
            FieldsNavigationTarget.SEND_FIELD_REVIEW
        } else {
            FieldsNavigationTarget.SEND_CONTACTS
        }
        emitEffect(FieldsEffect.Navigate(destination))
    }

    private fun requestCloudInbox() {
        val cloudStatus = cloudUiStatus(source.cloudState.value)
        if (!cloudStatus.ready) {
            emitMessage(cloudStatus.detail)
            return
        }
        val ownerEmail = host.ownerEmail()
        if (ownerEmail.isBlank()) {
            emitMessage("User not logged in")
            return
        }
        val settings = source.settings.value
        if (settings.wifiOnlyCloudSync && !host.isOnWifi()) {
            emitMessage("Wi-Fi only sync is enabled. Connect to Wi-Fi to continue.")
            return
        }
        val openInbox = {
            transient.update { it.copy(cloudInboxVisible = true) }
            commands.loadCloudInbox(ownerEmail)
        }
        if (settings.requireBiometricForCloudInbox) {
            host.authenticateCloudInbox(openInbox, ::emitMessage)
        } else {
            openInbox()
        }
    }

    private fun copyToClipboard(field: FieldDomain) {
        host.copyToClipboard(
            text = FieldValueContract.parse(field.value).plainData,
            sensitive = FieldValueTypes.isSensitive(field.value),
            clearAfterSeconds = source.settings.value.clipboardAutoClearSeconds
        )
        emitMessage("Value copied to clipboard")
    }

    private fun withSensitiveAccess(field: FieldDomain, onAuthorized: () -> Unit) {
        if (!FieldValueTypes.isSensitive(field.value)) {
            onAuthorized()
            return
        }
        host.authenticateSensitive(onAuthorized, ::emitMessage)
    }

    private fun deleteFields(fields: List<FieldDomain>, message: String) {
        transient.update {
            it.copy(
                suppressNextMultiDeleted = true,
                pendingUndo = fields,
                detail = null
            )
        }
        commands.deleteFields(fields)
        commands.clearSelectedFields()
        emitEffect(FieldsEffect.ShowUndoMessage(message))
    }

    private fun findField(key: String): FieldDomain? =
        source.fields.value.firstOrNull {
            it.key.trim().equals(key.trim(), ignoreCase = true)
        }

    private fun sendCta(
        hasSelectedFields: Boolean,
        hasSelectedUsers: Boolean
    ): FieldsSendCtaUi? = when {
        !hasSelectedFields -> null
        !hasSelectedUsers -> FieldsSendCtaUi(
            label = "Select Contacts",
            contentDescription = "Select contacts to receive the selected fields",
            destination = FieldsSendDestination.CONTACTS
        )

        else -> FieldsSendCtaUi(
            label = "Review & send",
            contentDescription = "Review selected fields and contacts",
            destination = FieldsSendDestination.FIELD_REVIEW
        )
    }

    // ----------------------------------------------------------------- events

    private fun handleEvent(event: FieldEvent) {
        when (event) {
            is FieldEvent.Saved -> {
                val flow = transient.value.lastFlow
                val key = transient.value.lastSubmittedKey.orEmpty()
                transient.update { it.copy(editor = null, lastFlow = AddFlow.NONE) }
                emitMessage(
                    if (flow == AddFlow.COPY) {
                        "Copied field '$key' added"
                    } else {
                        "Field '$key' added"
                    }
                )
            }

            is FieldEvent.AlreadyExists -> {
                val flow = transient.value.lastFlow
                val key = transient.value.lastSubmittedKey.orEmpty()
                transient.update { it.copy(lastFlow = AddFlow.NONE) }
                emitMessage(
                    if (flow == AddFlow.COPY) {
                        "Copied field '$key' already exists"
                    } else {
                        "Field '$key' already exists"
                    }
                )
            }

            is FieldEvent.MultiDeleted -> {
                if (transient.value.suppressNextMultiDeleted) {
                    transient.update { it.copy(suppressNextMultiDeleted = false) }
                } else {
                    emitMessage("Deleted ${event.keys.size} fields")
                }
            }

            is FieldEvent.ValueUpdated -> emitMessage("Value updated for '${event.key}'")
            is FieldEvent.AliasUpdated -> emitMessage("Alias updated for '${event.key}'")
            is FieldEvent.TagUpdated -> emitMessage("Tag updated for '${event.key}'")
            is FieldEvent.ValueRecovered -> emitMessage("Previous value recovered for '${event.key}'")
            is FieldEvent.FetchError -> emitMessage(cloudErrorMessage(event.throwable))
            is FieldEvent.CloudInboxLoaded ->
                emitMessage("Pending cloud items: ${event.count}. Review one by one.")

            FieldEvent.CloudInboxEmpty -> emitMessage("No pending cloud items")

            is FieldEvent.CloudInboxRejected -> emitMessage(
                if (event.backendAcknowledged) {
                    "Item rejected and removed from cloud inbox"
                } else {
                    "Item rejected locally. Backend acknowledgement unavailable."
                }
            )

            is FieldEvent.CloudInboxAccepted -> emitMessage(
                if (event.backendAcknowledged) {
                    "Item accepted and acknowledged"
                } else {
                    "Item accepted. Backend acknowledgement unavailable."
                }
            )

            FieldEvent.NoNewFields -> emitMessage("No fields loaded")

            is FieldEvent.FetchedFromCloud -> {
                val message = buildString {
                    if (event.count > 0) {
                        append("Loaded ${event.count} fields")
                    } else {
                        append("No fields loaded")
                    }
                    if (event.loadedKeys.isNotEmpty()) {
                        append(". Loaded: ")
                        append(event.loadedKeys.joinToString(", "))
                    }
                    if (event.preDownloadedKeys.isNotEmpty()) {
                        append(". Pre-downloaded: ")
                        append(event.preDownloadedKeys.joinToString(", "))
                    }
                }
                emitMessage(message)
            }

            FieldEvent.PasswordChanged -> {
                transient.update { it.copy(changePasswordVisible = false) }
                commands.clearSelectedFields()
                emitEffect(FieldsEffect.Navigate(FieldsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE))
            }

            is FieldEvent.Error ->
                emitMessage(event.throwable.message ?: "An error occurred")

            else -> Unit
        }
    }

    private fun emitMessage(message: String) {
        _effects.tryEmit(FieldsEffect.ShowMessage(message))
    }

    private fun emitEffect(effect: FieldsEffect) {
        _effects.tryEmit(effect)
    }
}
