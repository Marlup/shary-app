package com.shary.app.ui.screens.field.presentation

import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.types.enums.SearchFieldBy
import com.shary.app.core.domain.types.enums.SortByParameter
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsEffect
import com.shary.app.ui.screens.field.contract.FieldsNavigationTarget
import com.shary.app.ui.screens.field.contract.FieldsSectionTab
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldsPresenterActionTest {
    @Test
    fun queryAndTagFilterUpdateStateAndViewModel() = runPresenterTest { env ->
        env.publishFields(env.field("api", tag = workTag()))
        env.presenter.onAction(FieldsAction.QueryChanged("api"))
        assertEquals("api", env.presenter.state.value.query)
        assertEquals("api" to SearchFieldBy.KEY, env.commands.searches.last())

        env.presenter.onAction(FieldsAction.TagFilterChanged("Work"))
        assertEquals("Work", env.presenter.state.value.activeFilter)
    }

    @Test
    fun sortSelectionTogglesCurrentDirectionAndClosesMenu() = runPresenterTest { env ->
        env.presenter.onAction(FieldsAction.SortMenuToggled)
        assertTrue(env.presenter.state.value.sort.expanded)

        env.presenter.onAction(FieldsAction.SortOptionSelected("KEY"))

        assertEquals(listOf(SortByParameter.KEY to true), env.commands.sorts)
        assertFalse(env.presenter.state.value.sort.expanded)

        env.presenter.onAction(FieldsAction.SortOptionSelected("TAG"))
        assertEquals(SortByParameter.TAG to false, env.commands.sorts.last())
    }

    @Test
    fun selectionActionsRouteToViewModel() = runPresenterTest { env ->
        val field = env.field("api")
        env.publishFields(field)

        env.presenter.onAction(FieldsAction.SelectionToggled("api"))
        assertEquals(listOf(field), env.commands.toggles)

        env.presenter.onAction(FieldsAction.SelectionCleared)
        assertEquals(1, env.commands.clearSelectionCount)
    }

    @Test
    fun sensitiveCardTapRequiresAuthentication() = runPresenterTest { env ->
        val secret = env.field("secret", sensitive = true)
        env.publishFields(secret)
        env.host.sensitiveAuthSucceeds = false

        env.presenter.onAction(FieldsAction.CardTapped("secret"))

        assertNull(env.presenter.hostState.value.detailField)
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage && it.message == "auth unavailable"
            }
        )

        env.host.sensitiveAuthSucceeds = true
        env.presenter.onAction(FieldsAction.CardTapped("secret"))

        assertEquals("secret", env.presenter.hostState.value.detailField?.key)
    }

    @Test
    fun copyUsesClipboardSettingsAndSensitivity() = runPresenterTest { env ->
        val field = env.field("api", value = "abc")
        env.publishFields(field)
        env.source.settings.value = AppSettings(clipboardAutoClearSeconds = 30)

        env.presenter.onAction(FieldsAction.CopyRequested("api"))

        assertEquals(
            ClipboardCall(text = "abc", sensitive = false, clearAfterSeconds = 30),
            env.host.copies.single()
        )
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage && it.message == "Value copied to clipboard"
            }
        )
    }

    @Test
    fun updateEditorPreservesOriginalDateAdded() = runPresenterTest { env ->
        val originalDate = Instant.parse("2025-05-05T00:00:00Z")
        val original = env.field("api", value = "old", dateAdded = originalDate)
        env.publishFields(original)

        env.presenter.onAction(FieldsAction.CardTapped("api"))
        env.presenter.editDetailField()
        assertTrue(env.presenter.hostState.value.editor is FieldsEditorTarget.Update)

        env.presenter.submitEditor(original.copy(value = "new", dateAdded = Instant.EPOCH))

        val (target, submitted) = env.commands.editorUpdates.single()
        assertEquals(original, target)
        assertEquals("new", submitted.value)
        assertEquals(originalDate, submitted.dateAdded)
    }

    @Test
    fun addFlowClosesEditorAndShowsSpecificMessage() = runPresenterTest { env ->
        val field = env.field("api")
        env.presenter.onAction(FieldsAction.AddFieldRequested)
        env.presenter.submitEditor(field)

        assertEquals(listOf(field), env.commands.editorAdds)

        env.source.events.tryEmit(FieldEvent.Saved(field))

        assertNull(env.presenter.hostState.value.editor)
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage && it.message == "Field 'api' added"
            }
        )
    }

    @Test
    fun alreadyExistsKeepsEditorOpenForInlineFeedback() = runPresenterTest { env ->
        val field = env.field("api")
        env.presenter.onAction(FieldsAction.AddFieldRequested)
        env.presenter.submitEditor(field)

        env.source.events.tryEmit(FieldEvent.AlreadyExists("api"))

        assertTrue(env.presenter.hostState.value.editor is FieldsEditorTarget.Add)
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage && it.message == "Field 'api' already exists"
            }
        )
    }

    @Test
    fun deleteSelectionShowsUndoAndRestoresSnapshot() = runPresenterTest { env ->
        val field = env.field("api")
        env.publishFields(field, selected = listOf(field))

        env.presenter.onAction(FieldsAction.DeleteSelectionRequested)

        assertEquals(listOf(field), env.commands.deletes.single())
        assertEquals(1, env.commands.clearSelectionCount)
        val undo = env.effects.filterIsInstance<FieldsEffect.ShowUndoMessage>().single()
        assertEquals("Deleted 1 fields", undo.message)

        env.presenter.onUndoDelete()

        assertEquals(listOf(field), env.commands.restores.single())
    }

    @Test
    fun detailDeleteClosesDetailAndUsesSingularMessage() = runPresenterTest { env ->
        val field = env.field("api")
        env.publishFields(field)
        env.presenter.onAction(FieldsAction.CardTapped("api"))

        env.presenter.deleteDetailField()

        assertNull(env.presenter.hostState.value.detailField)
        assertEquals(listOf(field), env.commands.deletes.single())
        val undo = env.effects.filterIsInstance<FieldsEffect.ShowUndoMessage>().single()
        assertEquals("Deleted 1 field", undo.message)
    }

    @Test
    fun cloudInboxHonoursWifiAndBiometricGates() = runPresenterTest { env ->
        env.source.settings.value = AppSettings(wifiOnlyCloudSync = true)
        env.host.onWifi = false

        env.presenter.onAction(FieldsAction.CloudInboxRequested)

        assertTrue(env.commands.cloudLoads.isEmpty())
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage &&
                    it.message.startsWith("Wi-Fi only sync is enabled")
            }
        )

        env.host.onWifi = true
        env.source.settings.value = AppSettings(requireBiometricForCloudInbox = true)
        env.presenter.onAction(FieldsAction.CloudInboxRequested)

        assertEquals(listOf("owner@example.com"), env.commands.cloudLoads)
        assertEquals(1, env.host.cloudAuthCalls)
        assertTrue(env.presenter.hostState.value.cloudInboxVisible)
    }

    @Test
    fun cloudInboxRejectsMissingOwnerWithoutLoading() = runPresenterTest { env ->
        env.host.ownerEmail = ""

        env.presenter.onAction(FieldsAction.CloudInboxRequested)

        assertTrue(env.commands.cloudLoads.isEmpty())
        assertTrue(
            env.effects.any {
                it is FieldsEffect.ShowMessage && it.message == "User not logged in"
            }
        )
    }

    @Test
    fun passwordChangedClosesDialogAndNavigatesToLogin() = runPresenterTest { env ->
        env.presenter.onAction(FieldsAction.ChangePasswordRequested)
        assertTrue(env.presenter.hostState.value.changePasswordVisible)

        env.source.events.tryEmit(FieldEvent.PasswordChanged)

        assertFalse(env.presenter.hostState.value.changePasswordVisible)
        assertEquals(1, env.commands.clearSelectionCount)
        assertTrue(
            env.effects.any {
                it is FieldsEffect.Navigate &&
                    it.target == FieldsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE
            }
        )
    }

    @Test
    fun sectionAndOverflowActionsEmitNavigation() = runPresenterTest { env ->
        env.presenter.onAction(FieldsAction.SettingsRequested)
        env.presenter.onAction(FieldsAction.SectionSelected(FieldsSectionTab.REQUESTS))
        env.presenter.onAction(FieldsAction.SectionSelected(FieldsSectionTab.FIELDS))

        val targets = env.effects.filterIsInstance<FieldsEffect.Navigate>().map { it.target }
        assertEquals(
            listOf(FieldsNavigationTarget.SETTINGS, FieldsNavigationTarget.REQUESTS_SECTION),
            targets
        )
    }

    @Test
    fun sendFlowSavesSelectionBeforeNavigating() = runPresenterTest { env ->
        val field = env.field("api")
        env.publishFields(field, selected = listOf(field))
        env.source.cachedUser = true
        env.presenter.refreshCachedUsers()

        env.presenter.onAction(FieldsAction.SendFlowPrimaryClicked)

        assertEquals(listOf(field), env.commands.selectionSets.single())
        assertTrue(
            env.effects.any {
                it is FieldsEffect.Navigate &&
                    it.target == FieldsNavigationTarget.SEND_FIELD_REVIEW
            }
        )
    }

    @Test
    fun screenStoppedResetsSearchAndClosesCopyEditorOnly() = runPresenterTest { env ->
        val field = env.field("api")
        env.publishFields(field, selected = listOf(field))
        env.presenter.onAction(FieldsAction.QueryChanged("api"))
        env.presenter.onAction(FieldsAction.CardTapped("api"))
        env.presenter.duplicateDetailField()

        env.presenter.onScreenStopped()

        assertEquals("", env.presenter.state.value.query)
        assertEquals("" to SearchFieldBy.KEY, env.commands.searches.last())
        assertEquals(listOf(field), env.commands.selectionSets.single())
        assertNull(env.presenter.hostState.value.editor)
        assertNull(env.presenter.hostState.value.detailField)

        env.presenter.onAction(FieldsAction.CardTapped("api"))
        env.presenter.editDetailField()
        env.presenter.onScreenStopped()

        assertTrue(env.presenter.hostState.value.editor is FieldsEditorTarget.Update)
    }
}
