package com.shary.app.ui.screens.user.variants.harness

import com.shary.app.ui.screens.user.contract.CONTACTS_FILTER_ALL
import com.shary.app.ui.screens.user.contract.ContactRowUi
import com.shary.app.ui.screens.user.contract.ContactTagUi
import com.shary.app.ui.screens.user.contract.ContactsSendCtaUi
import com.shary.app.ui.screens.user.contract.ContactsSendDestination
import com.shary.app.ui.screens.user.contract.ContactsSortOptionUi
import com.shary.app.ui.screens.user.contract.ContactsSortUi
import com.shary.app.ui.screens.user.contract.ContactsUiState

/** One named [ContactsUiState] fixture used by the screenshot and semantics tests. */
internal data class ContactsVariantStateFixture(
    val id: String,
    val description: String,
    val state: ContactsUiState
)

/**
 * Deterministic Contacts fixtures for the JVM variant harness.
 *
 * Values are fixed: names, emails, tags, filters, and the send CTA never depend
 * on the wall clock, locale, or the production presenter. Tag names are chosen
 * so the filter chips can be reached by text in all four variants, and
 * [FILTER_ONLY] intentionally never appears as a row tag so a single text
 * matcher can click the chip unambiguously.
 *
 * Selection states are separate fixtures instead of being folded into
 * `populated`, so the populated screenshot shows the dock-free "Add contact"
 * shelf while `single-selected` and `multi-selected` cover the command dock.
 */
internal object ContactsFixtures {

    const val TAG_PERSONAL = "Personal"
    const val TAG_WORK = "Work"
    const val TAG_FAMILY = "Family"
    const val TAG_RESEARCH = "Research"

    /**
     * Filter value that appears in the filter row but never as a row tag, so a
     * text matcher can click the chip unambiguously in every variant.
     *
     * It is placed second in [filters] because every variant renders the chip
     * row as a `LazyRow`; a last-position chip is never composed off-screen.
     */
    const val FILTER_ONLY = "Archive"

    const val FIRST_ROW_KEY = "ada@example.com"
    const val SECOND_ROW_KEY = "grace@example.com"

    /** Mirrors the presenter CTA when a request draft is in review. */
    const val SEND_LABEL = "Review & send"
    const val SEND_CONTENT_DESCRIPTION = "Review selected request and contacts"

    const val SORT_TRIGGER_LABEL = "Name"

    private const val PERSONAL_COLOR = 0xFF6D5BD0L
    private const val WORK_COLOR = 0xFF1F8A70L
    private const val FAMILY_COLOR = 0xFFB4552DL
    private const val RESEARCH_COLOR = 0xFF2F5F8AL

    private val filters = listOf(
        CONTACTS_FILTER_ALL,
        FILTER_ONLY,
        TAG_FAMILY,
        TAG_PERSONAL,
        TAG_RESEARCH,
        TAG_WORK
    )

    private val sort = ContactsSortUi(
        selectedLabel = SORT_TRIGGER_LABEL,
        expanded = false,
        options = listOf(
            ContactsSortOptionUi(
                parameterName = "NAME",
                label = "Name",
                ascending = true,
                isSelected = true
            ),
            ContactsSortOptionUi(
                parameterName = "TAG",
                label = "Tag",
                ascending = true,
                isSelected = false
            ),
            ContactsSortOptionUi(
                parameterName = "RECENT",
                label = "Recent",
                ascending = false,
                isSelected = false
            )
        )
    )

    private val sendCta = ContactsSendCtaUi(
        label = SEND_LABEL,
        contentDescription = SEND_CONTENT_DESCRIPTION,
        destination = ContactsSendDestination.REQUEST_REVIEW
    )

    private fun row(
        name: String,
        email: String,
        tag: String,
        colorArgb: Long,
        isSelected: Boolean = false
    ) = ContactRowUi(
        key = email,
        name = name,
        email = email,
        tag = ContactTagUi(name = tag, colorArgb = colorArgb.toInt()),
        isSelected = isSelected
    )

    /** Six representative recipients spread over four tags. */
    private fun populatedRows(
        selectedKeys: Set<String> = emptySet()
    ): List<ContactRowUi> = listOf(
        row(
            name = "Ada Lovelace",
            email = FIRST_ROW_KEY,
            tag = TAG_PERSONAL,
            colorArgb = PERSONAL_COLOR,
            isSelected = FIRST_ROW_KEY in selectedKeys
        ),
        row(
            name = "Grace Hopper",
            email = SECOND_ROW_KEY,
            tag = TAG_WORK,
            colorArgb = WORK_COLOR,
            isSelected = SECOND_ROW_KEY in selectedKeys
        ),
        row(
            name = "Alan Turing",
            email = "alan@example.com",
            tag = TAG_RESEARCH,
            colorArgb = RESEARCH_COLOR
        ),
        row(
            name = "Katherine Johnson",
            email = "katherine@example.com",
            tag = TAG_FAMILY,
            colorArgb = FAMILY_COLOR
        ),
        row(
            name = "Barbara Liskov",
            email = "barbara@example.com",
            tag = TAG_WORK,
            colorArgb = WORK_COLOR
        ),
        row(
            name = "Edsger Dijkstra",
            email = "edsger@example.com",
            tag = TAG_RESEARCH,
            colorArgb = RESEARCH_COLOR
        )
    )

    val populated = ContactsVariantStateFixture(
        id = "populated",
        description = "Six contacts across four tags, nothing selected",
        state = ContactsUiState(
            rows = populatedRows(),
            totalCount = 6,
            visibleCount = 6,
            filters = filters,
            activeFilter = CONTACTS_FILTER_ALL,
            sort = sort
        )
    )

    val empty = ContactsVariantStateFixture(
        id = "empty",
        description = "No contacts stored yet",
        state = ContactsUiState(
            rows = emptyList(),
            totalCount = 0,
            visibleCount = 0,
            filters = listOf(CONTACTS_FILTER_ALL),
            activeFilter = CONTACTS_FILTER_ALL,
            sort = sort
        )
    )

    val loading = ContactsVariantStateFixture(
        id = "loading",
        description = "Skeleton before the first contact batch resolves",
        state = ContactsUiState(
            rows = emptyList(),
            totalCount = 0,
            visibleCount = 0,
            filters = listOf(CONTACTS_FILTER_ALL),
            activeFilter = CONTACTS_FILTER_ALL,
            sort = sort,
            loading = true
        )
    )

    val searching = ContactsVariantStateFixture(
        id = "searching",
        description = "Active query with two matching contacts",
        state = ContactsUiState(
            rows = populatedRows().take(2),
            totalCount = 6,
            visibleCount = 2,
            filters = filters,
            activeFilter = CONTACTS_FILTER_ALL,
            query = "example.com",
            sort = sort
        )
    )

    val filtered = ContactsVariantStateFixture(
        id = "filtered",
        description = "Active Work tag filter with two matching contacts",
        state = ContactsUiState(
            rows = populatedRows().filter { it.tag?.name == TAG_WORK },
            totalCount = 6,
            visibleCount = 2,
            filters = filters,
            activeFilter = TAG_WORK,
            sort = sort
        )
    )

    val singleSelected = ContactsVariantStateFixture(
        id = "single-selected",
        description = "One contact selected with the request-review CTA",
        state = ContactsUiState(
            rows = populatedRows(selectedKeys = setOf(FIRST_ROW_KEY)),
            totalCount = 6,
            visibleCount = 6,
            selectedCount = 1,
            singleSelectedKey = FIRST_ROW_KEY,
            filters = filters,
            activeFilter = CONTACTS_FILTER_ALL,
            sort = sort,
            sendCta = sendCta
        )
    )

    val multiSelected = ContactsVariantStateFixture(
        id = "multi-selected",
        description = "Two contacts selected, no single-selection secondary actions",
        state = ContactsUiState(
            rows = populatedRows(selectedKeys = setOf(FIRST_ROW_KEY, SECOND_ROW_KEY)),
            totalCount = 6,
            visibleCount = 6,
            selectedCount = 2,
            singleSelectedKey = null,
            filters = filters,
            activeFilter = CONTACTS_FILTER_ALL,
            sort = sort,
            sendCta = sendCta
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<ContactsVariantStateFixture> = listOf(
        populated,
        empty,
        loading,
        searching,
        filtered,
        singleSelected,
        multiSelected
    )
}
