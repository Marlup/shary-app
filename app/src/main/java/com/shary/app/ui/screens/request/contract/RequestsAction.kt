package com.shary.app.ui.screens.request.contract

/**
 * Every interaction a Requests layout can dispatch.
 *
 * Actions describe intent only. The presenter resolves request IDs to domain
 * objects and performs the corresponding ViewModel call, so variants never hold
 * a reference to business state.
 */
sealed interface RequestsAction {
    data class QueryChanged(val query: String) : RequestsAction
    data class ModeSelected(val mode: RequestsListMode) : RequestsAction
    data class CardTapped(val requestId: String) : RequestsAction
    data class SelectionToggled(val requestId: String) : RequestsAction
    data class MatchRequested(val requestId: String) : RequestsAction
    data object ClearSelectionClicked : RequestsAction
    data object DockPrimaryClicked : RequestsAction
    data object DeleteDraftFieldsRequested : RequestsAction
    data object ShelfPrimaryClicked : RequestsAction
    data object EmptyActionClicked : RequestsAction
    data object CloudInboxClicked : RequestsAction
    data object SettingsRequested : RequestsAction
    data object ChangePasswordRequested : RequestsAction
    data object LogoutRequested : RequestsAction
    data class SectionSelected(val tab: RequestsSectionTab) : RequestsAction
}

/** Section tabs a Requests layout can request. Requests itself is implicitly current. */
enum class RequestsSectionTab {
    FIELDS,
    CONNECT,
    CONTACTS,
    REQUESTS
}
