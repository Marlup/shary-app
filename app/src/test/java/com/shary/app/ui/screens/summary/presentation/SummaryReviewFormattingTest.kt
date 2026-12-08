package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryKind
import com.shary.app.application.cloud.CloudDeliveryReceipt
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.cloud.CloudRecipientOutcome
import com.shary.app.application.email.EmailShareKind
import com.shary.app.application.email.EmailShareLease
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryReviewKind
import com.shary.app.ui.screens.summary.contract.SummaryTone
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryReviewFormattingTest {

    @Test
    fun fieldReviewProjectsRecipientsRowsAndSubtitle() {
        val state = buildSummaryUiState(
            input(
                fields = listOf(field("iban", "ES91"), field("passport", "X123")),
                recipients = listOf(
                    UserDomain(username = "Mara", email = "mara@example.com"),
                    UserDomain(email = "bob@example.com")
                )
            )
        )

        assertEquals(SummaryReviewKind.FIELD_VALUES, state.kind)
        assertEquals("2 fields · 2 recipients", state.subtitle)
        assertEquals("Selected recipients (2)", state.recipientsLabel)
        assertEquals(listOf("Mara", "bob@example.com"), state.recipients.map { it.name })
        assertEquals(listOf("iban", "passport"), state.rows.map { it.key })
        assertEquals(listOf("ES91", "X123"), state.rows.map { it.valueDisplay })
        assertEquals("No fields selected", state.emptyFieldsLabel)
    }

    @Test
    fun sensitiveRowsAreMaskedUntilAuthorized() {
        val sensitive = field("token", "hunter2", sensitive = true)
        val locked = buildSummaryUiState(input(fields = listOf(sensitive)))
        val unlocked = buildSummaryUiState(
            input(fields = listOf(sensitive), sensitiveAuthorized = true)
        )

        assertTrue(locked.sensitive.hasSensitiveFields)
        assertTrue(locked.sensitive.locked)
        assertEquals("Unlock sensitive fields", locked.sensitive.unlockLabel)
        assertNotEquals("hunter2", locked.rows.single().valueDisplay)
        assertEquals("hunter2", unlocked.rows.single().valueDisplay)
        assertFalse(unlocked.sensitive.locked)
    }

    @Test
    fun cloudIsSelectedByDefaultWithDeviceEncryptionDisclosure() {
        val state = buildSummaryUiState(input(fields = listOf(field("iban"))))

        assertEquals(SummaryMethodKind.CLOUD, state.selectedMethod)
        assertTrue(state.methods.first { it.kind == SummaryMethodKind.CLOUD }.selected)
        assertEquals("Encrypted on device · expires in 7 days", state.methods[1].description)
        assertTrue(state.privacy.disclosure.contains("separate payload"))
        assertEquals("Send encrypted via cloud", state.primaryAction.label)
        assertTrue(state.primaryAction.enabled)
        assertNull(state.cloudNotice)
        assertNull(state.handoff)
    }

    @Test
    fun emailMethodDisclosesReadablePayloadAndRecipientVisibility() {
        val state = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                recipients = listOf(
                    UserDomain(email = "mara@example.com"),
                    UserDomain(email = "bob@example.com")
                ),
                selectedMethod = SummaryMethodKind.EMAIL
            )
        )

        assertEquals("Choose sharing app", state.primaryAction.label)
        assertTrue(state.privacy.disclosure.contains("readable JSON attachment"))
        assertTrue(state.privacy.disclosure.contains("All 2 addresses"))
        assertTrue(state.methods.first { it.kind == SummaryMethodKind.EMAIL }.selected)
        assertEquals("Readable JSON attachment", state.privacy.methodDescription)
    }

    @Test
    fun requestKindUsesRequestedKeyWordingWithoutValuesDisclosure() {
        val state = buildSummaryUiState(
            input(
                kind = SummaryReviewKind.REQUESTED_KEYS,
                fields = listOf(field("passport", value = "", alias = "Passport number")),
                recipients = listOf(UserDomain(email = "mara@example.com")),
                selectedMethod = SummaryMethodKind.EMAIL
            )
        )

        assertEquals("1 requested keys · 1 recipients", state.subtitle)
        assertEquals("No requested keys", state.emptyFieldsLabel)
        assertEquals("Passport number", state.rows.single().valueDisplay)
        assertTrue(state.privacy.disclosure.contains("field names only"))
        assertFalse(state.privacy.disclosure.contains("readable JSON attachment containing"))
    }

    @Test
    fun primaryLabelWalksCloudDeliveryStates() {
        val lostRecipient = receipt(
            CloudDeliverySummary.PARTIAL,
            listOf(
                "mara@example.com" to StatusDataSentDb.SUCCESS,
                "bob@example.com" to StatusDataSentDb.NOT_FOUND
            )
        )

        assertEquals(
            "Sending...",
            buildSummaryUiState(input(fields = listOf(field("iban")), cloudSending = true))
                .primaryAction.label
        )
        assertEquals(
            "Saving receipt...",
            buildSummaryUiState(
                input(
                    fields = listOf(field("iban")),
                    cloudReceipt = receipt(CloudDeliverySummary.SENT),
                    cloudLoading = true
                )
            ).primaryAction.label
        )
        assertEquals(
            "Done",
            buildSummaryUiState(
                input(fields = listOf(field("iban")), cloudReceipt = receipt(CloudDeliverySummary.SENT))
            ).primaryAction.label
        )
        assertEquals(
            "Retry failed (1)",
            buildSummaryUiState(
                input(fields = listOf(field("iban")), cloudReceipt = lostRecipient)
            ).primaryAction.label
        )
    }

    @Test
    fun responseReviewExposesCompletionAndRequestStatusLabels() {
        val sentReceipt = receipt(CloudDeliverySummary.SENT)

        val completedWithoutReceipt = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                responseCompleted = true,
                responseRequestId = "req-1"
            )
        )
        assertEquals("Response sent", completedWithoutReceipt.primaryAction.label)
        assertFalse(completedWithoutReceipt.primaryAction.enabled)

        val sentPending = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                responseRequestId = "req-1",
                cloudReceipt = sentReceipt
            )
        )
        assertEquals("Updating request...", sentPending.primaryAction.label)
        assertFalse(sentPending.primaryAction.enabled)

        val retryable = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                responseRequestId = "req-1",
                cloudReceipt = sentReceipt,
                responseStatusUpdateFailed = true
            )
        )
        assertEquals("Retry request status update", retryable.primaryAction.label)
        assertTrue(retryable.primaryAction.enabled)

        val completedSent = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                responseCompleted = true,
                responseRequestId = "req-1",
                cloudReceipt = sentReceipt
            )
        )
        assertEquals("Done", completedSent.primaryAction.label)
        assertTrue(completedSent.primaryAction.enabled)
    }

    @Test
    fun requestReviewRequiresARequestId() {
        val ready = buildSummaryUiState(
            input(
                kind = SummaryReviewKind.REQUESTED_KEYS,
                fields = listOf(field("passport")),
                recipients = listOf(UserDomain(email = "mara@example.com"))
            )
        )
        val missingId = buildSummaryUiState(
            input(
                kind = SummaryReviewKind.REQUESTED_KEYS,
                fields = listOf(field("passport")),
                recipients = listOf(UserDomain(email = "mara@example.com")),
                requestReady = false
            )
        )

        assertTrue(ready.primaryAction.enabled)
        assertFalse(missingId.primaryAction.enabled)
    }

    @Test
    fun cloudDisablementSurfacesNoticeAndBlocksCloudSend() {
        val state = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                cloudReady = false,
                cloudDisabledReason = "Cloud offline"
            )
        )

        assertEquals("Cloud disabled: Cloud offline", state.cloudNotice)
        assertFalse(state.methods.first { it.kind == SummaryMethodKind.CLOUD }.enabled)
        assertFalse(state.primaryAction.enabled)
    }

    @Test
    fun deliveryReceiptMapsSummaryToneAndPerRecipientLabels() {
        val failed = receipt(
            CloudDeliverySummary.FAILED,
            listOf(
                "bob@example.com" to StatusDataSentDb.FORBIDDEN,
                "eve@example.com" to StatusDataSentDb.ERROR
            )
        )
        val state = buildSummaryUiState(
            input(fields = listOf(field("iban")), cloudReceipt = failed)
        )

        val delivery = requireNotNull(state.delivery)
        assertEquals("Cloud delivery receipt", delivery.sectionLabel)
        assertEquals("Failed", delivery.statusLabel)
        assertEquals(SummaryTone.DANGER, delivery.tone)
        assertEquals(
            listOf("Failed · not authorized", "Failed · retry available"),
            delivery.outcomes.map { it.label }
        )
        assertTrue(delivery.outcomes.all { it.tone == SummaryTone.DANGER })
    }

    @Test
    fun emailHandoffOnlyAppearsForEmailMethodAndConclusiveStates() {
        val opened = buildSummaryUiState(
            input(
                fields = listOf(field("iban")),
                selectedMethod = SummaryMethodKind.EMAIL,
                emailShareState = EmailShareState.ShareSheetOpened(
                    EmailShareLease(
                        attachmentId = "a1",
                        expiresAtEpochMillis = 0L,
                        kind = EmailShareKind.RESPONSE
                    )
                )
            )
        )
        val openedButCloudSelected = buildSummaryUiState(
            input(fields = listOf(field("iban")))
        )

        val handoff = requireNotNull(opened.handoff)
        assertEquals("Share sheet opened", handoff.statusLabel)
        assertEquals(SummaryTone.SUCCESS, handoff.tone)
        assertTrue(handoff.message.contains("not confirmed"))
        assertNull(openedButCloudSelected.handoff)
    }

    @Test
    fun emailShareLabelsFollowTheHandoffState() {
        assertEquals(
            "Preparing attachment...",
            label(emailShareState = EmailShareState.Preparing(emailKind()))
        )
        assertEquals(
            "Handoff failed",
            buildSummaryUiState(
                input(
                    fields = listOf(field("iban")),
                    selectedMethod = SummaryMethodKind.EMAIL,
                    emailShareState = EmailShareState.PreparationFailed(
                        kind = emailKind(),
                        message = "disk full"
                    )
                )
            ).handoff?.statusLabel
        )
        assertEquals(
            "Try sharing again",
            label(
                emailShareState = EmailShareState.LaunchFailed(
                    attachmentId = "a1",
                    message = "no app"
                )
            )
        )
    }

    private fun label(emailShareState: EmailShareState): String = buildSummaryUiState(
        input(
            fields = listOf(field("iban")),
            selectedMethod = SummaryMethodKind.EMAIL,
            emailShareState = emailShareState
        )
    ).primaryAction.label

    private fun input(
        kind: SummaryReviewKind = SummaryReviewKind.FIELD_VALUES,
        fields: List<FieldDomain> = emptyList(),
        recipients: List<UserDomain> = listOf(UserDomain(email = "mara@example.com")),
        selectedMethod: SummaryMethodKind = SummaryMethodKind.CLOUD,
        sensitiveAuthorized: Boolean = false,
        cloudExpiryDays: Int = 7,
        cloudReady: Boolean = true,
        cloudDisabledReason: String = "",
        emailShareState: EmailShareState = EmailShareState.Idle,
        cloudReceipt: CloudDeliveryReceipt? = null,
        cloudSending: Boolean = false,
        cloudLoading: Boolean = false,
        responseCompleted: Boolean = false,
        responseStatusUpdateFailed: Boolean = false,
        responseRequestId: String? = null,
        requestReady: Boolean = true
    ) = SummaryReviewInput(
        kind = kind,
        fields = fields,
        recipients = recipients,
        selectedMethod = selectedMethod,
        sensitiveAuthorized = sensitiveAuthorized,
        cloudExpiryDays = cloudExpiryDays,
        cloudReady = cloudReady,
        cloudDisabledReason = cloudDisabledReason,
        emailShareState = emailShareState,
        cloudReceipt = cloudReceipt,
        cloudSending = cloudSending,
        cloudLoading = cloudLoading,
        responseCompleted = responseCompleted,
        responseStatusUpdateFailed = responseStatusUpdateFailed,
        responseRequestId = responseRequestId,
        requestReady = requestReady
    )

    private fun field(
        key: String,
        value: String = "value-$key",
        alias: String = "",
        sensitive: Boolean = false
    ): FieldDomain = FieldDomain(
        key = key,
        value = if (sensitive) {
            FieldValueTypes.encodeForStorage(value, "sensitive").getOrThrow()
        } else {
            value
        },
        keyAlias = alias,
        dateAdded = Instant.EPOCH
    )

    private fun receipt(
        summary: CloudDeliverySummary,
        outcomes: List<Pair<String, StatusDataSentDb>> = listOf(
            "mara@example.com" to StatusDataSentDb.SUCCESS
        )
    ) = CloudDeliveryReceipt(
        kind = CloudDeliveryKind.DATA,
        transactionId = null,
        summary = summary,
        outcomes = outcomes.map { (address, status) -> CloudRecipientOutcome(address, status) }
    )

    private fun emailKind(): EmailShareKind = EmailShareKind.RESPONSE
}
