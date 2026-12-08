package com.shary.app.ui.screens.request.presentation

import com.shary.app.application.request.RequestDraftFieldAddOutcome
import com.shary.app.application.request.RequestInboxDecisionState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.events.RequestEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestDeliveryOutcome
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.ResponseDraft
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.ui.screens.request.contract.RequestsEffect
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

internal class FakeRequestsStateSource : RequestsStateSource {
    override val fields = MutableStateFlow<List<FieldDomain>>(emptyList())
    override val requestWorkflow = MutableStateFlow(RequestWorkflowState())
    override val draftFields = MutableStateFlow<List<FieldDomain>>(emptyList())
    override val receivedRequests = MutableStateFlow<List<RequestDomain>>(emptyList())
    override val sentRequests = MutableStateFlow<List<RequestDomain>>(emptyList())
    override val requestInboxItems = MutableStateFlow<List<CloudInboxItem>>(emptyList())
    override val isRequestInboxLoading = MutableStateFlow(false)
    override val requestInboxDecisionState =
        MutableStateFlow<RequestInboxDecisionState>(RequestInboxDecisionState.Idle)
    override val isFieldLoading = MutableStateFlow(false)
    override val cloudState = MutableStateFlow(
        CloudState(isOnline = true, isUserValidated = true)
    )
    override val settings = MutableStateFlow(AppSettings())
    override val requestEvents = MutableSharedFlow<RequestEvent>(extraBufferCapacity = 32)
    override val fieldEvents = MutableSharedFlow<FieldEvent>(extraBufferCapacity = 32)
}

internal class RecordingRequestsCommands : RequestsCommandSink {
    val listModes = mutableListOf<RequestListMode>()
    val activeSets = mutableListOf<RequestDomain>()
    var activeClears: Int = 0
    var draftClears: Int = 0
    val draftRestores = mutableListOf<List<FieldDomain>>()
    val draftAdds = mutableListOf<FieldDomain>()
    val fieldAdds = mutableListOf<FieldDomain>()
    var fieldSelectionClears: Int = 0
    val prepares = mutableListOf<List<FieldDomain>>()
    val inboxLoads = mutableListOf<String>()
    val inboxAccepts = mutableListOf<Pair<String, CloudInboxItem>>()
    val inboxRejects = mutableListOf<Pair<String, CloudInboxItem>>()
    var receiptConsumes: Int = 0

    var addOutcome: RequestDraftFieldAddOutcome = RequestDraftFieldAddOutcome.ADDED
    var acceptActiveRequest: Boolean = true
    var prepareResult: String? = "response-request-id"

    override fun setListMode(mode: RequestListMode) {
        listModes += mode
    }

    override fun setActiveReceivedRequest(request: RequestDomain): Boolean {
        activeSets += request
        return acceptActiveRequest
    }

    override fun clearActiveReceivedRequest() {
        activeClears += 1
    }

    override fun clearDraftFields() {
        draftClears += 1
    }

    override fun restoreDraftFields(fields: List<FieldDomain>) {
        draftRestores += fields
    }

    override fun addDraftField(field: FieldDomain): RequestDraftFieldAddOutcome {
        draftAdds += field
        return addOutcome
    }

    override fun addField(field: FieldDomain) {
        fieldAdds += field
    }

    override fun clearFieldSelection() {
        fieldSelectionClears += 1
    }

    override suspend fun prepareResponse(fields: List<FieldDomain>): String? {
        prepares += fields
        return prepareResult
    }

    override fun loadRequestInbox(email: String) {
        inboxLoads += email
    }

    override fun acceptRequestInboxItem(email: String, item: CloudInboxItem) {
        inboxAccepts += email to item
    }

    override fun rejectRequestInboxItem(email: String, item: CloudInboxItem) {
        inboxRejects += email to item
    }

    override fun consumeRequestInboxDecisionReceipt() {
        receiptConsumes += 1
    }
}

internal class FakeRequestsHostGateway : RequestsHostGateway {
    var ownerEmail: String = "owner@example.com"
    var onWifi: Boolean = true
    var cloudAuthSucceeds: Boolean = true
    var cloudAuthCalls: Int = 0
    val passwordChanges = mutableListOf<Triple<String, String, String>>()

    override fun ownerEmail(): String = ownerEmail

    override fun isOnWifi(): Boolean = onWifi

    override fun authenticateCloudInbox(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        cloudAuthCalls += 1
        if (cloudAuthSucceeds) onAuthorized() else onError("Biometric check unavailable on this screen")
    }

    override fun changePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        passwordChanges += Triple(oldPassword, newPassword, repeatNewPassword)
    }
}

internal class RequestsPresenterTestEnv {
    val source = FakeRequestsStateSource()
    val commands = RecordingRequestsCommands()
    val host = FakeRequestsHostGateway()
    val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
    val presenter = RequestsPresenter(source, commands, host, scope)
    val effects = mutableListOf<RequestsEffect>()

    init {
        scope.launch { presenter.effects.collect { effects += it } }
    }

    fun request(
        id: String,
        sender: String = "alice@example.com",
        keys: List<String> = listOf("wifi-password"),
        responded: Boolean = false,
        recipients: List<String> = listOf("owner@example.com"),
        deliveryOutcomes: List<RequestDeliveryOutcome> = emptyList()
    ): RequestDomain = RequestDomain(
        fields = keys.map { key -> FieldDomain.create(key = key, value = "value") },
        user = sender,
        recipients = recipients,
        dateAdded = DEFAULT_DATE,
        owned = deliveryOutcomes.isNotEmpty(),
        responded = responded,
        id = id,
        requesterId = "requester-hash",
        deliveryOutcomes = deliveryOutcomes
    )

    fun requestField(key: String, alias: String = ""): FieldDomain = FieldDomain(
        key = key,
        value = "",
        keyAlias = alias,
        dateAdded = Instant.EPOCH
    )

    fun storedField(key: String, value: String = "value"): FieldDomain = FieldDomain(
        key = key,
        value = value,
        dateAdded = DEFAULT_DATE
    )

    fun publishReceived(
        vararg requests: RequestDomain,
        active: RequestDomain? = null
    ) {
        source.receivedRequests.value = requests.toList()
        source.requestWorkflow.value = source.requestWorkflow.value.copy(
            mode = RequestListMode.RECEIVED,
            activeReceivedRequest = active,
            responseDraft = active?.let {
                ResponseDraft(
                    requestId = it.id,
                    requesterId = it.requesterId,
                    requesterAddress = it.user
                )
            }
        )
        source.draftFields.value = active?.fields.orEmpty()
    }

    fun publishSent(
        vararg requests: RequestDomain,
        draft: List<FieldDomain> = emptyList()
    ) {
        source.sentRequests.value = requests.toList()
        source.requestWorkflow.value = source.requestWorkflow.value.copy(
            mode = RequestListMode.SENT,
            activeReceivedRequest = null,
            responseDraft = null
        )
        source.draftFields.value = draft
    }

    fun messages(): List<String> = effects.filterIsInstance<RequestsEffect.ShowMessage>()
        .map { it.message }

    fun dispose() {
        scope.cancel()
    }

    companion object {
        val DEFAULT_DATE: Instant = Instant.parse("2026-01-15T10:00:00Z")

        fun sentOutcome(status: StatusDataSentDb = StatusDataSentDb.SUCCESS) =
            RequestDeliveryOutcome(recipient = "bob@example.com", status = status)
    }
}

internal fun runRequestsPresenterTest(block: (RequestsPresenterTestEnv) -> Unit) = runBlocking {
    val env = RequestsPresenterTestEnv()
    try {
        block(env)
    } finally {
        env.dispose()
    }
}
