package com.shary.app.ui.screens.request.contract

/**
 * Variant-facing state for the Requests screen.
 *
 * This contract is intentionally free of Android, Compose, Hilt, ViewModel, and
 * domain-model types so alternative layouts can render it without reaching into
 * business state. Selection here is *mode-dependent*: a received request is
 * active, or an outgoing draft has requested keys. It is therefore modelled as
 * row [RequestRowUi.isActive] plus an optional [RequestsDockUi], never as a
 * field-style key selection.
 */
data class RequestsUiState(
    val mode: RequestsListMode = RequestsListMode.RECEIVED,
    val query: String = "",
    val rows: List<RequestRowUi> = emptyList(),
    val receivedCount: Int = 0,
    val visibleCount: Int = 0,
    val empty: RequestsEmptyUi = RequestsEmptyUi(),
    val dock: RequestsDockUi? = null,
    val shelf: RequestsShelfUi = RequestsShelfUi(),
    val cloud: RequestsCloudUi = RequestsCloudUi(),
    val layout: RequestsLayoutUi = RequestsLayoutUi()
) {
    val hasSelection: Boolean get() = dock != null
}

enum class RequestsListMode {
    RECEIVED,
    SENT
}

/** One request card. [id] is the stable identity used for detail and selection. */
data class RequestRowUi(
    val id: String,
    val senderName: String,
    val timestampLabel: String,
    val fieldKeys: List<String>,
    val fieldCount: Int,
    val statusLabel: String,
    val statusTone: RequestsStatusTone,
    val isActive: Boolean = false,
    val showMatchAction: Boolean = false
)

/** Display-ready status tone. Variants map this to the shared card tones. */
enum class RequestsStatusTone {
    RECEIVED,
    PENDING,
    SENT,
    PARTIAL,
    FAILED
}

/** Empty-list copy plus the single contextual action label. */
data class RequestsEmptyUi(
    val title: String = "",
    val body: String = "",
    val actionLabel: String = ""
)

/**
 * Bottom command dock for the current selection.
 *
 * Present only while the active mode has selected content: the active received
 * request's fields, or the outgoing draft's requested keys.
 */
data class RequestsDockUi(
    val selectedCount: Int,
    val primaryLabel: String,
    val primaryContentDescription: String,
    val primaryDestination: RequestsDockDestination,
    val canDeleteSelection: Boolean
)

enum class RequestsDockDestination {
    MATCH_FIELDS,
    ADD_REQUESTED_KEY
}

/** Bottom action shelf shown while nothing is selected. */
data class RequestsShelfUi(
    val primaryLabel: String = "Match fields",
    val primaryContentDescription: String = "Select a received request to match",
    val primaryDestination: RequestsShelfDestination = RequestsShelfDestination.MATCH_FIELDS
)

enum class RequestsShelfDestination {
    ADD_REQUEST,
    MATCH_FIELDS
}

data class RequestsCloudUi(
    val ready: Boolean = false,
    val contentDescription: String = "Cloud unavailable"
)

data class RequestsLayoutUi(
    val compactList: Boolean = false
)
