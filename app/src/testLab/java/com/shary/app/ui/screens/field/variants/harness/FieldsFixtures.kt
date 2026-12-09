package com.shary.app.ui.screens.field.variants.harness

import com.shary.app.ui.screens.field.contract.FIELDS_FILTER_ALL
import com.shary.app.ui.screens.field.contract.FieldRowUi
import com.shary.app.ui.screens.field.contract.FieldTagUi
import com.shary.app.ui.screens.field.contract.FieldsCloudUi
import com.shary.app.ui.screens.field.contract.FieldsLoadUi
import com.shary.app.ui.screens.field.contract.FieldsSendCtaUi
import com.shary.app.ui.screens.field.contract.FieldsSendDestination
import com.shary.app.ui.screens.field.contract.FieldsSortOptionUi
import com.shary.app.ui.screens.field.contract.FieldsSortUi
import com.shary.app.ui.screens.field.contract.FieldsUiState

/**
 * One named [FieldsUiState] fixture used by the screenshot and semantics tests.
 */
internal data class FieldsVariantStateFixture(
    val id: String,
    val description: String,
    val state: FieldsUiState
)

/**
 * Deterministic Fields state fixtures for the JVM variant harness.
 *
 * The states below are intentionally built from fixed values only. Timestamps
 * are set to [NO_AGE_EPOCH_MS] because production
 * [com.shary.app.ui.screens.field.variants.relativeAgeLabel] compares the row
 * timestamp with the wall clock; a non-zero timestamp would make the rendered
 * age chip drift between runs. [populatedWithRelativeAges] keeps a fixed epoch
 * for the semantics tests that only need the age chip to exist.
 *
 * Tag names, filter values, and sort labels are chosen so every interactive
 * control can be reached by text in all four variants without adding test tags
 * to production layouts.
 */
internal object FieldsFixtures {

    /** Used by matrix states so no wall-clock-dependent age chip is rendered. */
    const val NO_AGE_EPOCH_MS: Long = 0L

    /** Stable epoch for [populatedWithRelativeAges]; never used for screenshots. */
    const val FIXED_AGE_EPOCH_MS: Long = 1_767_225_600_000L // 2026-01-01T00:00:00Z

    const val TAG_PERSONAL = "Personal"
    const val TAG_WORK = "Work"
    const val TAG_FINANCE = "Finance"
    const val TAG_IDENTITY = "Identity"

    /**
     * Filter value that appears in the filter row but never as a row tag, so a
     * text matcher can click the chip unambiguously in every variant.
     */
    const val FILTER_ONLY = "Unsorted"

    const val CLOUD_ACCESSIBILITY_LABEL = "Cloud inbox, 2 items waiting"

    const val SORT_TRIGGER_LABEL = "Key"
    const val SORT_OPTION_PARAMETER = "UPDATED"
    const val SORT_OPTION_TEXT = "Updated ↓"

    const val FIRST_ROW_KEY = "Email"
    const val SECOND_ROW_KEY = "Passport number"

    private const val PERSONAL_COLOR = 0xFF6D5BD0L
    private const val WORK_COLOR = 0xFF1F8A70L
    private const val FINANCE_COLOR = 0xFFB4552DL
    private const val IDENTITY_COLOR = 0xFF2F5F8AL

    private val filters = listOf(FIELDS_FILTER_ALL, TAG_PERSONAL, TAG_WORK, FILTER_ONLY)

    private val sort = FieldsSortUi(
        selectedLabel = SORT_TRIGGER_LABEL,
        expanded = false,
        options = listOf(
            FieldsSortOptionUi(
                parameterName = "KEY",
                label = "Key",
                ascending = true,
                isSelected = true
            ),
            FieldsSortOptionUi(
                parameterName = "TAG",
                label = "Tag",
                ascending = true,
                isSelected = false
            ),
            FieldsSortOptionUi(
                parameterName = SORT_OPTION_PARAMETER,
                label = "Updated",
                ascending = false,
                isSelected = false
            )
        )
    )

    private val cloud = FieldsCloudUi(
        ready = true,
        disabledDetail = "",
        accessibilityLabel = CLOUD_ACCESSIBILITY_LABEL,
        statusLabel = "Synced"
    )

    private val sendCta = FieldsSendCtaUi(
        label = "Send to contacts",
        contentDescription = "Send 1 field to contacts",
        destination = FieldsSendDestination.CONTACTS
    )

    private fun row(
        key: String,
        value: String,
        tag: String,
        colorArgb: Long,
        typedValueLabel: String? = null,
        alias: String? = null,
        isSensitive: Boolean = false,
        isSelected: Boolean = false,
        dateAddedEpochMs: Long = NO_AGE_EPOCH_MS
    ) = FieldRowUi(
        key = key,
        valueDisplay = value,
        tag = FieldTagUi(name = tag, colorArgb = colorArgb.toInt()),
        typedValueLabel = typedValueLabel,
        alias = alias,
        isSensitive = isSensitive,
        isSelected = isSelected,
        dateAddedEpochMs = dateAddedEpochMs
    )

    /** Five representative rows: sensitive, typed, aliased, and plain values. */
    private fun populatedRows(selectedFirst: Boolean = false): List<FieldRowUi> = listOf(
        row(
            key = FIRST_ROW_KEY,
            value = "ada@example.com",
            tag = TAG_PERSONAL,
            colorArgb = PERSONAL_COLOR,
            typedValueLabel = "Email",
            alias = "Personal mail",
            isSelected = selectedFirst
        ),
        row(
            key = SECOND_ROW_KEY,
            value = "•••• •••• 8842",
            tag = TAG_IDENTITY,
            colorArgb = IDENTITY_COLOR,
            typedValueLabel = "Passport",
            isSensitive = true
        ),
        row(
            key = "Bank account",
            value = "•••• 4421",
            tag = TAG_FINANCE,
            colorArgb = FINANCE_COLOR,
            isSensitive = true
        ),
        row(
            key = "Home address",
            value = "14 Orchard Lane, Bristol",
            tag = TAG_PERSONAL,
            colorArgb = PERSONAL_COLOR,
            typedValueLabel = "Address"
        ),
        row(
            key = "Work phone",
            value = "+44 117 555 0134",
            tag = TAG_WORK,
            colorArgb = WORK_COLOR,
            typedValueLabel = "Phone",
            alias = "Desk"
        )
    )

    private val filterCounts = mapOf(
        FIELDS_FILTER_ALL to 5,
        TAG_PERSONAL to 2,
        TAG_WORK to 1,
        FILTER_ONLY to 0
    )

    private fun rowsByKeys(vararg keys: String): List<FieldRowUi> =
        populatedRows().filter { it.key in keys }

    val populated = FieldsVariantStateFixture(
        id = "populated",
        description = "Five rows with sensitive, typed, and aliased values",
        state = FieldsUiState(
            rows = populatedRows(),
            totalCount = 5,
            visibleCount = 5,
            selectedCount = 0,
            filters = filters,
            filterCounts = filterCounts,
            activeFilter = FIELDS_FILTER_ALL,
            query = "",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud
        )
    )

    val empty = FieldsVariantStateFixture(
        id = "empty",
        description = "No stored fields",
        state = FieldsUiState(
            rows = emptyList(),
            totalCount = 0,
            visibleCount = 0,
            filters = listOf(FIELDS_FILTER_ALL),
            filterCounts = emptyMap(),
            activeFilter = FIELDS_FILTER_ALL,
            query = "",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud
        )
    )

    val loading = FieldsVariantStateFixture(
        id = "loading",
        description = "Loading skeleton before the first decrypted batch",
        state = FieldsUiState(
            rows = emptyList(),
            totalCount = 0,
            visibleCount = 0,
            filters = listOf(FIELDS_FILTER_ALL),
            activeFilter = FIELDS_FILTER_ALL,
            sort = sort,
            load = FieldsLoadUi(showSkeleton = true),
            cloud = cloud
        )
    )

    val searching = FieldsVariantStateFixture(
        id = "searching",
        description = "Active search query with two matching rows",
        state = FieldsUiState(
            rows = rowsByKeys(FIRST_ROW_KEY, SECOND_ROW_KEY),
            totalCount = 5,
            visibleCount = 2,
            filters = filters,
            filterCounts = filterCounts,
            activeFilter = FIELDS_FILTER_ALL,
            query = "passport",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud
        )
    )

    val filtered = FieldsVariantStateFixture(
        id = "filtered",
        description = "Active tag filter with two matching rows",
        state = FieldsUiState(
            rows = populatedRows().filter { it.tag.name == TAG_PERSONAL },
            totalCount = 5,
            visibleCount = 2,
            filters = filters,
            filterCounts = filterCounts,
            activeFilter = TAG_PERSONAL,
            query = "",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud
        )
    )

    val oneSelected = FieldsVariantStateFixture(
        id = "one-selected",
        description = "One row selected, selection command dock visible",
        state = FieldsUiState(
            rows = populatedRows(selectedFirst = true),
            totalCount = 5,
            visibleCount = 5,
            selectedCount = 1,
            filters = filters,
            filterCounts = filterCounts,
            activeFilter = FIELDS_FILTER_ALL,
            query = "",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud,
            sendCta = sendCta
        )
    )

    val twoFields = FieldsVariantStateFixture(
        id = "two-fields-nudge",
        description = "Two fields stored, build-the-vault nudge visible",
        state = FieldsUiState(
            rows = populatedRows().take(2),
            totalCount = 2,
            visibleCount = 2,
            filters = listOf(FIELDS_FILTER_ALL, TAG_PERSONAL, TAG_IDENTITY),
            filterCounts = mapOf(FIELDS_FILTER_ALL to 2, TAG_PERSONAL to 1, TAG_IDENTITY to 1),
            activeFilter = FIELDS_FILTER_ALL,
            query = "",
            sort = sort,
            load = FieldsLoadUi(),
            cloud = cloud,
            showBuildVaultNudge = true
        )
    )

    /**
     * Semantics-only state: fixed timestamps produce a relative age chip, but
     * the exact label depends on the machine clock. Never screenshot this.
     */
    val populatedWithRelativeAges = FieldsVariantStateFixture(
        id = "populated-relative-ages",
        description = "Rows carrying a fixed non-zero creation timestamp",
        state = populated.state.copy(
            rows = populated.state.rows.map { it.copy(dateAddedEpochMs = FIXED_AGE_EPOCH_MS) }
        )
    )

    /** States rendered by the screenshot matrix, in deterministic order. */
    val screenshotMatrix: List<FieldsVariantStateFixture> = listOf(
        populated,
        empty,
        loading,
        searching,
        filtered,
        oneSelected,
        twoFields
    )
}
