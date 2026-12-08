package com.shary.app.ui.screens.summary.presentation

import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.OutgoingRequestDraft
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.ResponseDraft
import com.shary.app.core.domain.models.UserDomain
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryReviewResolversTest {

    @Test
    fun requestReviewMatchesKnownRecipientsAndKeepsUnknownAddresses() {
        val mara = UserDomain(username = "Mara", email = "Mara@Example.com")
        val workflow = RequestWorkflowState(
            outgoingRequestDraft = OutgoingRequestDraft(
                requestId = "request-1",
                recipientAddresses = listOf("mara@example.com", "stranger@example.com")
            )
        )

        val resolved = resolveRequestReview(
            workflow = workflow,
            users = listOf(mara),
            draftRequestId = null,
            draftFields = { listOf(field("passport")) }
        )

        assertEquals(listOf("passport"), resolved.fields.map { it.key })
        assertEquals(listOf("Mara", ""), resolved.recipients.map { it.username })
        assertEquals(
            listOf("Mara@Example.com", "stranger@example.com"),
            resolved.recipients.map { it.email }
        )
        assertEquals("request-1", resolved.requestId)
        assertTrue(resolved.requestReady)
    }

    @Test
    fun requestReviewIgnoresTheDraftWhenTheRouteDoesNotMatch() {
        val workflow = RequestWorkflowState(
            outgoingRequestDraft = OutgoingRequestDraft(
                requestId = "request-1",
                recipientAddresses = listOf("mara@example.com")
            )
        )

        val resolved = resolveRequestReview(
            workflow = workflow,
            users = emptyList(),
            draftRequestId = "request-2",
            draftFields = { listOf(field("passport")) }
        )

        assertTrue(resolved.fields.isEmpty())
        assertTrue(resolved.recipients.isEmpty())
        assertEquals("request-2", resolved.requestId)
    }

    @Test
    fun routeDraftIdOverridesThePersistedDraftId() {
        val workflow = RequestWorkflowState(
            outgoingRequestDraft = OutgoingRequestDraft(requestId = "persisted")
        )

        val resolved = resolveRequestReview(
            workflow = workflow,
            users = emptyList(),
            draftRequestId = "  route-id  ",
            draftFields = { emptyList() }
        )

        assertEquals("route-id", resolved.requestId)
        assertFalse(resolved.responseStateMissing)
    }

    @Test
    fun fieldReviewUsesCachedFieldsForTheNormalShareRoute() {
        val cached = listOf(field("cached"))
        val live = listOf(field("live"))
        val mara = UserDomain(email = "mara@example.com")

        val resolved = resolveFieldReview(
            liveFields = live,
            users = emptyList(),
            workflow = RequestWorkflowState(),
            cachedFields = cached,
            cachedRecipients = listOf(mara),
            responseRequestId = null
        )

        assertEquals(listOf("cached"), resolved.fields.map { it.key })
        assertEquals(listOf(mara), resolved.recipients)
        assertEquals(null, resolved.responseRequestId)
        assertTrue(resolved.requestReady)
    }

    @Test
    fun fieldReviewUsesLiveFieldsForTheResponseRoute() {
        val cached = listOf(field("cached"))
        val live = listOf(field("matched"))

        val resolved = resolveFieldReview(
            liveFields = live,
            users = emptyList(),
            workflow = responseWorkflow(matchedKeys = listOf("matched")),
            cachedFields = cached,
            cachedRecipients = listOf(UserDomain(email = "bob@example.com")),
            responseRequestId = "request-alice"
        )

        assertEquals(listOf("matched"), resolved.fields.map { it.key })
        assertEquals(listOf("alice@example.com"), resolved.recipients.map { it.email })
        assertFalse(resolved.responseStateMissing)
        assertEquals("request-alice", resolved.responseRequestId)
    }

    @Test
    fun fieldReviewNeverFallsBackToContactsWhenTheResponseDraftIsMissing() {
        val resolved = resolveFieldReview(
            liveFields = listOf(field("matched")),
            users = emptyList(),
            workflow = responseWorkflow(matchedKeys = listOf("matched")),
            cachedFields = listOf(field("matched")),
            cachedRecipients = listOf(UserDomain(email = "bob@example.com")),
            responseRequestId = "different-request"
        )

        assertTrue(resolved.responseStateMissing)
        assertTrue(resolved.fields.isEmpty())
        assertTrue(resolved.recipients.isEmpty())
    }

    private fun field(key: String) = FieldDomain(key = key, value = "value", dateAdded = Instant.EPOCH)

    private fun responseWorkflow(matchedKeys: List<String>): RequestWorkflowState {
        val request = RequestDomain(
            fields = listOf(field("requested")),
            user = "alice@example.com",
            recipients = listOf("owner@example.com"),
            dateAdded = Instant.EPOCH,
            owned = false,
            responded = false,
            id = "request-alice",
            requesterId = "sender-hash-alice"
        )
        return RequestWorkflowState(
            activeReceivedRequest = request,
            responseDraft = ResponseDraft(
                requestId = request.id,
                requesterId = request.requesterId,
                requesterAddress = request.user,
                matchedFieldKeys = matchedKeys
            )
        )
    }
}
