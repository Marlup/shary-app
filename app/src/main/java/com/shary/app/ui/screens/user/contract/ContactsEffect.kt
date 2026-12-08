package com.shary.app.ui.screens.user.contract

/**
 * One-shot host effects produced by [com.shary.app.ui.screens.user.presentation.ContactsPresenter].
 *
 * Effects are intentionally not part of [ContactsUiState]: they must be
 * consumed once (snackbar/undo/navigation) and must never replay after
 * recomposition.
 */
sealed interface ContactsEffect {
    data class ShowMessage(val message: String) : ContactsEffect
    data class ShowUndoMessage(val message: String) : ContactsEffect
    data class Navigate(val target: ContactsNavigationTarget) : ContactsEffect

    /** Request review needs the freshly persisted draft id in its route. */
    data class NavigateToRequestReview(val requestId: String) : ContactsEffect
    data object Logout : ContactsEffect
}

enum class ContactsNavigationTarget {
    SETTINGS,
    LOGIN_AFTER_PASSWORD_CHANGE,
    FIELDS,
    FIELDS_SECTION,
    FIELD_REVIEW,
    CONNECTORS,
    REQUESTS_SECTION
}
