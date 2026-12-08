package com.shary.app.ui.screens.user.presentation

import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsEffect
import com.shary.app.ui.screens.user.contract.ContactsNavigationTarget
import com.shary.app.ui.screens.user.contract.ContactsSectionTab
import com.shary.app.viewmodels.user.ContactEditorOperation
import com.shary.app.viewmodels.user.ContactEditorOperationState
import com.shary.app.viewmodels.user.UserEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactsPresenterActionTest {
    @Test
    fun queryAndClearFiltersUpdateStateAndViewModel() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.QueryChanged("ada"))
        assertEquals("ada", env.presenter.state.value.query)
        assertEquals("ada", env.commands.searches.last())

        env.presenter.onAction(ContactsAction.TagFilterChanged("Work"))
        env.presenter.onAction(ContactsAction.FiltersCleared)

        assertEquals("", env.presenter.state.value.query)
        assertEquals(CONTACTS_FILTER_ALL, env.presenter.state.value.activeFilter)
        assertEquals("", env.commands.searches.last())
    }

    @Test
    fun selectionActionsRouteToViewModel() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada)

        env.presenter.onAction(ContactsAction.SelectionToggled("ada@example.com"))
        assertEquals(listOf(ada), env.commands.toggles)

        env.presenter.onAction(ContactsAction.SelectionCleared)
        assertEquals(1, env.commands.clearSelectionCount)
    }

    @Test
    fun deleteSelectionShowsUndoAndRestoresSnapshot() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        val bob = env.contact("bob@example.com")
        env.publishUsers(ada, bob, selected = listOf(ada, bob))

        env.presenter.onAction(ContactsAction.DeleteSelectionRequested)

        assertEquals(listOf(listOf(ada, bob)), env.commands.deletes)
        assertEquals(1, env.commands.clearSelectionCount)
        val undo = env.effects.filterIsInstance<ContactsEffect.ShowUndoMessage>().single()
        assertEquals("Deleted 2 contacts", undo.message)

        env.presenter.onUndoDelete()
        assertEquals(listOf(listOf(ada, bob)), env.commands.restores)
    }

    @Test
    fun detailDeleteClearsSelectionOnlyWhenDeletedContactWasSelected() =
        runPresenterTest { env ->
            val ada = env.contact("ada@example.com")
            env.publishUsers(ada)

            env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))
            env.presenter.deleteDetailContact()

            assertNull(env.presenter.hostState.value.detailUser)
            assertEquals(listOf(listOf(ada)), env.commands.deletes)
            assertEquals(0, env.commands.clearSelectionCount)
            assertEquals(
                "Deleted 1 contact",
                env.effects.filterIsInstance<ContactsEffect.ShowUndoMessage>().last().message
            )

            env.publishUsers(ada, selected = listOf(ada))
            env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))
            env.presenter.deleteDetailContact()

            assertEquals(1, env.commands.clearSelectionCount)
        }

    @Test
    fun addEditAndDuplicateEditorRouting() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))

        env.presenter.onAction(ContactsAction.AddContactRequested)
        assertEquals(ContactsEditorTarget.Add, env.presenter.hostState.value.editor)
        env.presenter.submitEditor(env.contact("new@example.com"))
        assertEquals(listOf(env.contact("new@example.com")), env.commands.editorAdds)

        env.source.editorOperationState.value =
            ContactEditorOperationState.Saved(ContactEditorOperation.ADD, "new@example.com")
        assertNull(env.presenter.hostState.value.editor)
        assertTrue(env.commands.resetEditorCount >= 1)

        env.presenter.onAction(ContactsAction.EditSelectedRequested)
        assertTrue(env.presenter.hostState.value.editor is ContactsEditorTarget.Update)
        env.presenter.submitEditor(ada.copy(username = "Ada Lovelace"))
        assertEquals(ada to ada.copy(username = "Ada Lovelace"), env.commands.editorUpdates.single())

        env.presenter.onAction(ContactsAction.DuplicateSelectedRequested)
        assertTrue(env.presenter.hostState.value.editor is ContactsEditorTarget.Copy)
        env.presenter.submitEditor(env.contact("copy@example.com"))
        assertEquals(
            listOf(env.contact("new@example.com"), env.contact("copy@example.com")),
            env.commands.editorAdds
        )
    }

    @Test
    fun copyEmailUsesClipboardSettingsAndShowsMessage() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada)
        env.source.settings.value = AppSettings(clipboardAutoClearSeconds = 15)

        env.presenter.onAction(ContactsAction.CopyRequested("ada@example.com"))

        assertEquals(EmailCopyCall(text = "ada@example.com", clearAfterSeconds = 15), env.host.copies.single())
        assertTrue(
            env.effects.any {
                it is ContactsEffect.ShowMessage && it.message == "Contact email copied"
            }
        )
    }

    @Test
    fun userEventsRefreshAndShowLegacyMessages() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")

        env.source.userEvents.tryEmit(UserEvent.Saved(ada))
        env.source.userEvents.tryEmit(UserEvent.AlreadyExists("ada@example.com"))
        env.source.userEvents.tryEmit(UserEvent.Deleted("ada@example.com"))

        val messages = env.effects.filterIsInstance<ContactsEffect.ShowMessage>().map { it.message }
        assertTrue(messages.contains("Contact saved"))
        assertTrue(messages.contains("A contact with this email already exists"))
        assertTrue(messages.contains("Deleted contact 'ada@example.com'"))
        assertEquals(3, env.commands.refreshCount)
    }

    @Test
    fun passwordChangeFlowClosesDialogAndHandlesErrors() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.ChangePasswordRequested)
        assertTrue(env.presenter.hostState.value.changePasswordVisible)

        env.source.fieldEvents.tryEmit(FieldEvent.Error(IllegalStateException("bad password")))
        assertTrue(
            env.effects.any {
                it is ContactsEffect.ShowMessage && it.message == "bad password"
            }
        )

        env.source.fieldEvents.tryEmit(FieldEvent.PasswordChanged)

        assertFalse(env.presenter.hostState.value.changePasswordVisible)
        assertTrue(
            env.effects.any {
                it is ContactsEffect.Navigate &&
                    it.target == ContactsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE
            }
        )

        env.presenter.submitChangePassword("old", "new", "new")
        assertEquals(Triple("old", "new", "new"), env.host.passwordChanges.single())
    }

    @Test
    fun sendFlowCachesSelectionAndNavigatesByProbe() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))

        env.source.fieldsCached = true
        env.presenter.onAction(ContactsAction.SendFlowPrimaryClicked)

        assertEquals(listOf(listOf(ada)), env.commands.caches)
        assertTrue(
            env.effects.any {
                it is ContactsEffect.Navigate && it.target == ContactsNavigationTarget.FIELD_REVIEW
            }
        )
    }

    @Test
    fun requestReviewNavigatesWithPersistedRequestId() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))
        env.source.draftFieldsCached = true

        env.presenter.onAction(ContactsAction.SendFlowPrimaryClicked)

        assertEquals(listOf(listOf(ada)), env.commands.outgoingCalls)
        assertTrue(
            env.effects.any {
                it is ContactsEffect.NavigateToRequestReview && it.requestId == "request-1"
            }
        )
    }

    @Test
    fun requestReviewShowsMessageWhenDraftCannotPersist() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))
        env.source.draftFieldsCached = true
        env.commands.outgoingRequestId = null

        env.presenter.onAction(ContactsAction.SendFlowPrimaryClicked)

        assertTrue(
            env.effects.any {
                it is ContactsEffect.ShowMessage &&
                    it.message == "Unable to persist the request review draft"
            }
        )
    }

    @Test
    fun detailFlowUsesSingleContactHandoff() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))
        env.source.fieldsCached = true

        env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))
        env.presenter.detailFlowPrimaryClicked()

        assertNull(env.presenter.hostState.value.detailUser)
        assertEquals(listOf(listOf(ada)), env.commands.caches)
        assertTrue(
            env.effects.any {
                it is ContactsEffect.Navigate && it.target == ContactsNavigationTarget.FIELD_REVIEW
            }
        )
    }

    @Test
    fun editDetailResetsOperationStateAndChangeTagRoutes() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com", tag = workTag())
        env.publishUsers(ada)

        env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))
        env.presenter.editDetailContact()

        assertNull(env.presenter.hostState.value.detailUser)
        assertTrue(env.presenter.hostState.value.editor is ContactsEditorTarget.Update)
        assertTrue(env.commands.resetEditorCount >= 1)

        env.presenter.dismissEditor()
        env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))
        env.presenter.changeDetailTag()
        env.presenter.submitTag(workTag())

        assertEquals(ada to workTag(), env.commands.tagUpdates.single())
        assertNull(env.presenter.hostState.value.tagEditorUser)
    }

    @Test
    fun duplicateDetailOpensCopyEditor() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada)
        env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))

        env.presenter.duplicateDetailContact()

        assertNull(env.presenter.hostState.value.detailUser)
        assertTrue(env.presenter.hostState.value.editor is ContactsEditorTarget.Copy)
        assertEquals(
            ada,
            (env.presenter.hostState.value.editor as ContactsEditorTarget.Copy).source
        )
    }

    @Test
    fun screenStoppedPersistsSelectionAndResetsTransientUi() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com", tag = workTag())
        env.publishUsers(ada, selected = listOf(ada))
        env.presenter.onAction(ContactsAction.QueryChanged("ada"))
        env.presenter.onAction(ContactsAction.TagFilterChanged("Work"))
        env.presenter.changeDetailTag()

        env.presenter.onScreenStopped()

        assertEquals(1, env.commands.persistCount)
        assertEquals("", env.presenter.state.value.query)
        assertEquals(CONTACTS_FILTER_ALL, env.presenter.state.value.activeFilter)
        assertNull(env.presenter.hostState.value.tagEditorUser)
        assertEquals("", env.commands.searches.last())
    }

    @Test
    fun sectionAndOverflowActionsEmitNavigation() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.SettingsRequested)
        env.presenter.onAction(ContactsAction.SectionSelected(ContactsSectionTab.FIELDS))
        env.presenter.onAction(ContactsAction.SectionSelected(ContactsSectionTab.CONNECT))
        env.presenter.onAction(ContactsAction.SectionSelected(ContactsSectionTab.CONTACTS))
        env.presenter.onAction(ContactsAction.SectionSelected(ContactsSectionTab.REQUESTS))

        val targets = env.effects.filterIsInstance<ContactsEffect.Navigate>().map { it.target }
        assertEquals(
            listOf(
                ContactsNavigationTarget.SETTINGS,
                ContactsNavigationTarget.FIELDS_SECTION,
                ContactsNavigationTarget.CONNECTORS,
                ContactsNavigationTarget.REQUESTS_SECTION
            ),
            targets
        )
    }

    @Test
    fun logoutClearsFieldSelectionAndEmitsLogout() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.LogoutRequested)

        assertEquals(1, env.commands.clearFieldSelectionCount)
        assertTrue(env.effects.contains(ContactsEffect.Logout))
    }

    @Test
    fun editorFailureIsExposedToHostState() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.AddContactRequested)
        env.source.editorOperationState.value = ContactEditorOperationState.Saving(
            ContactEditorOperation.ADD,
            "new@example.com"
        )
        assertTrue(env.presenter.hostState.value.editorSaving)

        env.source.editorOperationState.value = ContactEditorOperationState.Failed(
            ContactEditorOperation.ADD,
            "new@example.com",
            "Already exists"
        )
        assertEquals("Already exists", env.presenter.hostState.value.editorError)
        assertFalse(env.presenter.hostState.value.editorSaving)
    }

    @Test
    fun sortMenuToggleAndHostStopKeepSortSelection() = runPresenterTest { env ->
        env.presenter.onAction(ContactsAction.SortMenuToggled)
        assertTrue(env.presenter.state.value.sort.expanded)

        env.presenter.onScreenStopped()

        assertTrue(env.presenter.state.value.sort.expanded)
        assertEquals(ContactSortByParameter.NAME.label, env.presenter.state.value.sort.selectedLabel)
    }
}
