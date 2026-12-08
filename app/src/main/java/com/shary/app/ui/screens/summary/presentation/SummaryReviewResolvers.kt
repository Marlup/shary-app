package com.shary.app.ui.screens.summary.presentation

import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.ui.screens.summary.resolveSummaryFieldReviewState

/**
 * Resolves the field-value review exactly as the pre-variant screen did,
 * including the response-draft routing rules (never fall back to contacts).
 */
internal fun resolveFieldReview(
    liveFields: List<FieldDomain>,
    users: List<UserDomain>,
    workflow: RequestWorkflowState,
    cachedFields: List<FieldDomain>,
    cachedRecipients: List<UserDomain>,
    responseRequestId: String?
): SummaryResolvedReview {
    val review = resolveSummaryFieldReviewState(
        cachedFields = if (responseRequestId == null) cachedFields else liveFields,
        generalRecipients = cachedRecipients,
        workflow = workflow,
        responseRequestId = responseRequestId
    )
    return SummaryResolvedReview(
        fields = review.fields,
        recipients = review.recipients,
        responseCompleted = review.responseCompleted,
        responseStateMissing = review.responseStateMissing,
        requestReady = true,
        responseRequestId = responseRequestId
    )
}

/**
 * Resolves the outgoing-request review. Draft fields are read through
 * [draftFields] so the presenter keeps using the ViewModel cache probe instead
 * of duplicating draft-to-field conversion.
 */
internal fun resolveRequestReview(
    workflow: RequestWorkflowState,
    users: List<UserDomain>,
    draftRequestId: String?,
    draftFields: () -> List<FieldDomain>
): SummaryResolvedReview {
    val outgoingDraft = workflow.outgoingRequestDraft
    val requestId = draftRequestId?.trim()?.takeIf(String::isNotBlank) ?: outgoingDraft.requestId
    val draftMatchesRoute = requestId.isNotBlank() && outgoingDraft.requestId == requestId
    if (!draftMatchesRoute) {
        return SummaryResolvedReview(
            requestReady = requestId.isNotBlank(),
            requestId = requestId
        )
    }

    val fields = draftFields()
    val recipients = outgoingDraft.recipientAddresses.map { address ->
        users.firstOrNull {
            it.email.trim().equals(address, ignoreCase = true)
        } ?: UserDomain(email = address)
    }
    return SummaryResolvedReview(
        fields = fields,
        recipients = recipients,
        requestReady = requestId.isNotBlank(),
        requestId = requestId
    )
}
