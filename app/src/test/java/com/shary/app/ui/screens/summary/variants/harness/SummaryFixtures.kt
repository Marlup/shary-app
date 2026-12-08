package com.shary.app.ui.screens.summary.variants.harness

import com.shary.app.ui.screens.home.utils.SendOption
import com.shary.app.ui.screens.summary.ReviewPayloadKind
import com.shary.app.ui.screens.summary.contract.SummaryDeliveryOutcomeUi
import com.shary.app.ui.screens.summary.contract.SummaryDeliveryUi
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
import com.shary.app.ui.screens.summary.reviewPrivacyCopy

/** One named [SummaryUiState] fixture used by the screenshot and semantics tests. */
internal data class SummaryVariantStateFixture(
    val id: String,
    val description: String,
    val state: SummaryUiState
)

/**
 * Deterministic review fixtures shared by the field-value and requested-keys
 * harness sections.
 *
 * Every value is literal state; the layouts never read a clock, a ViewModel, or
 * the transport, so the rendered frames are identical on every machine. The
 * privacy copy is produced by the same pure helper the presenter uses so the
 * fixtures cannot drift from production wording.
 */
internal object SummaryFixtures {

    const val RECIPIENT_ADA = "ada@example.com"
    const val RECIPIENT_GRACE = "grace@example.com"

    const val UNLOCK_LABEL = "Unlock sensitive fields"
    const val CLOUD_PRIMARY_LABEL = "Send encrypted via cloud"
    const val DONE_LABEL = "Done"
    const val RETRY_LABEL = "Retry failed (1)"
    const val CLOUD_BLOCKED_NOTICE = "Cloud disabled: Connect to the cloud service to continue."

    const val MASKED_PASSPORT = "•••• •••• 8842"

    private val recipients = listOf(
        SummaryRecipientUi(name = "Ada Lovelace", address = RECIPIENT_ADA),
        SummaryRecipientUi(name = "Grace Hopper", address = RECIPIENT_GRACE)
    )

    private val oneRecipient = listOf(
        SummaryRecipientUi(name = "Ada Lovelace", address = RECIPIENT_ADA)
    )

    private fun methods(cloudEnabled: Boolean, emailEnabled: Boolean = true): List<SummaryMethodUi> =
        listOf(
            SummaryMethodUi(
                kind = SummaryMethodKind.EMAIL,
                title = "Email",
                description = "Readable JSON attachment",
                selected = false,
                enabled = emailEnabled
            ),
            SummaryMethodUi(
                kind = SummaryMethodKind.CLOUD,
                title = "Cloud",
                description = "Encrypted on device · expires in 30 days",
                selected = true,
                enabled = cloudEnabled
            )
        )

    private val fieldCloudPrivacy = reviewPrivacyCopy(
        method = SendOption.Cloud,
        payloadKind = ReviewPayloadKind.FIELD_VALUES,
        recipientCount = 1,
        sensitiveFieldCount = 0,
        cloudExpiryDays = 30
    )

    private val requestCloudPrivacy = reviewPrivacyCopy(
        method = SendOption.Cloud,
        payloadKind = ReviewPayloadKind.REQUESTED_KEYS,
        recipientCount = 1,
        sensitiveFieldCount = 0,
        cloudExpiryDays = 30
    )

    /** Field-value review, cloud channel ready, nothing sensitive. */
    val cloudReady = SummaryVariantStateFixture(
        id = "cloud-ready",
        description = "Three field values, two recipients, cloud channel ready",
        state = SummaryUiState(
            kind = SummaryReviewKind.FIELD_VALUES,
            subtitle = "3 fields · 2 recipients",
            recipientsLabel = "Selected recipients (2)",
            recipients = recipients,
            fieldsLabel = "Fields",
            rows = listOf(
                SummaryRowUi(key = "Contact email", valueDisplay = RECIPIENT_ADA),
                SummaryRowUi(key = "Work phone", valueDisplay = "+44 117 555 0134"),
                SummaryRowUi(key = "Home address", valueDisplay = "14 Orchard Lane, Bristol")
            ),
            methods = methods(cloudEnabled = true),
            selectedMethod = SummaryMethodKind.CLOUD,
            privacy = SummaryPrivacyUi(
                methodDescription = fieldCloudPrivacy.methodDescription,
                disclosure = fieldCloudPrivacy.disclosure,
                sensitiveWarning = fieldCloudPrivacy.sensitiveWarning,
                primaryAction = fieldCloudPrivacy.primaryAction
            ),
            primaryAction = SummaryPrimaryUi(label = CLOUD_PRIMARY_LABEL, enabled = true)
        )
    )

    /** Field-value review with locked sensitive values and the unlock affordance. */
    val sensitiveLocked = SummaryVariantStateFixture(
        id = "sensitive-locked",
        description = "One recipient, masked sensitive values, unlock action enabled",
        state = SummaryUiState(
            kind = SummaryReviewKind.FIELD_VALUES,
            subtitle = "3 fields · 1 recipients",
            recipientsLabel = "Selected recipients (1)",
            recipients = oneRecipient,
            fieldsLabel = "Fields",
            rows = listOf(
                SummaryRowUi(key = "Passport number", valueDisplay = MASKED_PASSPORT, isSensitive = true),
                SummaryRowUi(key = "Bank account", valueDisplay = "•••• 4421", isSensitive = true),
                SummaryRowUi(key = "Email", valueDisplay = RECIPIENT_ADA)
            ),
            sensitive = SummarySensitiveUi(
                hasSensitiveFields = true,
                locked = true,
                unlockLabel = UNLOCK_LABEL
            ),
            methods = methods(cloudEnabled = true),
            selectedMethod = SummaryMethodKind.CLOUD,
            privacy = SummaryPrivacyUi(
                methodDescription = fieldCloudPrivacy.methodDescription,
                disclosure = fieldCloudPrivacy.disclosure,
                sensitiveWarning = "Warning: this payload contains 2 sensitive fields.",
                primaryAction = fieldCloudPrivacy.primaryAction
            ),
            primaryAction = SummaryPrimaryUi(label = CLOUD_PRIMARY_LABEL, enabled = false)
        )
    )

    /** Field-value review after a successful cloud delivery. */
    val deliveryReceipt = SummaryVariantStateFixture(
        id = "delivery-receipt",
        description = "Cloud receipt with per-recipient outcome and a Done action",
        state = SummaryUiState(
            kind = SummaryReviewKind.FIELD_VALUES,
            subtitle = "2 fields · 1 recipients",
            recipientsLabel = "Selected recipients (1)",
            recipients = oneRecipient,
            fieldsLabel = "Fields",
            rows = listOf(
                SummaryRowUi(key = "Contact email", valueDisplay = RECIPIENT_ADA),
                SummaryRowUi(key = "Work phone", valueDisplay = "+44 117 555 0134")
            ),
            methods = methods(cloudEnabled = false, emailEnabled = false),
            selectedMethod = SummaryMethodKind.CLOUD,
            privacy = SummaryPrivacyUi(
                methodDescription = fieldCloudPrivacy.methodDescription,
                disclosure = fieldCloudPrivacy.disclosure,
                primaryAction = fieldCloudPrivacy.primaryAction
            ),
            delivery = SummaryDeliveryUi(
                statusLabel = "Sent",
                tone = SummaryTone.SUCCESS,
                outcomes = listOf(
                    SummaryDeliveryOutcomeUi(
                        address = RECIPIENT_ADA,
                        label = "Sent",
                        tone = SummaryTone.SUCCESS
                    )
                )
            ),
            primaryAction = SummaryPrimaryUi(label = DONE_LABEL, enabled = true)
        )
    )

    /** Requested-keys review, cloud channel ready. */
    val requestReady = SummaryVariantStateFixture(
        id = "request-ready",
        description = "Three requested keys, one recipient, cloud channel ready",
        state = SummaryUiState(
            kind = SummaryReviewKind.REQUESTED_KEYS,
            subtitle = "3 requested keys · 1 recipients",
            recipientsLabel = "Selected recipients (1)",
            recipients = oneRecipient,
            fieldsLabel = "Requested keys",
            emptyFieldsLabel = "No requested keys",
            rows = listOf(
                SummaryRowUi(key = "Contact email", valueDisplay = "Personal mail"),
                SummaryRowUi(key = "Passport number", valueDisplay = "Passport"),
                SummaryRowUi(key = "Work phone", valueDisplay = "-")
            ),
            methods = methods(cloudEnabled = true),
            selectedMethod = SummaryMethodKind.CLOUD,
            privacy = SummaryPrivacyUi(
                methodDescription = requestCloudPrivacy.methodDescription,
                disclosure = requestCloudPrivacy.disclosure,
                sensitiveWarning = requestCloudPrivacy.sensitiveWarning,
                primaryAction = requestCloudPrivacy.primaryAction
            ),
            primaryAction = SummaryPrimaryUi(label = CLOUD_PRIMARY_LABEL, enabled = true)
        )
    )

    /** Requested-keys review with no recipient and a blocked cloud channel. */
    val requestEmpty = SummaryVariantStateFixture(
        id = "request-empty",
        description = "No recipient and no requested keys, cloud channel blocked",
        state = SummaryUiState(
            kind = SummaryReviewKind.REQUESTED_KEYS,
            subtitle = "0 requested keys · 0 recipients",
            recipientsLabel = "Selected recipients (0)",
            recipients = emptyList(),
            fieldsLabel = "Requested keys",
            emptyFieldsLabel = "No requested keys",
            rows = emptyList(),
            methods = methods(cloudEnabled = false),
            selectedMethod = SummaryMethodKind.CLOUD,
            cloudNotice = CLOUD_BLOCKED_NOTICE,
            privacy = SummaryPrivacyUi(
                methodDescription = requestCloudPrivacy.methodDescription,
                disclosure = requestCloudPrivacy.disclosure,
                primaryAction = requestCloudPrivacy.primaryAction
            ),
            primaryAction = SummaryPrimaryUi(label = CLOUD_PRIMARY_LABEL, enabled = false)
        )
    )

    /** Requested-keys review after a partially failed cloud delivery. */
    val requestPartial = SummaryVariantStateFixture(
        id = "request-partial",
        description = "Partial cloud receipt with one failed recipient and retry action",
        state = SummaryUiState(
            kind = SummaryReviewKind.REQUESTED_KEYS,
            subtitle = "2 requested keys · 2 recipients",
            recipientsLabel = "Selected recipients (2)",
            recipients = recipients,
            fieldsLabel = "Requested keys",
            rows = listOf(
                SummaryRowUi(key = "Contact email", valueDisplay = "Personal mail"),
                SummaryRowUi(key = "Work phone", valueDisplay = "-")
            ),
            methods = methods(cloudEnabled = false, emailEnabled = false),
            selectedMethod = SummaryMethodKind.CLOUD,
            privacy = SummaryPrivacyUi(
                methodDescription = requestCloudPrivacy.methodDescription,
                disclosure = requestCloudPrivacy.disclosure,
                primaryAction = requestCloudPrivacy.primaryAction
            ),
            delivery = SummaryDeliveryUi(
                statusLabel = "Partially sent",
                tone = SummaryTone.WARNING,
                outcomes = listOf(
                    SummaryDeliveryOutcomeUi(
                        address = RECIPIENT_ADA,
                        label = "Failed · recipient unavailable",
                        tone = SummaryTone.DANGER
                    ),
                    SummaryDeliveryOutcomeUi(
                        address = RECIPIENT_GRACE,
                        label = "Sent",
                        tone = SummaryTone.SUCCESS
                    )
                )
            ),
            primaryAction = SummaryPrimaryUi(label = RETRY_LABEL, enabled = true)
        )
    )
}

/** Screenshot states for the field-value review section, in deterministic order. */
internal object SummaryFieldFixtures {
    val screenshotMatrix: List<SummaryVariantStateFixture> = listOf(
        SummaryFixtures.cloudReady,
        SummaryFixtures.sensitiveLocked,
        SummaryFixtures.deliveryReceipt
    )
}

/** Screenshot states for the requested-keys review section. */
internal object SummaryRequestFixtures {
    val screenshotMatrix: List<SummaryVariantStateFixture> = listOf(
        SummaryFixtures.requestReady,
        SummaryFixtures.requestEmpty,
        SummaryFixtures.requestPartial
    )
}
