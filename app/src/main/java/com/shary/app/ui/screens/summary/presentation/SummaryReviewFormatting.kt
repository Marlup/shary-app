package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryReceipt
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import com.shary.app.core.domain.types.valueobjects.FieldValueContract
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.ui.screens.home.utils.SendOption
import com.shary.app.ui.screens.summary.ReviewPayloadKind
import com.shary.app.ui.screens.summary.reviewPrivacyCopy
import com.shary.app.ui.screens.summary.contract.SummaryDeliveryOutcomeUi
import com.shary.app.ui.screens.summary.contract.SummaryDeliveryUi
import com.shary.app.ui.screens.summary.contract.SummaryHandoffUi
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryMethodUi
import com.shary.app.ui.screens.summary.contract.SummaryPrimaryUi
import com.shary.app.ui.screens.summary.contract.SummaryPrivacyUi
import com.shary.app.ui.screens.summary.contract.SummaryRecipientUi
import com.shary.app.ui.screens.summary.contract.SummaryReviewKind
import com.shary.app.ui.screens.summary.contract.SummaryRowUi
import com.shary.app.ui.screens.summary.contract.SummarySensitiveUi
import com.shary.app.ui.screens.summary.contract.SummaryTone
import com.shary.app.ui.screens.summary.contract.SummaryUiState

/**
 * Everything the review UI needs, resolved into plain values.
 *
 * This type is presentation-internal: it may hold domain/application models.
 * Variants only ever see the resulting [SummaryUiState].
 */
internal data class SummaryReviewInput(
    val kind: SummaryReviewKind,
    val fields: List<FieldDomain>,
    val recipients: List<UserDomain>,
    val selectedMethod: SummaryMethodKind,
    val sensitiveAuthorized: Boolean,
    val cloudExpiryDays: Int,
    val cloudReady: Boolean = true,
    val cloudDisabledReason: String = "",
    val emailShareState: EmailShareState = EmailShareState.Idle,
    val cloudReceipt: CloudDeliveryReceipt? = null,
    val cloudSending: Boolean = false,
    val cloudLoading: Boolean = false,
    val responseCompleted: Boolean = false,
    val responseStatusUpdateFailed: Boolean = false,
    val responseRequestId: String? = null,
    val requestReady: Boolean = true
)

/** Projects review state into the neutral contract. Pure and unit-tested. */
internal fun buildSummaryUiState(input: SummaryReviewInput): SummaryUiState {
    val sensitiveFieldCount = input.fields.count { FieldValueTypes.isSensitive(it.value) }
    val hasSensitiveFields = sensitiveFieldCount > 0
    val sensitiveLocked = hasSensitiveFields && !input.sensitiveAuthorized
    val emailBusy = input.emailShareState.isBusy()
    val cloudBusy = input.cloudSending || input.cloudLoading

    val privacyCopy = reviewPrivacyCopy(
        method = input.selectedMethod.toSendOption(),
        payloadKind = when (input.kind) {
            SummaryReviewKind.FIELD_VALUES -> ReviewPayloadKind.FIELD_VALUES
            SummaryReviewKind.REQUESTED_KEYS -> ReviewPayloadKind.REQUESTED_KEYS
        },
        recipientCount = input.recipients.size,
        sensitiveFieldCount = if (input.kind == SummaryReviewKind.FIELD_VALUES) {
            sensitiveFieldCount
        } else {
            0
        },
        cloudExpiryDays = input.cloudExpiryDays
    )

    val methods = listOf(
        SummaryMethodUi(
            kind = SummaryMethodKind.EMAIL,
            title = "Email",
            description = "Readable JSON attachment",
            selected = input.selectedMethod == SummaryMethodKind.EMAIL,
            enabled = !cloudBusy && input.cloudReceipt == null && !emailBusy
        ),
        SummaryMethodUi(
            kind = SummaryMethodKind.CLOUD,
            title = "Cloud",
            description = "Encrypted on device · expires in ${input.cloudExpiryDays} days",
            selected = input.selectedMethod == SummaryMethodKind.CLOUD,
            enabled = input.cloudReady && !cloudBusy && input.cloudReceipt == null && !emailBusy
        )
    )

    return SummaryUiState(
        kind = input.kind,
        subtitle = when (input.kind) {
            SummaryReviewKind.FIELD_VALUES ->
                "${input.fields.size} fields · ${input.recipients.size} recipients"
            SummaryReviewKind.REQUESTED_KEYS ->
                "${input.fields.size} requested keys · ${input.recipients.size} recipients"
        },
        recipientsLabel = "Selected recipients (${input.recipients.size})",
        recipients = input.recipients.map { recipient ->
            SummaryRecipientUi(
                name = recipient.username.ifBlank { recipient.email },
                address = recipient.email
            )
        },
        emptyFieldsLabel = when (input.kind) {
            SummaryReviewKind.FIELD_VALUES -> "No fields selected"
            SummaryReviewKind.REQUESTED_KEYS -> "No requested keys"
        },
        rows = input.fields.map { field -> field.toRowUi(input.kind, input.sensitiveAuthorized) },
        sensitive = SummarySensitiveUi(
            hasSensitiveFields = hasSensitiveFields,
            locked = sensitiveLocked
        ),
        methods = methods,
        selectedMethod = input.selectedMethod,
        cloudNotice = if (input.cloudReady) null else "Cloud disabled: ${input.cloudDisabledReason}",
        privacy = SummaryPrivacyUi(
            methodDescription = privacyCopy.methodDescription,
            disclosure = privacyCopy.disclosure,
            sensitiveWarning = privacyCopy.sensitiveWarning,
            primaryAction = privacyCopy.primaryAction
        ),
        delivery = input.cloudReceipt?.toDeliveryUi(),
        handoff = if (input.selectedMethod == SummaryMethodKind.EMAIL) {
            input.emailShareState.toHandoffUi()
        } else {
            null
        },
        primaryAction = SummaryPrimaryUi(
            label = summaryPrimaryLabel(input, privacyCopy.primaryAction),
            enabled = summaryPrimaryEnabled(input)
        )
    )
}

/** Primary CTA label for every delivery state. Mirrors the baseline wording. */
internal fun summaryPrimaryLabel(input: SummaryReviewInput, primaryAction: String): String {
    val receipt = input.cloudReceipt
    val requestStatusPending = input.responseRequestId != null && !input.responseCompleted

    if (
        input.kind == SummaryReviewKind.FIELD_VALUES &&
        input.responseCompleted &&
        receipt?.summary != CloudDeliverySummary.SENT
    ) {
        return "Response sent"
    }

    if (input.selectedMethod == SummaryMethodKind.EMAIL) {
        return when (input.emailShareState) {
            is EmailShareState.Preparing -> "Preparing attachment..."
            is EmailShareState.Prepared,
            is EmailShareState.Launching -> "Opening share sheet..."
            is EmailShareState.ShareSheetOpened -> "Open another sharing app"
            is EmailShareState.PreparationFailed,
            is EmailShareState.LaunchFailed -> "Try sharing again"
            EmailShareState.Idle -> primaryAction
        }
    }

    if (input.cloudSending) return "Sending..."
    if (input.cloudLoading && receipt?.summary == CloudDeliverySummary.SENT) {
        return "Saving receipt..."
    }
    if (input.kind == SummaryReviewKind.FIELD_VALUES && requestStatusPending) {
        if (input.responseStatusUpdateFailed) return "Retry request status update"
        if (receipt?.summary == CloudDeliverySummary.SENT) return "Updating request..."
    }
    if (receipt?.summary == CloudDeliverySummary.SENT) return "Done"
    if (receipt != null) return "Retry failed (${receipt.failedRecipients.size})"
    return primaryAction
}

/** Primary CTA enablement for every delivery state. */
internal fun summaryPrimaryEnabled(input: SummaryReviewInput): Boolean {
    val emailBusy = input.emailShareState.isBusy()
    val cloudBusy = input.cloudSending || input.cloudLoading
    val sensitiveAllowed = !(input.fields.any { FieldValueTypes.isSensitive(it.value) } &&
        !input.sensitiveAuthorized)
    val base = input.fields.isNotEmpty() &&
        input.recipients.isNotEmpty() &&
        !cloudBusy &&
        !emailBusy &&
        sensitiveAllowed &&
        (input.selectedMethod != SummaryMethodKind.CLOUD || input.cloudReady)

    return when (input.kind) {
        SummaryReviewKind.FIELD_VALUES -> {
            val receipt = input.cloudReceipt
            val requestStatusPending = input.responseRequestId != null && !input.responseCompleted
            base &&
                (!input.responseCompleted || receipt?.summary == CloudDeliverySummary.SENT) &&
                !(
                    input.selectedMethod == SummaryMethodKind.CLOUD &&
                        receipt?.summary == CloudDeliverySummary.SENT &&
                        requestStatusPending &&
                        !input.responseStatusUpdateFailed
                    )
        }

        SummaryReviewKind.REQUESTED_KEYS -> base && input.requestReady
    }
}

private fun FieldDomain.toRowUi(
    kind: SummaryReviewKind,
    sensitiveAuthorized: Boolean
): SummaryRowUi = SummaryRowUi(
    key = key,
    valueDisplay = when (kind) {
        SummaryReviewKind.FIELD_VALUES -> if (FieldValueTypes.isSensitive(value)) {
            FieldValueTypes.displayData(storedValue = value, revealSensitive = sensitiveAuthorized)
        } else {
            FieldValueContract.parse(value).plainData
        }

        SummaryReviewKind.REQUESTED_KEYS -> value.ifBlank { keyAlias.ifBlank { "-" } }
    },
    isSensitive = FieldValueTypes.isSensitive(value)
)

private fun CloudDeliveryReceipt.toDeliveryUi(): SummaryDeliveryUi = SummaryDeliveryUi(
    statusLabel = when (summary) {
        CloudDeliverySummary.SENT -> "Sent"
        CloudDeliverySummary.PARTIAL -> "Partially sent"
        CloudDeliverySummary.FAILED -> "Failed"
    },
    tone = when (summary) {
        CloudDeliverySummary.SENT -> SummaryTone.SUCCESS
        CloudDeliverySummary.PARTIAL -> SummaryTone.WARNING
        CloudDeliverySummary.FAILED -> SummaryTone.DANGER
    },
    outcomes = outcomes.map { outcome ->
        SummaryDeliveryOutcomeUi(
            address = outcome.address,
            label = outcome.status.deliveryLabel(),
            tone = outcome.status.deliveryTone()
        )
    }
)

/** Per-recipient cloud delivery label. Must match the transport status model. */
internal fun StatusDataSentDb.deliveryLabel(): String = when (this) {
    StatusDataSentDb.SUCCESS,
    StatusDataSentDb.STORED,
    StatusDataSentDb.EXISTS -> "Sent"

    StatusDataSentDb.FORBIDDEN -> "Failed · not authorized"
    StatusDataSentDb.NOT_FOUND -> "Failed · recipient unavailable"
    StatusDataSentDb.MISSING_FIELD -> "Failed · invalid request"
    StatusDataSentDb.ERROR -> "Failed · retry available"
}

internal fun StatusDataSentDb.deliveryTone(): SummaryTone = when (this) {
    StatusDataSentDb.SUCCESS,
    StatusDataSentDb.STORED,
    StatusDataSentDb.EXISTS -> SummaryTone.SUCCESS

    else -> SummaryTone.DANGER
}

private fun EmailShareState.toHandoffUi(): SummaryHandoffUi? = when (this) {
    is EmailShareState.ShareSheetOpened -> SummaryHandoffUi(
        statusLabel = "Share sheet opened",
        message = "Share sheet opened. Sending and delivery are not confirmed. " +
            "The temporary local attachment is scheduled for deletion after 24 hours; " +
            "expired files are removed when Shary next starts.",
        tone = SummaryTone.SUCCESS
    )

    is EmailShareState.PreparationFailed -> SummaryHandoffUi(
        statusLabel = "Handoff failed",
        message = message,
        tone = SummaryTone.DANGER
    )

    is EmailShareState.LaunchFailed -> SummaryHandoffUi(
        statusLabel = "Handoff failed",
        message = message,
        tone = SummaryTone.DANGER
    )

    else -> null
}

internal fun EmailShareState.isBusy(): Boolean =
    this is EmailShareState.Preparing ||
        this is EmailShareState.Prepared ||
        this is EmailShareState.Launching

internal fun SummaryMethodKind.toSendOption(): SendOption = when (this) {
    SummaryMethodKind.EMAIL -> SendOption.Email
    SummaryMethodKind.CLOUD -> SendOption.Cloud
}
