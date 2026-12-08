package com.shary.app.ui.screens.summary.contract

/**
 * Variant-facing state for the review/delivery screens.
 *
 * One contract serves both the field-value review (`SummaryFieldScreen`) and the
 * requested-keys review (`SummaryRequestScreen`) because their visible structure
 * is identical: recipients, rows, send method, disclosure, receipt, CTA. Every
 * difference — payload wording, sensitive locking, request-status labels — is
 * projected into this type by the presenter, so layouts stay free of domain
 * models, ViewModels, and Android state.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types.
 */
data class SummaryUiState(
    val kind: SummaryReviewKind = SummaryReviewKind.FIELD_VALUES,
    val title: String = "Review & Send",
    val subtitle: String = "",
    val recipientsLabel: String = "",
    val recipients: List<SummaryRecipientUi> = emptyList(),
    val emptyRecipientsLabel: String = "No recipient selected",
    val fieldsLabel: String = "Fields",
    val emptyFieldsLabel: String = "No fields selected",
    val rows: List<SummaryRowUi> = emptyList(),
    val sensitive: SummarySensitiveUi = SummarySensitiveUi(),
    val methods: List<SummaryMethodUi> = emptyList(),
    val selectedMethod: SummaryMethodKind = SummaryMethodKind.CLOUD,
    val cloudNotice: String? = null,
    val privacy: SummaryPrivacyUi = SummaryPrivacyUi(),
    val delivery: SummaryDeliveryUi? = null,
    val handoff: SummaryHandoffUi? = null,
    val primaryAction: SummaryPrimaryUi = SummaryPrimaryUi()
) {
    val hasRecipients: Boolean get() = recipients.isNotEmpty()
    val hasRows: Boolean get() = rows.isNotEmpty()
}

/** Which payload the user is confirming. Drives wording only. */
enum class SummaryReviewKind {
    /** Field values are delivered. */
    FIELD_VALUES,

    /** Only requested field names are sent. */
    REQUESTED_KEYS
}

enum class SummaryMethodKind {
    EMAIL,
    CLOUD
}

/**
 * Semantic tone for delivery and handoff states. Layouts must pair a tone with
 * its label so status is never communicated by colour alone.
 */
enum class SummaryTone {
    NEUTRAL,
    INFO,
    SUCCESS,
    WARNING,
    DANGER
}

data class SummaryRecipientUi(
    val name: String,
    val address: String
)

data class SummaryRowUi(
    val key: String,
    val valueDisplay: String,
    val isSensitive: Boolean = false
)

data class SummarySensitiveUi(
    val hasSensitiveFields: Boolean = false,
    val locked: Boolean = false,
    val unlockLabel: String = "Unlock sensitive fields"
)

data class SummaryMethodUi(
    val kind: SummaryMethodKind,
    val title: String,
    val description: String,
    val selected: Boolean,
    val enabled: Boolean
)

data class SummaryPrivacyUi(
    val methodDescription: String = "",
    val disclosure: String = "",
    val sensitiveWarning: String? = null,
    val primaryAction: String = ""
)

data class SummaryDeliveryUi(
    val sectionLabel: String = "Cloud delivery receipt",
    val statusLabel: String,
    val tone: SummaryTone,
    val outcomes: List<SummaryDeliveryOutcomeUi> = emptyList()
)

data class SummaryDeliveryOutcomeUi(
    val address: String,
    val label: String,
    val tone: SummaryTone
)

data class SummaryHandoffUi(
    val sectionLabel: String = "Email handoff",
    val statusLabel: String,
    val message: String,
    val tone: SummaryTone
)

data class SummaryPrimaryUi(
    val label: String = "",
    val enabled: Boolean = false
)
