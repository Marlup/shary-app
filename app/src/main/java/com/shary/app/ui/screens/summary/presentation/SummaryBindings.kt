package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the review/delivery screens, implemented by the Hilt ViewModels
 * and faked in presenter tests.
 */
interface SummaryStateSource {
    val users: StateFlow<List<UserDomain>>
    val workflow: StateFlow<RequestWorkflowState>
    val emailShareState: StateFlow<EmailShareState>
    val cloudDeliveryState: StateFlow<CloudDeliveryState>
    val cloudLoading: StateFlow<Boolean>
    val cloudState: StateFlow<CloudState>
    val settings: StateFlow<AppSettings>
}

/**
 * Android-only capabilities the host supplies for the review screens.
 *
 * Transport submission, sharing, clipboard, and navigation stay host-side; the
 * presenter only asks for a biometric check when sensitive values are locked.
 */
interface SummaryHostGateway {
    fun authenticateSensitive(onAuthorized: () -> Unit, onError: (String) -> Unit)
}

/** Domain objects needed to execute the host-side transport action. */
data class SummaryReviewPayload(
    val fields: List<FieldDomain> = emptyList(),
    val recipients: List<UserDomain> = emptyList(),
    val selectedMethod: SummaryMethodKind = SummaryMethodKind.CLOUD,
    val requestId: String = "",
    val responseRequestId: String? = null
)

/**
 * Presenter output: variant-facing [state] plus host-only send payload and
 * response flags. Variants receive [state] only.
 */
data class SummaryReviewSnapshot(
    val state: SummaryUiState = SummaryUiState(),
    val payload: SummaryReviewPayload = SummaryReviewPayload(),
    val responseCompleted: Boolean = false,
    val responseStateMissing: Boolean = false
)

/**
 * Review state resolved from workflow/field state before projection.
 *
 * [requestReady] carries the request-id precondition that only applies to the
 * outgoing-request review, keeping the field review's enablement unchanged.
 */
data class SummaryResolvedReview(
    val fields: List<FieldDomain> = emptyList(),
    val recipients: List<UserDomain> = emptyList(),
    val responseCompleted: Boolean = false,
    val responseStateMissing: Boolean = false,
    val requestReady: Boolean = true,
    val requestId: String = "",
    val responseRequestId: String? = null
)
