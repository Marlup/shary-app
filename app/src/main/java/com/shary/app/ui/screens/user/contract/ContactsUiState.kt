package com.shary.app.ui.screens.user.contract

/**
 * Variant-facing state for the Contacts screen.
 *
 * This contract is intentionally free of Android, Compose, Hilt, ViewModel, and
 * domain-model types so Ledger/Canvas/Console layouts can render it without
 * reaching into business state. Domain values stay in the presenter; layouts
 * receive display-ready projections only.
 */
data class ContactsUiState(
    val rows: List<ContactRowUi> = emptyList(),
    val totalCount: Int = 0,
    val visibleCount: Int = 0,
    val selectedCount: Int = 0,
    val singleSelectedKey: String? = null,
    val filters: List<String> = listOf(CONTACTS_FILTER_ALL),
    val activeFilter: String = CONTACTS_FILTER_ALL,
    val query: String = "",
    val sort: ContactsSortUi = ContactsSortUi(),
    val loading: Boolean = false,
    val sendCta: ContactsSendCtaUi? = null,
    val layout: ContactsLayoutUi = ContactsLayoutUi()
) {
    val hasSelection: Boolean get() = selectedCount > 0
    val hasSingleSelection: Boolean get() = singleSelectedKey != null
    val isFiltering: Boolean get() = query.isNotBlank() || activeFilter != CONTACTS_FILTER_ALL
}

const val CONTACTS_FILTER_ALL = "All"

/** One list row. [key] is the stable identity used for selection and actions. */
data class ContactRowUi(
    val key: String,
    val name: String,
    val email: String,
    val tag: ContactTagUi? = null,
    val isSelected: Boolean = false
)

/**
 * Display-ready contact group. Variants never see the domain
 * [com.shary.app.core.domain.types.enums.Tag]. A null row tag means "no group".
 */
data class ContactTagUi(
    val name: String,
    val colorArgb: Int? = null
)

data class ContactsSortUi(
    val selectedLabel: String = "",
    val expanded: Boolean = false,
    val options: List<ContactsSortOptionUi> = emptyList()
)

data class ContactsSortOptionUi(
    val parameterName: String,
    val label: String,
    val ascending: Boolean,
    val isSelected: Boolean
)

data class ContactsSendCtaUi(
    val label: String,
    val contentDescription: String,
    val destination: ContactsSendDestination
)

enum class ContactsSendDestination {
    FIELDS,
    FIELD_REVIEW,
    REQUEST_REVIEW
}

data class ContactsLayoutUi(
    val compactList: Boolean = false,
    val copyLongPressMillis: Long = 600L
)

/** Section tabs a Contacts layout can request. Contacts itself is implicitly current. */
enum class ContactsSectionTab {
    FIELDS,
    CONNECT,
    CONTACTS,
    REQUESTS
}
