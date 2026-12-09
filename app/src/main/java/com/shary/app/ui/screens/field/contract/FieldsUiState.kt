package com.shary.app.ui.screens.field.contract

/**
 * Variant-facing state for the Fields screen.
 *
 * This contract is intentionally free of Android, Compose, Hilt, ViewModel, and
 * domain-model types so Ledger/Canvas/Console layouts can render it without
 * reaching into business state. Domain values stay in the presenter; layouts
 * receive display-ready projections only.
 */
data class FieldsUiState(
    val rows: List<FieldRowUi> = emptyList(),
    val totalCount: Int = 0,
    val visibleCount: Int = 0,
    val selectedCount: Int = 0,
    val filters: List<String> = listOf(FIELDS_FILTER_ALL),
    val filterCounts: Map<String, Int> = emptyMap(),
    val activeFilter: String = FIELDS_FILTER_ALL,
    val query: String = "",
    val sort: FieldsSortUi = FieldsSortUi(),
    val load: FieldsLoadUi = FieldsLoadUi(),
    val cloud: FieldsCloudUi = FieldsCloudUi(),
    val sendCta: FieldsSendCtaUi? = null,
    val showBuildVaultNudge: Boolean = false,
    val layout: FieldsLayoutUi = FieldsLayoutUi()
) {
    val hasSelection: Boolean get() = selectedCount > 0
    val isFiltering: Boolean get() = query.isNotBlank() || activeFilter != FIELDS_FILTER_ALL
}

const val FIELDS_FILTER_ALL = "All"

/** One list row. [key] is the stable identity used for selection and actions. */
data class FieldRowUi(
    val key: String,
    val valueDisplay: String,
    val tag: FieldTagUi,
    val typedValueLabel: String? = null,
    val alias: String? = null,
    val isSensitive: Boolean = false,
    val isSelected: Boolean = false,
    val dateAddedEpochMs: Long = 0L
)

/** Display-ready tag. Variants never see the domain [com.shary.app.core.domain.types.enums.Tag]. */
data class FieldTagUi(
    val name: String,
    val colorArgb: Int? = null
)

data class FieldsSortUi(
    val selectedLabel: String = "",
    val expanded: Boolean = false,
    val options: List<FieldsSortOptionUi> = emptyList()
)

data class FieldsSortOptionUi(
    val parameterName: String,
    val label: String,
    val ascending: Boolean,
    val isSelected: Boolean
)

data class FieldsLoadUi(
    val showPartialBanner: Boolean = false,
    val showSkeleton: Boolean = false
)

data class FieldsCloudUi(
    val ready: Boolean = false,
    val disabledDetail: String = "",
    val accessibilityLabel: String = "Cloud unavailable",
    val statusLabel: String = ""
)

data class FieldsSendCtaUi(
    val label: String,
    val contentDescription: String,
    val destination: FieldsSendDestination
)

enum class FieldsSendDestination {
    CONTACTS,
    FIELD_REVIEW
}

data class FieldsLayoutUi(
    val compactList: Boolean = false,
    val copyLongPressMillis: Long = 600L
)

/** Section tabs a Fields layout can request. Fields itself is implicitly current. */
enum class FieldsSectionTab {
    FIELDS,
    CONNECT,
    CONTACTS,
    REQUESTS
}
