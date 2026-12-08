package com.shary.app.ui.screens.request.presentation

import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsDockDestination
import com.shary.app.ui.screens.request.contract.RequestsEmptyUi
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsShelfDestination
import com.shary.app.ui.screens.request.contract.RequestsStatusTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestsPresenterStateTest {
    @Test
    fun projectsReceivedRowsCountsAndActiveRequest() = runRequestsPresenterTest { env ->
        val active = env.request("request-active", sender = "alice@example.com", keys = listOf("wifi", "pin"))
        val other = env.request("request-other", sender = "", keys = listOf("address"))
        env.source.settings.value = AppSettings(compactListMode = true)
        env.publishReceived(active, other, active = active)

        val state = env.presenter.state.value

        assertEquals(RequestsListMode.RECEIVED, state.mode)
        assertEquals(2, state.rows.size)
        assertEquals(2, state.receivedCount)
        assertEquals(2, state.visibleCount)
        assertEquals("alice@example.com", state.rows[0].senderName)
        assertEquals("Unknown sender", state.rows[1].senderName)
        assertEquals(listOf("wifi", "pin"), state.rows[0].fieldKeys)
        assertEquals(2, state.rows[0].fieldCount)
        assertEquals("Pending", state.rows[0].statusLabel)
        assertEquals(RequestsStatusTone.PENDING, state.rows[0].statusTone)
        assertTrue(state.rows[0].showMatchAction)
        assertTrue(state.rows[0].isActive)
        assertFalse(state.rows[1].isActive)
        assertEquals(active.dateAdded.toRequestTimestampLabel(), state.rows[0].timestampLabel)
        assertTrue(state.layout.compactList)
        assertEquals(RequestsEmptyUi(), state.empty)
    }

    @Test
    fun receivedSelectionProjectsCommandDockWithDraftFieldCount() = runRequestsPresenterTest { env ->
        val active = env.request("request-active", keys = listOf("wifi", "pin", "address"))
        env.publishReceived(active, active = active)

        val dock = env.presenter.state.value.dock

        assertNotNull(dock)
        assertEquals(3, dock!!.selectedCount)
        assertEquals("Match fields", dock.primaryLabel)
        assertEquals("Match selected request fields", dock.primaryContentDescription)
        assertEquals(RequestsDockDestination.MATCH_FIELDS, dock.primaryDestination)
        assertFalse(dock.canDeleteSelection)
        assertTrue(env.presenter.state.value.hasSelection)
    }

    @Test
    fun queryFiltersRowsAndSwitchesEmptyCopy() = runRequestsPresenterTest { env ->
        val alice = env.request("a", sender = "alice@example.com")
        val carol = env.request("c", sender = "carol@example.com", keys = listOf("phone"))
        env.publishReceived(alice, carol)

        env.presenter.onAction(RequestsAction.QueryChanged("PHONE"))
        assertEquals(listOf("c"), env.presenter.state.value.rows.map { it.id })
        assertEquals(1, env.presenter.state.value.visibleCount)

        env.presenter.onAction(RequestsAction.QueryChanged("missing"))
        assertEquals(emptyList<String>(), env.presenter.state.value.rows.map { it.id })
        assertEquals(
            RequestsEmptyUi(
                title = "No matching requests",
                body = "Try a different sender, recipient, or field key",
                actionLabel = "Clear search"
            ),
            env.presenter.state.value.empty
        )
    }

    @Test
    fun sentModeProjectsDeliveryStatusAndDeletableDock() = runRequestsPresenterTest { env ->
        val sent = env.request(
            "s1",
            deliveryOutcomes = listOf(RequestsPresenterTestEnv.sentOutcome())
        )
        val failed = env.request(
            "s2",
            deliveryOutcomes = listOf(
                RequestsPresenterTestEnv.sentOutcome(StatusDataSentDb.FORBIDDEN)
            )
        )
        env.publishSent(
            sent,
            failed,
            draft = listOf(env.requestField("wifi"), env.requestField("pin"))
        )

        val state = env.presenter.state.value

        assertEquals(RequestsListMode.SENT, state.mode)
        assertEquals("Sent", state.rows[0].statusLabel)
        assertEquals(RequestsStatusTone.SENT, state.rows[0].statusTone)
        assertEquals("Failed", state.rows[1].statusLabel)
        assertEquals(RequestsStatusTone.FAILED, state.rows[1].statusTone)
        assertFalse(state.rows[0].showMatchAction)
        assertFalse(state.rows[0].isActive)

        val dock = state.dock
        assertNotNull(dock)
        assertEquals(2, dock!!.selectedCount)
        assertEquals("Add requested key", dock.primaryLabel)
        assertEquals(RequestsDockDestination.ADD_REQUESTED_KEY, dock.primaryDestination)
        assertTrue(dock.canDeleteSelection)
    }

    @Test
    fun emptySelectionFallsBackToActionShelf() = runRequestsPresenterTest { env ->
        env.publishReceived(env.request("r1"))

        val state = env.presenter.state.value

        assertNull(state.dock)
        assertFalse(state.hasSelection)
        assertEquals("Match fields", state.shelf.primaryLabel)
        assertEquals(RequestsShelfDestination.MATCH_FIELDS, state.shelf.primaryDestination)
        assertTrue(state.cloud.ready)
        assertEquals("Open request cloud inbox", state.cloud.contentDescription)
    }

    @Test
    fun cloudUnavailabilityDisablesTheShelfEntry() = runRequestsPresenterTest { env ->
        env.source.cloudState.value = CloudState(isOnline = false, isUserValidated = true)
        env.publishReceived(env.request("r1"))

        val state = env.presenter.state.value

        assertFalse(state.cloud.ready)
        assertEquals("Cloud unavailable", state.cloud.contentDescription)
    }

    @Test
    fun detailProjectsMatchedCountAndPrimaryLabel() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)

        env.presenter.onAction(RequestsAction.CardTapped(active.id))

        val detail = env.presenter.hostState.value.detail
        assertNotNull(detail)
        assertEquals(active, detail!!.request)
        assertEquals(RequestListMode.RECEIVED, detail.mode)
        assertEquals(0, detail.matchedFieldCount)
        assertEquals("Match fields", detail.primaryActionLabel)

        val workflow = env.source.requestWorkflow.value
        env.source.requestWorkflow.value = workflow.copy(
            responseDraft = workflow.responseDraft?.copy(matchedFieldKeys = listOf("wifi"))
        )

        assertEquals("Continue matching", env.presenter.hostState.value.detail?.primaryActionLabel)
        assertEquals(1, env.presenter.hostState.value.detail?.matchedFieldCount)

        env.source.receivedRequests.value = listOf(active.copy(responded = true))
        assertNull(env.presenter.hostState.value.detail?.primaryActionLabel)
    }

    @Test
    fun matchDialogReceivesStoredAndRequestedFields() = runRequestsPresenterTest { env ->
        val active = env.request("request-active", keys = listOf("wifi"))
        env.publishReceived(active, active = active)
        env.source.fields.value = listOf(env.storedField("wifi"))

        env.presenter.onAction(RequestsAction.DockPrimaryClicked)

        val match = env.presenter.hostState.value.match
        assertNotNull(match)
        assertEquals(listOf("wifi"), match!!.storedFields.map { it.key })
        assertEquals(listOf("wifi"), match.requestFields.map { it.key })
    }

    @Test
    fun inboxStatePassesThroughToHostOnly() = runRequestsPresenterTest { env ->
        env.publishReceived(env.request("r1"))
        env.source.isRequestInboxLoading.value = true

        env.presenter.onAction(RequestsAction.CloudInboxClicked)

        val host = env.presenter.hostState.value
        assertTrue(host.inboxVisible)
        assertTrue(host.inboxLoading)
        assertTrue(host.inboxItems.isEmpty())    }
}
