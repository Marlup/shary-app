package com.shary.app.ui.screens.user.contract

/**
 * Every interaction a Contacts layout can dispatch.
 *
 * Actions describe intent only. The presenter resolves keys to domain objects
 * and performs the corresponding ViewModel call, so variants never hold a
 * reference to business state.
 */
sealed interface ContactsAction {
    data class QueryChanged(val query: String) : ContactsAction
    data class TagFilterChanged(val filter: String) : ContactsAction
    data object FiltersCleared : ContactsAction
    data object SortMenuToggled : ContactsAction
    data class SortOptionSelected(val parameterName: String) : ContactsAction
    data class SelectionToggled(val key: String) : ContactsAction
    data object SelectionCleared : ContactsAction
    data class CardTapped(val key: String) : ContactsAction
    data class CopyRequested(val key: String) : ContactsAction
    data object AddContactRequested : ContactsAction
    data object EditSelectedRequested : ContactsAction
    data object DuplicateSelectedRequested : ContactsAction
    data object DeleteSelectionRequested : ContactsAction
    data object SendFlowPrimaryClicked : ContactsAction
    data object SettingsRequested : ContactsAction
    data object ChangePasswordRequested : ContactsAction
    data object LogoutRequested : ContactsAction
    data class SectionSelected(val tab: ContactsSectionTab) : ContactsAction
}
