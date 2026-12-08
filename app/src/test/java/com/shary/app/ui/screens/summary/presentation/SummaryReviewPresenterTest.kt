package com.shary.app.ui.screens.summary.presentation

import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.email.EmailShareKind
import com.shary.app.application.email.EmailShareLease
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.OutgoingRequestDraft
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryEffect
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryReviewKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryReviewPresenterTest {

    @Test
    fun fieldReviewStartsWithResolvedRowsRecipientsAndCloudCta() = runSummaryPresenterTest { env ->
        val mara = UserDomain(username = "Mara", email = "mara@example.com")
        env.fields.value = listOf(env.field("iban"), env.field("passport"))
        env.source.users.value = listOf(mara)
        env.startFieldReview(
            cachedFields = env.fields.value,
            cachedRecipients = listOf(mara)
        )

        val state = env.presenter.snapshot.value.state
        assertEquals(SummaryReviewKind.FIELD_VALUES, state.kind)
        assertEquals("2 fields · 1 recipients", state.subtitle)
        assertEquals(listOf("iban", "passport"), state.rows.map { it.key })
        assertEquals("Send encrypted via cloud", state.primaryAction.label)
        assertTrue(state.primaryAction.enabled)
        assertEquals(listOf("iban", "passport"), env.presenter.snapshot.value.payload.fields.map { it.key })
    }

    @Test
    fun methodSelectionSwitchesDisclosureAndPrimaryLabel() = runSummaryPresenterTest { env ->
        env.source.users.value = listOf(UserDomain(email = "mara@example.com"))
        env.fields.value = listOf(env.field("iban"))
        env.startFieldReview(cachedFields = env.fields.value)

        env.presenter.onAction(SummaryAction.MethodSelected(SummaryMethodKind.EMAIL))

        val state = env.presenter.snapshot.value.state
        assertEquals(SummaryMethodKind.EMAIL, state.selectedMethod)
        assertTrue(state.privacy.disclosure.contains("readable JSON attachment"))
        assertEquals("Choose sharing app", state.primaryAction.label)
        assertEquals(SummaryMethodKind.EMAIL, env.presenter.snapshot.value.payload.selectedMethod)
    }

    @Test
    fun sensitiveFieldsStartLockedAndUnlockRevealsThem() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("token", "hunter2", sensitive = true))
        env.beginFieldReview()
        val locked = env.presenter.snapshot.value.state
        assertTrue(locked.sensitive.locked)
        assertFalse(locked.primaryAction.enabled)

        env.gateway.authorizeOnRequest = true
        env.presenter.onAction(SummaryAction.UnlockSensitiveRequested)

        val unlocked = env.presenter.snapshot.value.state
        assertEquals(1, env.gateway.calls)
        assertFalse(unlocked.sensitive.locked)
        assertEquals("hunter2", unlocked.rows.single().valueDisplay)
        assertTrue(unlocked.primaryAction.enabled)
    }

    @Test
    fun authFailureProducesTheMessageEffect() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("token", sensitive = true))
        env.beginFieldReview()
        env.gateway.authorizeOnRequest = false
        env.gateway.errorMessage = "Biometric check unavailable"

        env.presenter.onAction(SummaryAction.UnlockSensitiveRequested)

        assertEquals(
            SummaryEffect.ShowMessage("Biometric check unavailable"),
            env.effects.last()
        )
        assertTrue(env.presenter.snapshot.value.state.sensitive.locked)
    }

    @Test
    fun primaryClickWhileLockedRequestsAccessInsteadOfSubmitting() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("token", sensitive = true))
        env.beginFieldReview()
        env.gateway.authorizeOnRequest = false

        env.presenter.onAction(SummaryAction.PrimaryClicked)

        assertTrue(env.effects.none { it == SummaryEffect.SubmitPrimary })
        assertTrue(env.effects.last() is SummaryEffect.ShowMessage)
    }

    @Test
    fun primaryClickSubmitsOnceUnlocked() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.beginFieldReview()

        env.presenter.onAction(SummaryAction.PrimaryClicked)

        assertEquals(SummaryEffect.SubmitPrimary, env.effects.last())
    }

    @Test
    fun disabledCloudMethodReportsTheCloudReason() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.beginFieldReview()
        env.source.cloudState.value = CloudState(isOnline = false, isUserValidated = true)

        env.presenter.onAction(SummaryAction.DisabledMethodClicked(SummaryMethodKind.CLOUD))

        assertEquals(
            SummaryEffect.ShowMessage("Cloud disabled: Cloud offline"),
            env.effects.last()
        )
        assertFalse(env.presenter.snapshot.value.state.primaryAction.enabled)
    }

    @Test
    fun backClickAsksTheHostToNavigate() = runSummaryPresenterTest { env ->
        env.beginFieldReview()

        env.presenter.onAction(SummaryAction.BackRequested)

        assertEquals(SummaryEffect.NavigateBack, env.effects.last())
    }

    @Test
    fun changingTheResolvedFieldsRelocksSensitiveValues() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("token", "hunter2", sensitive = true))
        env.source.workflow.value = responseWorkflow(matchedKeys = listOf("token"))
        env.startFieldReview(
            cachedFields = env.fields.value,
            cachedRecipients = listOf(UserDomain(email = "bob@example.com")),
            responseRequestId = "request-alice"
        )
        env.presenter.onAction(SummaryAction.UnlockSensitiveRequested)
        assertFalse(env.presenter.snapshot.value.state.sensitive.locked)

        env.fields.value = listOf(env.field("token", "hunter3", sensitive = true))

        assertTrue(env.presenter.snapshot.value.state.sensitive.locked)
        assertEquals("*****", env.presenter.snapshot.value.state.rows.single().valueDisplay)
    }

    @Test
    fun screenStopRelocksSensitiveValuesWithoutPrompting() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("token", sensitive = true))
        env.beginFieldReview()
        val callsAfterStart = env.gateway.calls
        env.presenter.onAction(SummaryAction.UnlockSensitiveRequested)
        assertFalse(env.presenter.snapshot.value.state.sensitive.locked)

        env.presenter.onScreenStopped()

        assertTrue(env.presenter.snapshot.value.state.sensitive.locked)
        assertEquals(callsAfterStart + 1, env.gateway.calls)
    }

    @Test
    fun partialReceiptProjectsRetryLabelAndOutcomes() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.beginFieldReview()
        env.source.cloudDeliveryState.value = CloudDeliveryState.Receipt(
            env.receipt(
                CloudDeliverySummary.PARTIAL,
                listOf(
                    "mara@example.com" to com.shary.app.core.domain.types.enums.StatusDataSentDb.SUCCESS,
                    "bob@example.com" to com.shary.app.core.domain.types.enums.StatusDataSentDb.NOT_FOUND
                )
            )
        )

        val state = env.presenter.snapshot.value.state
        assertEquals("Retry failed (1)", state.primaryAction.label)
        assertTrue(state.primaryAction.enabled)
        assertEquals("Partially sent", state.delivery?.statusLabel)
        assertEquals(2, state.delivery?.outcomes?.size)
    }

    @Test
    fun responseStatusRetryClearsTheFailureFlag() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.source.workflow.value = responseWorkflow(matchedKeys = listOf("iban"))
        env.startFieldReview(
            cachedFields = env.fields.value,
            cachedRecipients = listOf(UserDomain(email = "bob@example.com")),
            responseRequestId = "request-alice"
        )
        env.source.cloudDeliveryState.value = CloudDeliveryState.Receipt(
            env.receipt(CloudDeliverySummary.SENT)
        )

        env.presenter.onResponseStatusUpdateFailed()
        val failed = env.presenter.snapshot.value.state.primaryAction
        assertEquals("Retry request status update", failed.label)
        assertTrue(failed.enabled)

        env.presenter.onResponseStatusRetryRequested()
        val pending = env.presenter.snapshot.value.state.primaryAction
        assertEquals("Updating request...", pending.label)
        assertFalse(pending.enabled)
    }

    @Test
    fun emailShareStateDrivesPrimaryLabelAndHandoff() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.beginFieldReview()
        env.presenter.onAction(SummaryAction.MethodSelected(SummaryMethodKind.EMAIL))

        env.source.emailShareState.value = EmailShareState.ShareSheetOpened(
            EmailShareLease("a1", 0L, EmailShareKind.RESPONSE)
        )

        val state = env.presenter.snapshot.value.state
        assertEquals("Open another sharing app", state.primaryAction.label)
        assertEquals("Share sheet opened", state.handoff?.statusLabel)
    }

    @Test
    fun requestReviewResolvesDraftFieldsAndRequestId() = runSummaryPresenterTest { env ->
        val mara = UserDomain(username = "Mara", email = "mara@example.com")
        env.source.users.value = listOf(mara)
        env.source.workflow.value = RequestWorkflowState(
            outgoingRequestDraft = OutgoingRequestDraft(
                requestedFields = emptyList(),
                requestId = "request-1",
                recipientAddresses = listOf("mara@example.com")
            )
        )
        env.startRequestReview(draftFields = { listOf(env.field("passport", alias = "Passport")) })

        val snapshot = env.presenter.snapshot.value
        assertEquals(SummaryReviewKind.REQUESTED_KEYS, snapshot.state.kind)
        assertEquals("1 requested keys · 1 recipients", snapshot.state.subtitle)
        assertEquals(listOf("passport"), snapshot.state.rows.map { it.key })
        assertEquals("request-1", snapshot.payload.requestId)
        assertTrue(snapshot.state.primaryAction.enabled)
    }

    @Test
    fun requestReviewWithoutAMatchingDraftStaysEmptyAndDisabled() = runSummaryPresenterTest { env ->
        env.source.workflow.value = RequestWorkflowState(
            outgoingRequestDraft = OutgoingRequestDraft(requestId = "other-request")
        )
        env.startRequestReview(
            draftRequestId = "request-1",
            draftFields = { listOf(env.field("passport")) }
        )

        val state = env.presenter.snapshot.value.state
        assertTrue(state.rows.isEmpty())
        assertFalse(state.primaryAction.enabled)
    }

    @Test
    fun requestReviewCannotSubmitABlankRequestId() = runSummaryPresenterTest { env ->
        env.startRequestReview(draftFields = { listOf(env.field("passport")) })

        val state = env.presenter.snapshot.value.state
        assertFalse(state.primaryAction.enabled)
        assertEquals("", env.presenter.snapshot.value.payload.requestId)
    }

    @Test
    fun responseMissingFlagIsExposedToTheHost() = runSummaryPresenterTest { env ->
        env.fields.value = listOf(env.field("iban"))
        env.startFieldReview(
            cachedFields = env.fields.value,
            responseRequestId = "request-alice"
        )

        assertTrue(env.presenter.snapshot.value.responseStateMissing)
        assertTrue(env.presenter.snapshot.value.payload.recipients.isEmpty())
        assertEquals("request-alice", env.presenter.snapshot.value.payload.responseRequestId)
    }
}

private fun SummaryPresenterTestEnv.beginFieldReview(
    cachedRecipients: List<UserDomain> = listOf(UserDomain(email = "mara@example.com"))
) {
    startFieldReview(cachedFields = fields.value, cachedRecipients = cachedRecipients)
}

private fun responseWorkflow(matchedKeys: List<String>): RequestWorkflowState {
    val request = com.shary.app.core.domain.models.RequestDomain(
        fields = listOf(
            com.shary.app.core.domain.models.FieldDomain(
                key = "iban",
                value = "requested",
                dateAdded = java.time.Instant.EPOCH
            )
        ),
        user = "alice@example.com",
        recipients = listOf("owner@example.com"),
        dateAdded = java.time.Instant.EPOCH,
        owned = false,
        responded = false,
        id = "request-alice",
        requesterId = "sender-hash-alice"
    )
    return RequestWorkflowState(
        activeReceivedRequest = request,
        responseDraft = com.shary.app.core.domain.models.ResponseDraft(
            requestId = request.id,
            requesterId = request.requesterId,
            requesterAddress = request.user,
            matchedFieldKeys = matchedKeys
        )
    )
}
