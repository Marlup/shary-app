package com.shary.app.ui.screens.field.presentation

import com.shary.app.application.session.SessionDataState
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.field.contract.FIELDS_FILTER_ALL
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsSendDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldsPresenterStateTest {
    @Test
    fun projectsRowsCountsFiltersAndLayout() = runPresenterTest { env ->
        val work = workTag()
        val plain = env.field("api_key", value = "abc", tag = work, alias = "API")
        val secret = env.field("passport", value = "top secret", tag = work, sensitive = true)
        env.source.settings.value = AppSettings(
            compactListMode = true,
            copyLongPressMillis = 420
        )
        env.source.sessionDataState.value = SessionDataState(
            started = true,
            fieldsComplete = true
        )
        env.publishFields(plain, secret, selected = listOf(plain))

        val state = env.presenter.state.value

        assertEquals(2, state.rows.size)
        assertEquals(2, state.totalCount)
        assertEquals(2, state.visibleCount)
        assertEquals(1, state.selectedCount)
        assertEquals(listOf(FIELDS_FILTER_ALL, "Work"), state.filters)
        assertEquals(2, state.filterCounts[FIELDS_FILTER_ALL])
        assertEquals(2, state.filterCounts["Work"])
        assertTrue(state.rows.all { it.dateAddedEpochMs > 0L })
        assertTrue(state.rows[0].isSelected)
        assertEquals("API", state.rows[0].alias)
        assertEquals("Work", state.rows[0].tag.name)
        assertTrue(state.rows[1].isSensitive)
        assertEquals("*****", state.rows[1].valueDisplay)
        assertEquals("*****", state.rows[1].alias)
        assertEquals(420L, state.layout.copyLongPressMillis)
        assertTrue(state.layout.compactList)
        assertTrue(state.cloud.ready)
        assertEquals("Ready", state.cloud.statusLabel)
        assertEquals("Select Contacts", state.sendCta?.label)
        assertEquals(FieldsSendDestination.CONTACTS, state.sendCta?.destination)
    }

    @Test
    fun distinguishesSkeletonFromPartialBanner() = runPresenterTest { env ->
        env.source.sessionDataState.value = SessionDataState(
            started = true,
            fieldsComplete = false
        )
        assertTrue(env.presenter.state.value.load.showSkeleton)
        assertFalse(env.presenter.state.value.load.showPartialBanner)

        val field = env.field("one")
        env.publishFields(field)

        assertTrue(env.presenter.state.value.load.showPartialBanner)
        assertFalse(env.presenter.state.value.load.showSkeleton)
    }

    @Test
    fun hidesSkeletonWhenSearchHasNoMatches() = runPresenterTest { env ->
        env.source.sessionDataState.value = SessionDataState(
            started = true,
            fieldsComplete = false
        )
        assertTrue(env.presenter.state.value.load.showSkeleton)

        env.presenter.onAction(FieldsAction.QueryChanged("zzz"))

        assertTrue(env.presenter.state.value.isFiltering)
        assertFalse(env.presenter.state.value.load.showSkeleton)
    }

    @Test
    fun resetsFilterWhenItsTagDisappears() = runPresenterTest { env ->
        env.publishFields(env.field("a", tag = workTag()))
        env.presenter.onAction(FieldsAction.TagFilterChanged("Work"))
        assertEquals("Work", env.presenter.state.value.activeFilter)

        env.publishFields(env.field("b"))

        assertEquals(FIELDS_FILTER_ALL, env.presenter.state.value.activeFilter)
    }

    @Test
    fun sendCtaFollowsCachedUserRefresh() = runPresenterTest { env ->
        val field = env.field("a")
        env.publishFields(field, selected = listOf(field))
        assertEquals("Select Contacts", env.presenter.state.value.sendCta?.label)

        env.source.cachedUser = true
        env.presenter.refreshCachedUsers()

        assertEquals("Review & send", env.presenter.state.value.sendCta?.label)
        assertEquals(
            FieldsSendDestination.FIELD_REVIEW,
            env.presenter.state.value.sendCta?.destination
        )
    }

    @Test
    fun opensStatsWithTotalsAndTagCounts() = runPresenterTest { env ->
        val work = workTag()
        val one = env.field("one", tag = work)
        val two = env.field("two", tag = work)
        env.publishFields(one, two)
        env.presenter.onAction(FieldsAction.QueryChanged("one"))
        env.source.filteredFields.value = listOf(one)

        env.presenter.onAction(FieldsAction.StatsRequested)

        val stats = env.presenter.hostState.value.stats
        assertNotNull(stats)
        assertEquals(2, stats!!.total)
        assertEquals(1, stats.visible)
        assertTrue(stats.showVisible)
        assertEquals(listOf("Work" to 2), stats.tagCounts.map { it.tagName to it.count })

        env.presenter.dismissStats()
        assertNull(env.presenter.hostState.value.stats)
    }

    @Test
    fun projectsDetailAndEditorFromHostCalls() = runPresenterTest { env ->
        val field = env.field("api", value = "abc")
        env.publishFields(field)

        env.presenter.onAction(FieldsAction.CardTapped("api"))
        assertEquals("api", env.presenter.hostState.value.detailField?.key)
        assertNull(env.presenter.hostState.value.editor)

        env.presenter.duplicateDetailField()
        assertTrue(env.presenter.hostState.value.editor is FieldsEditorTarget.Copy)
        assertEquals("api", env.presenter.hostState.value.detailField?.key)

        env.presenter.dismissDetail()
        assertNull(env.presenter.hostState.value.detailField)
    }
}
