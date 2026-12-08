package com.shary.app.ui.screens.request.contract

/**
 * One-shot host effects produced by
 * [com.shary.app.ui.screens.request.presentation.RequestsPresenter].
 *
 * Effects are intentionally not part of [RequestsUiState]: they must be
 * consumed once (snackbar/undo/navigation) and must never replay after
 * recomposition.
 */
sealed interface RequestsEffect {
    data class ShowMessage(val message: String) : RequestsEffect
    data class ShowUndoMessage(val message: String) : RequestsEffect
    data class Navigate(val target: RequestsNavigationTarget) : RequestsEffect

    /** The response review draft was persisted; open its SummaryField route. */
    data class OpenResponseReview(val responseRequestId: String) : RequestsEffect
    data object Logout : RequestsEffect
}

enum class RequestsNavigationTarget {
    SETTINGS,
    LOGIN_AFTER_PASSWORD_CHANGE,
    FIELDS_SECTION,
    CONNECTORS_SECTION,
    CONTACTS_SECTION
}
