package com.shary.app.ui.screens.request.presentation

import com.shary.app.application.request.RequestDraftFieldAddOutcome
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.events.RequestEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.core.domain.types.valueobjects.DataPayload
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsEffect
import com.shary.app.ui.screens.request.contract.RequestsListMode
import com.shary.app.ui.screens.request.contract.RequestsNavigationTarget
import com.shary.app.ui.screens.request.contract.RequestsSectionTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestsPresenterActionTest {
    @Test
    fun queryChangeClosesDetailAndClearsActiveReceivedWorkflow() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.CardTapped(active.id))
        assertNotNull(env.presenter.hostState.value.detail)

        env.presenter.onAction(RequestsAction.QueryChanged("alice"))

        assertEquals("alice", env.presenter.state.value.query)
        assertEquals(1, env.commands.activeClears)
        assertNull(env.presenter.hostState.value.detail)

        env.presenter.onAction(RequestsAction.QueryChanged("alice"))

        assertEquals(1, env.commands.activeClears)
    }

    @Test
    fun queryChangeInSentModeDoesNotTouchReceivedWorkflow() = runRequestsPresenterTest { env ->
        env.publishSent(env.request("s1"))

        env.presenter.onAction(RequestsAction.QueryChanged("bob"))

        assertEquals(0, env.commands.activeClears)
        assertEquals("bob", env.presenter.state.value.query)
    }

    @Test
    fun modeSelectionRoutesToViewModelAndClosesDetail() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.CardTapped(active.id))

        env.presenter.onAction(RequestsAction.ModeSelected(RequestsListMode.SENT))

        assertEquals(listOf(RequestListMode.SENT), env.commands.listModes)
        assertNull(env.presenter.hostState.value.detail)
    }

    @Test
    fun receivedSelectionTogglesActiveRequestAndReportsRejectedSelect() = runRequestsPresenterTest { env ->
        val first = env.request("request-1")
        val second = env.request("request-2")
        env.publishReceived(first, second)

        env.presenter.onAction(RequestsAction.SelectionToggled(second.id))
        assertEquals(listOf(second), env.commands.activeSets)

        env.publishReceived(first, second, active = second)
        env.presenter.onAction(RequestsAction.SelectionToggled(second.id))
        assertEquals(1, env.commands.activeClears)

        env.commands.acceptActiveRequest = false
        env.publishReceived(first, second)
        env.presenter.onAction(RequestsAction.SelectionToggled(second.id))

        assertTrue(
            env.messages().contains(
                "This request is completed or has no verified requester identity"
            )
        )
    }

    @Test
    fun sentModeSelectionToggleIsANoOp() = runRequestsPresenterTest { env ->
        env.publishSent(env.request("s1", recipients = listOf("bob@example.com")))

        env.presenter.onAction(RequestsAction.SelectionToggled("s1"))

        assertTrue(env.commands.activeSets.isEmpty())
        assertEquals(0, env.commands.activeClears)
    }

    @Test
    fun matchRequestRequiresActiveSelection() = runRequestsPresenterTest { env ->
        val request = env.request("request-1")
        env.publishReceived(request)

        env.presenter.onAction(RequestsAction.MatchRequested(request.id))

        assertNull(env.presenter.hostState.value.match)
        assertTrue(env.messages().contains("Select this request before matching fields"))

        env.publishReceived(request, active = request)
        env.presenter.onAction(RequestsAction.MatchRequested(request.id))

        assertNotNull(env.presenter.hostState.value.match)
    }

    @Test
    fun dockAndShelfPrimaryFollowTheCurrentMode() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.DockPrimaryClicked)
        assertNotNull(env.presenter.hostState.value.match)

        env.presenter.dismissMatch()
        env.publishSent(env.request("s1"), draft = listOf(env.requestField("wifi")))
        env.presenter.onAction(RequestsAction.DockPrimaryClicked)
        assertTrue(env.presenter.hostState.value.addRequestVisible)

        env.presenter.dismissAddRequest()
        env.publishReceived(active)
        env.presenter.onAction(RequestsAction.ShelfPrimaryClicked)
        assertTrue(env.messages().contains("Select a received request first"))
    }

    @Test
    fun clearSelectionRoutesByMode() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.ClearSelectionClicked)
        assertEquals(1, env.commands.activeClears)
        assertEquals(0, env.commands.draftClears)

        env.publishSent(env.request("s1"), draft = listOf(env.requestField("wifi")))
        env.presenter.onAction(RequestsAction.ClearSelectionClicked)
        assertEquals(1, env.commands.activeClears)
        assertEquals(1, env.commands.draftClears)
    }

    @Test
    fun deleteDraftFieldsShowsUndoAndRestoresSnapshot() = runRequestsPresenterTest { env ->
        val draft = listOf(env.requestField("wifi"), env.requestField("pin"))
        env.publishSent(env.request("s1"), draft = draft)

        env.presenter.onAction(RequestsAction.DeleteDraftFieldsRequested)

        assertEquals(1, env.commands.draftClears)
        val undo = env.effects.filterIsInstance<RequestsEffect.ShowUndoMessage>().single()
        assertEquals("Deleted 2 drafted fields", undo.message)

        env.presenter.onUndoDelete()

        assertEquals(listOf(draft), env.commands.draftRestores)
    }

    @Test
    fun emptyActionClearsSearchBeforeAnythingElse() = runRequestsPresenterTest { env ->
        env.publishReceived(env.request("r1"))
        env.presenter.onAction(RequestsAction.QueryChanged("no-match"))
        env.presenter.onAction(RequestsAction.EmptyActionClicked)

        assertEquals("", env.presenter.state.value.query)
        assertTrue(env.commands.inboxLoads.isEmpty())
    }

    @Test
    fun emptyActionInSentModeOpensAddDialog() = runRequestsPresenterTest { env ->
        env.publishSent()

        env.presenter.onAction(RequestsAction.EmptyActionClicked)

        assertEquals("No sent requests", env.presenter.state.value.empty.title)
        assertTrue(env.presenter.hostState.value.addRequestVisible)
    }

    @Test
    fun emptyActionInReceivedModeHonoursCloudReadiness() = runRequestsPresenterTest { env ->
        env.publishReceived()
        env.source.cloudState.value = CloudState(isOnline = false, isUserValidated = false)

        env.presenter.onAction(RequestsAction.EmptyActionClicked)

        assertTrue(env.commands.inboxLoads.isEmpty())
        assertTrue(env.messages().contains("Cloud unavailable or not verified"))

        env.source.cloudState.value = CloudState(isOnline = true, isUserValidated = true)
        env.presenter.onAction(RequestsAction.EmptyActionClicked)

        assertEquals(listOf("owner@example.com"), env.commands.inboxLoads)
    }

    @Test
    fun cloudInboxHonoursOwnerWifiAndBiometricGates() = runRequestsPresenterTest { env ->
        env.publishReceived(env.request("r1"))

        env.host.ownerEmail = ""
        env.presenter.onAction(RequestsAction.CloudInboxClicked)
        assertTrue(env.messages().contains("User not logged in"))
        assertTrue(env.commands.inboxLoads.isEmpty())

        env.host.ownerEmail = "owner@example.com"
        env.source.settings.value = AppSettings(wifiOnlyCloudSync = true)
        env.host.onWifi = false
        env.presenter.onAction(RequestsAction.CloudInboxClicked)
        assertTrue(
            env.messages().any { it.startsWith("Wi-Fi only sync is enabled") }
        )

        env.host.onWifi = true
        env.source.settings.value = AppSettings(requireBiometricForCloudInbox = true)
        env.host.cloudAuthSucceeds = false
        env.presenter.onAction(RequestsAction.CloudInboxClicked)
        assertTrue(env.messages().contains("Biometric check unavailable on this screen"))
        assertTrue(env.commands.inboxLoads.isEmpty())

        env.host.cloudAuthSucceeds = true
        env.presenter.onAction(RequestsAction.CloudInboxClicked)

        assertEquals(2, env.host.cloudAuthCalls)
        assertEquals(listOf("owner@example.com"), env.commands.inboxLoads)
        assertTrue(env.presenter.hostState.value.inboxVisible)
    }

    @Test
    fun cloudInboxRejectsUnreadyCloudWithoutLoading() = runRequestsPresenterTest { env ->
        env.publishReceived(env.request("r1"))
        env.source.cloudState.value = CloudState(isOnline = true, isUserValidated = false)

        env.presenter.onAction(RequestsAction.CloudInboxClicked)

        assertTrue(env.commands.inboxLoads.isEmpty())
        assertTrue(env.messages().contains("Cloud unavailable or not verified"))
    }

    @Test
    fun addRequestedFieldClosesDialogOnlyWhenAdded() = runRequestsPresenterTest { env ->
        env.publishSent()
        env.presenter.onAction(RequestsAction.EmptyActionClicked)

        env.commands.addOutcome = RequestDraftFieldAddOutcome.DUPLICATE
        assertEquals(
            RequestDraftFieldAddOutcome.DUPLICATE,
            env.presenter.submitAddRequestedField("wifi", "")
        )
        assertTrue(env.presenter.hostState.value.addRequestVisible)
        assertTrue(env.messages().isEmpty())

        env.commands.addOutcome = RequestDraftFieldAddOutcome.ADDED
        env.presenter.submitAddRequestedField("wifi", "Home Wi-Fi")

        assertEquals("wifi", env.commands.draftAdds.last().key)
        assertEquals("Home Wi-Fi", env.commands.draftAdds.last().keyAlias)
        assertEquals("", env.commands.draftAdds.last().value)
        assertFalse(env.presenter.hostState.value.addRequestVisible)
        assertTrue(env.messages().contains("Requested key 'wifi' added"))
    }

    @Test
    fun submitMatchNavigatesOnPersistedDraft() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.DockPrimaryClicked)

        env.presenter.submitMatch(active.fields)

        assertEquals(listOf(active.fields), env.commands.prepares)
        assertNull(env.presenter.hostState.value.match)
        assertTrue(
            env.effects.any {
                it is RequestsEffect.OpenResponseReview &&
                    it.responseRequestId == "response-request-id"
            }
        )
    }

    @Test
    fun submitMatchFailureKeepsDialogOpen() = runRequestsPresenterTest { env ->
        val active = env.request("request-active")
        env.publishReceived(active, active = active)
        env.presenter.onAction(RequestsAction.DockPrimaryClicked)
        env.commands.prepareResult = null

        env.presenter.submitMatch(active.fields)

        assertNotNull(env.presenter.hostState.value.match)
        assertTrue(env.messages().contains("Unable to persist the response review draft"))
    }

    @Test
    fun inboxDecisionsUseOwnerGuardAndCloseAfterReceiptConsumption() =
        runRequestsPresenterTest { env ->
            env.publishReceived(env.request("r1"))
            env.presenter.onAction(RequestsAction.CloudInboxClicked)
            val item = inboxItem()

            env.presenter.acceptInboxItem(item)
            env.presenter.rejectInboxItem(item)

            assertEquals(listOf("owner@example.com" to item), env.commands.inboxAccepts)
            assertEquals(listOf("owner@example.com" to item), env.commands.inboxRejects)

            env.presenter.consumeInboxReceipt(hasMoreItems = true)
            assertEquals(1, env.commands.receiptConsumes)
            assertTrue(env.presenter.hostState.value.inboxVisible)

            env.presenter.consumeInboxReceipt(hasMoreItems = false)
            assertEquals(2, env.commands.receiptConsumes)
            assertFalse(env.presenter.hostState.value.inboxVisible)
        }

    @Test
    fun inboxDecisionWithoutOwnerDoesNothing() = runRequestsPresenterTest { env ->
        env.host.ownerEmail = ""
        env.publishReceived(env.request("r1"))
        env.presenter.onAction(RequestsAction.CloudInboxClicked)

        env.presenter.acceptInboxItem(inboxItem())

        assertTrue(env.commands.inboxAccepts.isEmpty())
        assertTrue(env.messages().contains("User not logged in"))
    }

    @Test
    fun requestEventsProduceSnackbarCopy() = runRequestsPresenterTest { env ->
        env.publishReceived()

        env.source.requestEvents.tryEmit(RequestEvent.FetchedFromCloud(3))
        env.source.requestEvents.tryEmit(RequestEvent.CloudInboxAccepted(2, true))
        env.source.requestEvents.tryEmit(RequestEvent.CloudInboxRejected(false))

        val messages = env.messages()
        assertTrue(messages.contains("Fetched and matched 3 fields from request"))
        assertTrue(
            messages.contains(
                "Local received request available with 2 keys; cloud acknowledged Accept."
            )
        )
        assertTrue(
            messages.contains("No local request was imported. Cloud acknowledgement unavailable.")
        )
    }

    @Test
    fun passwordChangeClosesDialogAndNavigatesToLogin() = runRequestsPresenterTest { env ->
        env.publishReceived()
        env.presenter.onAction(RequestsAction.ChangePasswordRequested)
        assertTrue(env.presenter.hostState.value.changePasswordVisible)

        env.source.fieldEvents.tryEmit(FieldEvent.PasswordChanged)

        assertFalse(env.presenter.hostState.value.changePasswordVisible)
        assertTrue(
            env.effects.any {
                it is RequestsEffect.Navigate &&
                    it.target == RequestsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE
            }
        )
    }

    @Test
    fun passwordErrorOnlySurfacesWhileDialogIsOpen() = runRequestsPresenterTest { env ->
        env.publishReceived()
        env.source.fieldEvents.tryEmit(FieldEvent.Error(IllegalStateException("hidden")))

        assertTrue(env.messages().isEmpty())

        env.presenter.onAction(RequestsAction.ChangePasswordRequested)
        env.source.fieldEvents.tryEmit(FieldEvent.Error(IllegalStateException("boom")))

        assertTrue(env.messages().contains("boom"))
    }

    @Test
    fun overflowAndSectionActionsEmitNavigation() = runRequestsPresenterTest { env ->
        env.publishReceived()

        env.presenter.onAction(RequestsAction.SettingsRequested)
        env.presenter.onAction(RequestsAction.SectionSelected(RequestsSectionTab.REQUESTS))
        env.presenter.onAction(RequestsAction.SectionSelected(RequestsSectionTab.FIELDS))
        env.presenter.onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONNECT))
        env.presenter.onAction(RequestsAction.SectionSelected(RequestsSectionTab.CONTACTS))

        val targets = env.effects.filterIsInstance<RequestsEffect.Navigate>().map { it.target }
        assertEquals(
            listOf(
                RequestsNavigationTarget.SETTINGS,
                RequestsNavigationTarget.FIELDS_SECTION,
                RequestsNavigationTarget.CONNECTORS_SECTION,
                RequestsNavigationTarget.CONTACTS_SECTION
            ),
            targets
        )
    }

    @Test
    fun logoutClearsFieldSelectionAndEmitsLogout() = runRequestsPresenterTest { env ->
        env.publishReceived()

        env.presenter.onAction(RequestsAction.LogoutRequested)

        assertEquals(1, env.commands.fieldSelectionClears)
        assertTrue(env.effects.contains(RequestsEffect.Logout))
    }

    @Test
    fun changePasswordDelegatesToHostGateway() = runRequestsPresenterTest { env ->
        env.presenter.submitChangePassword("old", "new", "new")

        assertEquals(
            listOf(Triple("old", "new", "new")),
            env.host.passwordChanges
        )
    }

    private fun inboxItem(verification: String = "verification-1"): CloudInboxItem =
        CloudInboxItem(
            payload = DataPayload(
                user = "sender-hash",
                recipient = "owner@example.com",
                creationAt = 1_700_000_000L,
                expiresAt = 1_700_086_400L,
                data = "data",
                verification = verification,
                signature = "signature"
            ),
            previewFieldNames = listOf("wifi")
        )
}
