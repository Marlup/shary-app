package com.shary.app.ui.screens.request.presentation

import com.shary.app.application.request.RequestDraftFieldAddOutcome
import com.shary.app.application.request.RequestInboxDecisionState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.events.RequestEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.ui.screens.request.contract.RequestRowUi
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsCloudUi
import com.shary.app.ui.screens.request.contract.RequestsDockDestination
import com.shary.app.ui.screens.request.contract.RequestsDockUi
import com.shary.app.ui.screens.request.contract.RequestsEffect
import com.shary.app.ui.screens.request.contract.RequestsEmptyUi
import com.shary.app.ui.screens.request.contract.RequestsLayoutUi
import com.shary.app.ui.screens.request.contract.RequestsNavigationTarget
import com.shary.app.ui.screens.request.contract.RequestsSectionTab
import com.shary.app.ui.screens.request.contract.RequestsShelfDestination
import com.shary.app.ui.screens.request.contract.RequestsShelfUi
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.filterRequestsByQuery
import com.shary.app.ui.screens.request.findRequestById
import com.shary.app.ui.screens.utils.cloudErrorMessage
import com.shary.app.ui.utils.cloudUiStatus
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
 * Projects the Requests ViewModel/state flows into [RequestsUiState] and routes
 * [RequestsAction]s back to the ViewModels.
 *
 * Received selection is the active received request; sent selection is the
 * outgoing requested-key draft. They are intentionally not merged into one key
 * set. The presenter owns transient UI state (query, open dialogs, undo
 * snapshot) so every variant sees the same screen session, while Android
 * capabilities stay in [RequestsHostGateway] and the shared dialogs render from
 * [RequestsHostUiState].
 */
class RequestsPresenter(
    private val source: RequestsStateSource,
    private val commands: RequestsCommandSink,
    private val host: RequestsHostGateway,
    private val scope: CoroutineScope
) {
    private data class Transient(
        val query: String = "",
        val detailRequestId: String? = null,
        val addRequestVisible: Boolean = false,
        val matchDialogVisible: Boolean = false,
        val inboxVisible: Boolean = false,
        val changePasswordVisible: Boolean = false,
        val pendingUndo: List<FieldDomain> = emptyList()
    )

    private data class RequestsSnapshot(
        val received: List<RequestDomain>,
        val sent: List<RequestDomain>,
        val workflow: RequestWorkflowState,
        val draftFields: List<FieldDomain>,
        val storedFields: List<FieldDomain>
    )

    private data class EnvironmentSnapshot(
        val cloud: CloudState,
        val settings: AppSettings
    )

    private data class InboxChrome(
        val items: List<CloudInboxItem>,
        val loading: Boolean,
        val decision: RequestInboxDecisionState,
        val fieldLoading: Boolean
    )

    private val transient = MutableStateFlow(Transient())
    private val _effects = MutableSharedFlow<RequestsEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<RequestsEffect> = _effects.asSharedFlow()

    private val requests = combine(
        source.receivedRequests,
        source.sentRequests,
        source.requestWorkflow,
        source.draftFields,
        source.fields
    ) { received, sent, workflow, draftFields, storedFields ->
        RequestsSnapshot(received, sent, workflow, draftFields, storedFields)
    }

    private val environment = combine(
        source.cloudState,
        source.settings
    ) { cloud, settings ->
        EnvironmentSnapshot(cloud, settings)
    }

    private val inboxChrome = combine(
        source.requestInboxItems,
        source.isRequestInboxLoading,
        source.requestInboxDecisionState,
        source.isFieldLoading
    ) { items, loading, decision, fieldLoading ->
        InboxChrome(items, loading, decision, fieldLoading)
    }

    val state: StateFlow<RequestsUiState> =
        combine(requests, environment, transient) { current, env, ui -> project(current, env, ui) }
            .stateIn(scope, SharingStarted.Eagerly, RequestsUiState())

    val hostState: StateFlow<RequestsHostUiState> =
        combine(requests, transient, inboxChrome) { current, ui, chrome ->
            projectHost(current, ui, chrome)
        }.stateIn(scope, SharingStarted.Eagerly, RequestsHostUiState())

    init {
        scope.launch { source.requestEvents.collect(::handleRequestEvent) }
        scope.launch { source.fieldEvents.collect(::handleFieldEvent) }
    }

    // ---------------------------------------------------------------- actions

    fun onAction(action: RequestsAction) {
        when (action) {
            is RequestsAction.QueryChanged -> updateQuery(action.query)

            is RequestsAction.ModeSelected -> {
                transient.update { it.copy(detailRequestId = null) }
                commands.setListMode(action.mode.toDomainMode())
            }

            is RequestsAction.CardTapped ->
                transient.update { it.copy(detailRequestId = action.requestId) }

            is RequestsAction.SelectionToggled -> toggleReceivedSelection(action.requestId)

            is RequestsAction.MatchRequested -> requestMatchForRow(action.requestId)

            RequestsAction.ClearSelectionClicked -> clearSelection()

            RequestsAction.DockPrimaryClicked -> {
                if (currentMode() == RequestListMode.RECEIVED) {
                    transient.update { it.copy(matchDialogVisible = true) }
                } else {
                    transient.update { it.copy(addRequestVisible = true) }
                }
            }

            RequestsAction.DeleteDraftFieldsRequested -> deleteDraftFields()

            RequestsAction.ShelfPrimaryClicked -> {
                if (currentMode() == RequestListMode.SENT) {
                    transient.update { it.copy(addRequestVisible = true) }
                } else {
                    emitMessage("Select a received request first")
                }
            }

            RequestsAction.EmptyActionClicked -> handleEmptyAction()

            RequestsAction.CloudInboxClicked -> openRequestInbox()

            RequestsAction.SettingsRequested ->
                emitEffect(RequestsEffect.Navigate(RequestsNavigationTarget.SETTINGS))

            RequestsAction.ChangePasswordRequested ->
                transient.update { it.copy(changePasswordVisible = true) }

            RequestsAction.LogoutRequested -> {
                commands.clearFieldSelection()
                emitEffect(RequestsEffect.Logout)
            }

            is RequestsAction.SectionSelected -> {
                val target = when (action.tab) {
                    RequestsSectionTab.FIELDS -> RequestsNavigationTarget.FIELDS_SECTION
                    RequestsSectionTab.CONNECT -> RequestsNavigationTarget.CONNECTORS_SECTION
                    RequestsSectionTab.CONTACTS -> RequestsNavigationTarget.CONTACTS_SECTION
                    RequestsSectionTab.REQUESTS -> null
                }
                target?.let { emitEffect(RequestsEffect.Navigate(it)) }
            }
        }
    }

    // ------------------------------------------------------------ host events

    fun dismissDetail() {
        transient.update { it.copy(detailRequestId = null) }
    }

    fun openMatchFromDetail() {
        val detailId = transient.value.detailRequestId ?: return
        if (currentMode() != RequestListMode.RECEIVED) return
        val request = findActiveRequest(detailId) ?: return
        val workflow = source.requestWorkflow.value
        val isActive = workflow.activeReceivedRequest?.id == request.id
        val canMatch = isActive || commands.setActiveReceivedRequest(request)
        if (canMatch) {
            transient.update { it.copy(detailRequestId = null, matchDialogVisible = true) }
        } else {
            emitMessage("This request has no verified requester identity")
        }
    }

    fun dismissAddRequest() {
        transient.update { it.copy(addRequestVisible = false) }
    }

    fun submitAddRequestedField(key: String, keyAlias: String): RequestDraftFieldAddOutcome {
        val outcome = commands.addDraftField(
            FieldDomain.initialize().copy(key = key, value = "", keyAlias = keyAlias)
        )
        if (outcome == RequestDraftFieldAddOutcome.ADDED) {
            transient.update { it.copy(addRequestVisible = false) }
            emitMessage("Requested key '$key' added")
        }
        return outcome
    }

    fun dismissMatch() {
        transient.update { it.copy(matchDialogVisible = false) }
    }

    /** Used by the shared matching dialog to add a new vault field inline. */
    fun addStoredField(field: FieldDomain) {
        commands.addField(field)
    }

    fun submitMatch(selected: List<FieldDomain>) {
        scope.launch {
            val responseRequestId = commands.prepareResponse(selected)
            if (responseRequestId != null) {
                transient.update { it.copy(matchDialogVisible = false) }
                emitEffect(RequestsEffect.OpenResponseReview(responseRequestId))
            } else {
                emitMessage("Unable to persist the response review draft")
            }
        }
    }

    fun dismissInbox() {
        transient.update { it.copy(inboxVisible = false) }
    }

    fun acceptInboxItem(item: CloudInboxItem) = decideInboxItem(item, accept = true)

    fun rejectInboxItem(item: CloudInboxItem) = decideInboxItem(item, accept = false)

    fun consumeInboxReceipt(hasMoreItems: Boolean) {
        commands.consumeRequestInboxDecisionReceipt()
        if (!hasMoreItems) {
            transient.update { it.copy(inboxVisible = false) }
        }
    }

    fun dismissChangePassword() {
        transient.update { it.copy(changePasswordVisible = false) }
    }

    fun submitChangePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        host.changePassword(oldPassword, newPassword, repeatNewPassword)
    }

    fun onUndoDelete() {
        val pending = transient.value.pendingUndo
        if (pending.isEmpty()) return
        transient.update { it.copy(pendingUndo = emptyList()) }
        commands.restoreDraftFields(pending)
    }

    // ------------------------------------------------------------- projection

    private fun project(
        snapshot: RequestsSnapshot,
        environment: EnvironmentSnapshot,
        transient: Transient
    ): RequestsUiState {
        val mode = snapshot.workflow.mode
        val requests = snapshot.requestsFor(mode)
        val visible = filterRequestsByQuery(requests, transient.query)
        val receivedMode = mode == RequestListMode.RECEIVED
        val cloudReady = cloudUiStatus(environment.cloud).ready

        return RequestsUiState(
            mode = mode.toContractMode(),
            query = transient.query,
            rows = visible.map { request -> request.toRow(snapshot.workflow, mode) },
            receivedCount = snapshot.received.size,
            visibleCount = visible.size,
            empty = emptyState(visible, transient.query, mode),
            dock = dockState(snapshot.draftFields, receivedMode),
            shelf = shelfState(receivedMode),
            cloud = RequestsCloudUi(
                ready = cloudReady,
                contentDescription = if (cloudReady) {
                    "Open request cloud inbox"
                } else {
                    "Cloud unavailable"
                }
            ),
            layout = RequestsLayoutUi(compactList = environment.settings.compactListMode)
        )
    }

    private fun projectHost(
        snapshot: RequestsSnapshot,
        transient: Transient,
        chrome: InboxChrome
    ): RequestsHostUiState {
        val mode = snapshot.workflow.mode
        val detailRequest = findRequestById(
            snapshot.requestsFor(mode),
            transient.detailRequestId
        )
        val detail = detailRequest?.let { request ->
            val responseDraft = snapshot.workflow.responseDraft
                ?.takeIf { draft -> draft.requestId == request.id }
            val matchedFieldCount = responseDraft?.matchedFieldKeys?.size
            val showPrimaryAction = mode == RequestListMode.RECEIVED && !request.responded
            RequestDetailUi(
                request = request,
                mode = mode,
                matchedFieldCount = matchedFieldCount,
                primaryActionLabel = if (showPrimaryAction) {
                    if ((matchedFieldCount ?: 0) > 0) "Continue matching" else "Match fields"
                } else {
                    null
                }
            )
        }

        return RequestsHostUiState(
            detail = detail,
            addRequestVisible = transient.addRequestVisible && mode == RequestListMode.SENT,
            match = if (transient.matchDialogVisible && mode == RequestListMode.RECEIVED) {
                RequestsMatchUi(
                    storedFields = snapshot.storedFields,
                    requestFields = snapshot.draftFields
                )
            } else {
                null
            },
            inboxVisible = transient.inboxVisible,
            inboxLoading = chrome.loading,
            inboxItems = chrome.items,
            inboxDecisionState = chrome.decision,
            changePasswordVisible = transient.changePasswordVisible,
            changePasswordBusy = chrome.fieldLoading
        )
    }

    private fun RequestsSnapshot.requestsFor(mode: RequestListMode): List<RequestDomain> =
        if (mode == RequestListMode.SENT) sent else received

    private fun RequestDomain.toRow(
        workflow: RequestWorkflowState,
        mode: RequestListMode
    ): RequestRowUi {
        val receivedMode = mode == RequestListMode.RECEIVED
        return RequestRowUi(
            id = id,
            senderName = user.ifBlank { "Unknown sender" },
            timestampLabel = dateAdded.toRequestTimestampLabel(),
            fieldKeys = fields.map { it.key },
            fieldCount = fields.size,
            statusLabel = cardStatusLabel(mode),
            statusTone = cardStatusTone(mode),
            isActive = receivedMode && workflow.activeReceivedRequest?.id == id,
            showMatchAction = receivedMode
        )
    }

    private fun emptyState(
        visible: List<RequestDomain>,
        query: String,
        mode: RequestListMode
    ): RequestsEmptyUi {
        if (visible.isNotEmpty()) return RequestsEmptyUi()
        return when {
            query.isNotBlank() -> RequestsEmptyUi(
                title = "No matching requests",
                body = "Try a different sender, recipient, or field key",
                actionLabel = "Clear search"
            )

            mode == RequestListMode.SENT -> RequestsEmptyUi(
                title = "No sent requests",
                body = "Define what you need from others and send a request",
                actionLabel = "Add requested key"
            )

            else -> RequestsEmptyUi(
                title = "No received requests",
                body = "Incoming requests will appear here",
                actionLabel = "Sync from cloud"
            )
        }
    }

    private fun dockState(
        draftFields: List<FieldDomain>,
        receivedMode: Boolean
    ): RequestsDockUi? {
        if (draftFields.isEmpty()) return null
        return RequestsDockUi(
            selectedCount = draftFields.size,
            primaryLabel = if (receivedMode) "Match fields" else "Add requested key",
            primaryContentDescription = if (receivedMode) {
                "Match selected request fields"
            } else {
                "Add requested key"
            },
            primaryDestination = if (receivedMode) {
                RequestsDockDestination.MATCH_FIELDS
            } else {
                RequestsDockDestination.ADD_REQUESTED_KEY
            },
            canDeleteSelection = !receivedMode
        )
    }

    private fun shelfState(receivedMode: Boolean): RequestsShelfUi = RequestsShelfUi(
        primaryLabel = if (receivedMode) "Match fields" else "Add requested key",
        primaryContentDescription = if (receivedMode) {
            "Select a received request to match"
        } else {
            "Add request"
        },
        primaryDestination = if (receivedMode) {
            RequestsShelfDestination.MATCH_FIELDS
        } else {
            RequestsShelfDestination.ADD_REQUEST
        }
    )

    // -------------------------------------------------------------- behaviours

    private fun updateQuery(query: String) {
        if (query == transient.value.query) return
        transient.update { it.copy(detailRequestId = null) }
        if (currentMode() == RequestListMode.RECEIVED) {
            commands.clearActiveReceivedRequest()
        }
        transient.update { it.copy(query = query) }
    }

    private fun toggleReceivedSelection(requestId: String) {
        if (currentMode() != RequestListMode.RECEIVED) return
        val request = findActiveRequest(requestId) ?: return
        if (source.requestWorkflow.value.activeReceivedRequest?.id == request.id) {
            commands.clearActiveReceivedRequest()
        } else if (!commands.setActiveReceivedRequest(request)) {
            emitMessage("This request is completed or has no verified requester identity")
        }
    }

    private fun requestMatchForRow(requestId: String) {
        if (currentMode() != RequestListMode.RECEIVED) return
        val request = findActiveRequest(requestId) ?: return
        val isActive = source.requestWorkflow.value.activeReceivedRequest?.id == request.id
        if (isActive) {
            transient.update { it.copy(matchDialogVisible = true) }
        } else {
            emitMessage("Select this request before matching fields")
        }
    }

    private fun clearSelection() {
        if (currentMode() == RequestListMode.SENT) {
            commands.clearDraftFields()
        } else {
            commands.clearActiveReceivedRequest()
        }
    }

    private fun deleteDraftFields() {
        val snapshot = source.draftFields.value.toList()
        commands.clearDraftFields()
        transient.update { it.copy(pendingUndo = snapshot) }
        emitEffect(RequestsEffect.ShowUndoMessage("Deleted ${snapshot.size} drafted fields"))
    }

    private fun handleEmptyAction() {
        val current = transient.value
        if (current.query.isNotBlank()) {
            transient.update { it.copy(query = "") }
            return
        }
        if (currentMode() == RequestListMode.SENT) {
            transient.update { it.copy(addRequestVisible = true) }
            return
        }
        if (!cloudUiStatus(source.cloudState.value).ready) {
            emitMessage("Cloud unavailable or not verified")
            return
        }
        openRequestInbox()
    }

    private fun openRequestInbox() {
        if (!cloudUiStatus(source.cloudState.value).ready) {
            emitMessage("Cloud unavailable or not verified")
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
            transient.update { it.copy(inboxVisible = true) }
            commands.loadRequestInbox(ownerEmail)
        }
        if (settings.requireBiometricForCloudInbox) {
            host.authenticateCloudInbox(openInbox, ::emitMessage)
        } else {
            openInbox()
        }
    }

    private fun decideInboxItem(item: CloudInboxItem, accept: Boolean) {
        val ownerEmail = host.ownerEmail()
        if (ownerEmail.isBlank()) {
            emitMessage("User not logged in")
            return
        }
        if (accept) {
            commands.acceptRequestInboxItem(ownerEmail, item)
        } else {
            commands.rejectRequestInboxItem(ownerEmail, item)
        }
    }

    private fun findActiveRequest(requestId: String): RequestDomain? = findRequestById(
        source.requestWorkflow.value.let { workflow ->
            if (workflow.mode == RequestListMode.SENT) {
                source.sentRequests.value
            } else {
                source.receivedRequests.value
            }
        },
        requestId
    )

    private fun currentMode(): RequestListMode = source.requestWorkflow.value.mode

    // ----------------------------------------------------------------- events

    private fun handleRequestEvent(event: RequestEvent) {
        when (event) {
            is RequestEvent.FetchedFromCloud -> emitMessage(
                if (event.matchedCount > 0) {
                    "Fetched and matched ${event.matchedCount} fields from request"
                } else {
                    "No requests found in cloud"
                }
            )

            is RequestEvent.FetchError -> emitMessage(cloudErrorMessage(event.throwable))

            is RequestEvent.ResponseStatusUpdateFailed -> emitMessage(
                event.throwable.message ?: "Unable to update the received request status"
            )

            is RequestEvent.CloudInboxLoaded ->
                emitMessage("Pending cloud requests: ${event.count}. Review one by one.")

            RequestEvent.CloudInboxEmpty -> emitMessage("No pending request items")

            is RequestEvent.CloudInboxRejected -> emitMessage(
                if (event.backendAcknowledged) {
                    "Cloud acknowledged Reject. No local request was imported."
                } else {
                    "No local request was imported. Cloud acknowledgement unavailable."
                }
            )

            is RequestEvent.CloudInboxAccepted -> emitMessage(
                if (event.backendAcknowledged) {
                    "Local received request available with ${event.importedKeyCount} keys; " +
                        "cloud acknowledged Accept."
                } else {
                    "Local received request available with ${event.importedKeyCount} keys; " +
                        "cloud acknowledgement unavailable."
                }
            )
        }
    }

    private fun handleFieldEvent(event: FieldEvent) {
        when (event) {
            FieldEvent.PasswordChanged -> {
                transient.update { it.copy(changePasswordVisible = false) }
                emitEffect(
                    RequestsEffect.Navigate(RequestsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE)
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
        _effects.tryEmit(RequestsEffect.ShowMessage(message))
    }

    private fun emitEffect(effect: RequestsEffect) {
        _effects.tryEmit(effect)
    }
}
