package com.shary.app.ui.screens.field.contract

/**
 * Every interaction a Fields layout can dispatch.
 *
 * Actions describe intent only. The presenter resolves keys to domain objects
 * and performs the corresponding ViewModel call, so variants never hold a
 * reference to business state.
 */
sealed interface FieldsAction {
    data class QueryChanged(val query: String) : FieldsAction
    data class TagFilterChanged(val filter: String) : FieldsAction
    data object SortMenuToggled : FieldsAction
    data class SortOptionSelected(val parameterName: String) : FieldsAction
    data class SelectionToggled(val key: String) : FieldsAction
    data object SelectionCleared : FieldsAction
    data class CardTapped(val key: String) : FieldsAction
    data class CopyRequested(val key: String) : FieldsAction
    data object AddFieldRequested : FieldsAction
    data object DeleteSelectionRequested : FieldsAction
    data object SendFlowPrimaryClicked : FieldsAction
    data object CloudInboxRequested : FieldsAction
    data object SettingsRequested : FieldsAction
    data object ChangePasswordRequested : FieldsAction
    data object StatsRequested : FieldsAction
    data object LogoutRequested : FieldsAction
    data class SectionSelected(val tab: FieldsSectionTab) : FieldsAction
}
