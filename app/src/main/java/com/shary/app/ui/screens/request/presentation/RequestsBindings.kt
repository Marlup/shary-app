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
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the Requests screen, implemented by the Hilt ViewModels and
 * faked in presenter tests.
 */
interface RequestsStateSource {
    val fields: StateFlow<List<FieldDomain>>
    val requestWorkflow: StateFlow<RequestWorkflowState>
    val draftFields: StateFlow<List<FieldDomain>>
    val receivedRequests: StateFlow<List<RequestDomain>>
    val sentRequests: StateFlow<List<RequestDomain>>
    val requestInboxItems: StateFlow<List<CloudInboxItem>>
    val isRequestInboxLoading: StateFlow<Boolean>
    val requestInboxDecisionState: StateFlow<RequestInboxDecisionState>
    val isFieldLoading: StateFlow<Boolean>
    val cloudState: StateFlow<CloudState>
    val settings: StateFlow<AppSettings>
    val requestEvents: SharedFlow<RequestEvent>
    val fieldEvents: SharedFlow<FieldEvent>
}

/** Write side of the Requests screen, implemented by the Hilt ViewModels. */
interface RequestsCommandSink {
    fun setListMode(mode: RequestListMode)
    fun setActiveReceivedRequest(request: RequestDomain): Boolean
    fun clearActiveReceivedRequest()
    fun clearDraftFields()
    fun restoreDraftFields(fields: List<FieldDomain>)
    fun addDraftField(field: FieldDomain): RequestDraftFieldAddOutcome
    fun addField(field: FieldDomain)
    fun clearFieldSelection()

    /** Suspend because the response draft identity must be persisted first. */
    suspend fun prepareResponse(fields: List<FieldDomain>): String?
    fun loadRequestInbox(email: String)
    fun acceptRequestInboxItem(email: String, item: CloudInboxItem)
    fun rejectRequestInboxItem(email: String, item: CloudInboxItem)
    fun consumeRequestInboxDecisionReceipt()
}

/**
 * Android-only capabilities the host supplies: identity, connectivity,
 * biometrics, and the password-rewrap entry point.
 */
interface RequestsHostGateway {
    fun ownerEmail(): String
    fun isOnWifi(): Boolean
    fun authenticateCloudInbox(onAuthorized: () -> Unit, onError: (String) -> Unit)
    fun changePassword(oldPassword: String, newPassword: String, repeatNewPassword: String)
}
