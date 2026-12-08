package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryReceipt
import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryEffect
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryReviewKind
import com.shary.app.ui.utils.cloudUiStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Projects review state into [com.shary.app.ui.screens.summary.contract.SummaryUiState]
 * and routes [SummaryAction]s back.
 *
 * The presenter owns the transient review session (selected method, sensitive
 * unlock, request-status retry flag) so every variant sees the same state.
 * Transport submission, sharing, clipboard, snackbars, and navigation stay in
 * the host; actions that need them surface as [SummaryEffect]s.
 */
class SummaryReviewPresenter(
    private val kind: SummaryReviewKind,
    private val resolvedReview: StateFlow<SummaryResolvedReview>,
    private val source: SummaryStateSource,
    private val gateway: SummaryHostGateway,
    private val scope: CoroutineScope
) {
    private data class Transient(
        val selectedMethod: SummaryMethodKind = SummaryMethodKind.CLOUD,
        val sensitiveAuthorized: Boolean = false,
        val responseStatusUpdateFailed: Boolean = false
    )

    private data class DeliverySnapshot(
        val receipt: CloudDeliveryReceipt? = null,
        val sending: Boolean = false,
        val loading: Boolean = false
    )

    private data class EnvironmentSnapshot(
        val emailShareState: EmailShareState = EmailShareState.Idle,
        val cloudReady: Boolean = true,
        val cloudReason: String = "",
        val cloudExpiryDays: Int = 0
    )

    private val transient = MutableStateFlow(Transient())
    private val _effects = MutableSharedFlow<SummaryEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<SummaryEffect> = _effects.asSharedFlow()

    private val delivery = combine(
        source.cloudDeliveryState,
        source.cloudLoading
    ) { deliveryState, loading ->
        DeliverySnapshot(
            receipt = (deliveryState as? CloudDeliveryState.Receipt)?.receipt,
            sending = deliveryState is CloudDeliveryState.Sending,
            loading = loading
        )
    }

    private val environment = combine(
        source.emailShareState,
        source.cloudState,
        source.settings
    ) { emailShareState, cloudState, settings ->
        val cloud = cloudUiStatus(cloudState)
        EnvironmentSnapshot(
            emailShareState = emailShareState,
            cloudReady = cloud.ready,
            cloudReason = cloud.reason,
            cloudExpiryDays = settings.defaultCloudExpiryDays
        )
    }

    val snapshot: StateFlow<SummaryReviewSnapshot> = combine(
        resolvedReview,
        transient,
        delivery,
        environment
    ) { review, currentTransient, currentDelivery, currentEnvironment ->
        project(review, currentTransient, currentDelivery, currentEnvironment)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = project(
            resolvedReview.value,
            Transient(),
            DeliverySnapshot(
                receipt = (source.cloudDeliveryState.value as? CloudDeliveryState.Receipt)?.receipt,
                sending = source.cloudDeliveryState.value is CloudDeliveryState.Sending,
                loading = source.cloudLoading.value
            ),
            source.cloudState.value.let { cloud ->
                EnvironmentSnapshot(
                    emailShareState = source.emailShareState.value,
                    cloudReady = cloudUiStatus(cloud).ready,
                    cloudReason = cloudUiStatus(cloud).reason,
                    cloudExpiryDays = source.settings.value.defaultCloudExpiryDays
                )
            }
        )
    )

    init {
        // Matches the pre-variant `remember(fields)` reset: when the resolved
        // field set changes, sensitive values lock again.
        scope.launch {
            resolvedReview
                .map { it.fields }
                .distinctUntilChanged()
                .collect { resetSensitiveAuthorization() }
        }
    }

    // ---------------------------------------------------------------- actions

    fun onAction(action: SummaryAction) {
        when (action) {
            is SummaryAction.MethodSelected ->
                transient.update { it.copy(selectedMethod = action.method) }

            SummaryAction.PrimaryClicked -> {
                if (snapshot.value.state.sensitive.locked) {
                    requestSensitiveAccess()
                    return
                }
                _effects.tryEmit(SummaryEffect.SubmitPrimary)
            }

            SummaryAction.UnlockSensitiveRequested -> requestSensitiveAccess()

            is SummaryAction.DisabledMethodClicked -> {
                if (action.method == SummaryMethodKind.CLOUD) {
                    val reason = cloudUiStatus(source.cloudState.value).reason
                    _effects.tryEmit(SummaryEffect.ShowMessage("Cloud disabled: $reason"))
                }
            }

            SummaryAction.BackRequested -> _effects.tryEmit(SummaryEffect.NavigateBack)
        }
    }

    fun requestSensitiveAccess() {
        if (!snapshot.value.state.sensitive.hasSensitiveFields) {
            transient.update { it.copy(sensitiveAuthorized = true) }
            return
        }
        if (transient.value.sensitiveAuthorized) return
        gateway.authenticateSensitive(
            onAuthorized = { transient.update { it.copy(sensitiveAuthorized = true) } },
            onError = { message -> _effects.tryEmit(SummaryEffect.ShowMessage(message)) }
        )
    }

    /** Called by the host when the screen leaves the foreground. */
    fun onScreenStopped() {
        if (snapshot.value.state.sensitive.hasSensitiveFields) {
            resetSensitiveAuthorization()
        }
    }

    /** Called by the host on a request-history event. */
    fun onResponseStatusUpdateFailed() {
        transient.update { it.copy(responseStatusUpdateFailed = true) }
    }

    /** Clears the retry flag before retrying the request-status update. */
    fun onResponseStatusRetryRequested() {
        transient.update { it.copy(responseStatusUpdateFailed = false) }
    }

    private fun resetSensitiveAuthorization() {
        transient.update { it.copy(sensitiveAuthorized = false) }
    }

    // --------------------------------------------------------------- project

    private fun project(
        review: SummaryResolvedReview,
        currentTransient: Transient,
        currentDelivery: DeliverySnapshot,
        currentEnvironment: EnvironmentSnapshot
    ): SummaryReviewSnapshot {
        val input = SummaryReviewInput(
            kind = kind,
            fields = review.fields,
            recipients = review.recipients,
            selectedMethod = currentTransient.selectedMethod,
            sensitiveAuthorized = currentTransient.sensitiveAuthorized,
            cloudExpiryDays = currentEnvironment.cloudExpiryDays,
            cloudReady = currentEnvironment.cloudReady,
            cloudDisabledReason = currentEnvironment.cloudReason,
            emailShareState = currentEnvironment.emailShareState,
            cloudReceipt = currentDelivery.receipt,
            cloudSending = currentDelivery.sending,
            cloudLoading = currentDelivery.loading,
            responseCompleted = review.responseCompleted,
            responseStatusUpdateFailed = currentTransient.responseStatusUpdateFailed,
            responseRequestId = review.responseRequestId,
            requestReady = review.requestReady
        )
        return SummaryReviewSnapshot(
            state = buildSummaryUiState(input),
            payload = SummaryReviewPayload(
                fields = review.fields,
                recipients = review.recipients,
                selectedMethod = currentTransient.selectedMethod,
                requestId = review.requestId,
                responseRequestId = review.responseRequestId
            ),
            responseCompleted = review.responseCompleted,
            responseStateMissing = review.responseStateMissing
        )
    }
}

/** Builds the field-value review presenter from live vault fields. */
fun summaryFieldReviewPresenter(
    source: SummaryStateSource,
    fields: StateFlow<List<FieldDomain>>,
    gateway: SummaryHostGateway,
    cachedFields: List<FieldDomain>,
    cachedRecipients: List<UserDomain>,
    responseRequestId: String?,
    scope: CoroutineScope
): SummaryReviewPresenter {
    val resolved = combine(fields, source.users, source.workflow) { liveFields, users, workflow ->
        resolveFieldReview(
            liveFields = liveFields,
            users = users,
            workflow = workflow,
            cachedFields = cachedFields,
            cachedRecipients = cachedRecipients,
            responseRequestId = responseRequestId
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = resolveFieldReview(
            liveFields = fields.value,
            users = source.users.value,
            workflow = source.workflow.value,
            cachedFields = cachedFields,
            cachedRecipients = cachedRecipients,
            responseRequestId = responseRequestId
        )
    )
    return SummaryReviewPresenter(
        kind = SummaryReviewKind.FIELD_VALUES,
        resolvedReview = resolved,
        source = source,
        gateway = gateway,
        scope = scope
    )
}

/**
 * Builds the outgoing-request review presenter. [draftFields] is the ViewModel
 * cache probe; it is only read when the route id matches the persisted draft.
 */
fun summaryRequestReviewPresenter(
    source: SummaryStateSource,
    gateway: SummaryHostGateway,
    draftRequestId: String?,
    draftFields: () -> List<FieldDomain>,
    scope: CoroutineScope
): SummaryReviewPresenter {
    val resolved = combine(source.workflow, source.users) { workflow, users ->
        resolveRequestReview(
            workflow = workflow,
            users = users,
            draftRequestId = draftRequestId,
            draftFields = draftFields
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = resolveRequestReview(
            workflow = source.workflow.value,
            users = source.users.value,
            draftRequestId = draftRequestId,
            draftFields = draftFields
        )
    )
    return SummaryReviewPresenter(
        kind = SummaryReviewKind.REQUESTED_KEYS,
        resolvedReview = resolved,
        source = source,
        gateway = gateway,
        scope = scope
    )
}
