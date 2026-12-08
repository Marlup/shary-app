package com.shary.app.ui.screens.field.contract

/**
 * One-shot host effects produced by [com.shary.app.ui.screens.field.presentation.FieldsPresenter].
 *
 * Effects are intentionally not part of [FieldsUiState]: they must be consumed
 * once (snackbar/undo/navigation) and must never replay after recomposition.
 */
sealed interface FieldsEffect {
    data class ShowMessage(val message: String) : FieldsEffect
    data class ShowUndoMessage(val message: String) : FieldsEffect
    data class Navigate(val target: FieldsNavigationTarget) : FieldsEffect
    data object Logout : FieldsEffect
}

enum class FieldsNavigationTarget {
    SETTINGS,
    LOGIN_AFTER_PASSWORD_CHANGE,
    SEND_CONTACTS,
    SEND_FIELD_REVIEW,
    CONNECTORS,
    USERS_SECTION,
    REQUESTS_SECTION
}
