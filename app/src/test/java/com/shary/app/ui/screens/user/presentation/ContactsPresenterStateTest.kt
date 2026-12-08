package com.shary.app.ui.screens.user.presentation

import com.shary.app.core.domain.types.enums.ContactSortByParameter
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactsPresenterStateTest {
    @Test
    fun projectsRowsCountsFiltersSelectionAndLayout() = runPresenterTest { env ->
        val work = workTag()
        val ada = env.contact("ada@example.com", username = "Ada", tag = work)
        val bob = env.contact("bob@example.com", username = "Bob", tag = work)
        env.source.settings.value = AppSettings(
            compactListMode = true,
            copyLongPressMillis = 420
        )
        env.publishUsers(ada, bob, selected = listOf(ada))

        val state = env.presenter.state.value

        assertEquals(2, state.rows.size)
        assertEquals(2, state.totalCount)
        assertEquals(2, state.visibleCount)
        assertEquals(1, state.selectedCount)
        assertEquals("ada@example.com", state.singleSelectedKey)
        assertEquals(listOf(CONTACTS_FILTER_ALL, "Work"), state.filters)
        assertEquals("Ada", state.rows[0].name)
        assertEquals("ada@example.com", state.rows[0].email)
        assertEquals("Work", state.rows[0].tag?.name)
        assertTrue(state.rows[0].isSelected)
        assertFalse(state.rows[1].isSelected)
        assertEquals("Name", state.sort.selectedLabel)
        assertTrue(state.sort.options.all { it.ascending })
        assertTrue(state.sort.options.single { it.isSelected }.parameterName == "NAME")
        assertEquals(420L, state.layout.copyLongPressMillis)
        assertTrue(state.layout.compactList)
        assertEquals("Select Fields", state.sendCta?.label)
        assertEquals(ContactsSendDestination.FIELDS, state.sendCta?.destination)
    }

    @Test
    fun hidesChipForUnknownTagButKeepsUnknownFilter() = runPresenterTest { env ->
        env.publishUsers(env.contact("ada@example.com"))

        val state = env.presenter.state.value

        assertNull(state.rows.single().tag)
        assertEquals(listOf(CONTACTS_FILTER_ALL, "Unknown"), state.filters)
    }

    @Test
    fun tagFilterNarrowsRowsAndResetsWhenTagDisappears() = runPresenterTest { env ->
        env.publishUsers(
            env.contact("ada@example.com", tag = workTag()),
            env.contact("bob@example.com")
        )
        env.presenter.onAction(ContactsAction.TagFilterChanged("Work"))

        assertEquals("Work", env.presenter.state.value.activeFilter)
        assertEquals(listOf("ada@example.com"), env.presenter.state.value.rows.map { it.key })

        env.publishUsers(env.contact("bob@example.com"))

        assertEquals(CONTACTS_FILTER_ALL, env.presenter.state.value.activeFilter)
        assertEquals(1, env.presenter.state.value.totalCount)
    }

    @Test
    fun sendCtaFollowsCacheProbes() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com")
        env.publishUsers(ada, selected = listOf(ada))
        assertEquals("Select Fields", env.presenter.state.value.sendCta?.label)

        env.source.fieldsCached = true
        env.presenter.refreshSendProbes()

        assertEquals("Review & send", env.presenter.state.value.sendCta?.label)
        assertEquals(
            ContactsSendDestination.FIELD_REVIEW,
            env.presenter.state.value.sendCta?.destination
        )

        env.source.draftFieldsCached = true
        env.presenter.refreshSendProbes()

        assertEquals("Review & send", env.presenter.state.value.sendCta?.label)
        assertEquals(
            ContactsSendDestination.REQUEST_REVIEW,
            env.presenter.state.value.sendCta?.destination
        )
    }

    @Test
    fun firstSortSelectionAscendsAndReselectToggles() = runPresenterTest { env ->
        env.publishUsers(env.contact("ada@example.com"))

        env.presenter.onAction(ContactsAction.SortOptionSelected("TAG"))

        assertEquals(listOf(ContactSortByParameter.TAG to true), env.commands.sorts)
        assertFalse(env.presenter.state.value.sort.expanded)

        env.source.sortByParameter.value = ContactSortByParameter.TAG
        env.presenter.onAction(ContactsAction.SortOptionSelected("TAG"))

        assertEquals(ContactSortByParameter.TAG to false, env.commands.sorts.last())
    }

    @Test
    fun projectsDetailAndTagEditorFromHostCalls() = runPresenterTest { env ->
        val ada = env.contact("ada@example.com", tag = workTag())
        env.publishUsers(ada, selected = listOf(ada))

        env.presenter.onAction(ContactsAction.CardTapped("ada@example.com"))

        assertEquals("ada@example.com", env.presenter.hostState.value.detailUser?.email)
        assertEquals("Select Fields", env.presenter.hostState.value.detailFlowCta?.label)

        env.presenter.changeDetailTag()

        assertNull(env.presenter.hostState.value.detailUser)
        assertEquals("ada@example.com", env.presenter.hostState.value.tagEditorUser?.email)

        env.presenter.dismissTagEditor()
        assertNull(env.presenter.hostState.value.tagEditorUser)
    }

    @Test
    fun exposesLoadingForEmptyState() = runPresenterTest { env ->
        env.source.isLoading.value = true

        assertTrue(env.presenter.state.value.loading)
        assertTrue(env.presenter.state.value.rows.isEmpty())
    }
}
