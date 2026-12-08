package com.shary.app.ui.connector.contract

/**
 * Every interaction a Connectors layout can dispatch.
 *
 * Actions describe intent only. The host resolves the ViewModel and performs
 * the call, so variants never hold a reference to connector or settings state.
 *
 * There is deliberately no `ConnectorsEffect`: every outcome of these actions
 * is reflected in [ConnectorsUiState] by the connector ViewModel (the inline
 * message, the revoke results, the capability copy). Navigation, the password
 * dialog, and the OAuth/approval dialogs stay in the host chrome, so no one-shot
 * effect has to travel through the contract.
 */
sealed interface ConnectorsAction {
    data class SetMcpEnabled(val enabled: Boolean) : ConnectorsAction
    data class RevokeGrant(val clientId: String) : ConnectorsAction
    data object RevokeAll : ConnectorsAction
}
