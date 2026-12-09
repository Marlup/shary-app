package com.shary.app.ui.variants

import androidx.compose.runtime.Composable
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.canvas.CanvasConnectorsScreen
import com.shary.app.ui.connector.variants.console.ConsoleConnectorsScreen
import com.shary.app.ui.connector.variants.ledger.LedgerConnectorsScreen
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.canvas.CanvasFieldsScreen
import com.shary.app.ui.screens.field.variants.console.ConsoleFieldsScreen
import com.shary.app.ui.screens.field.variants.ledger.LedgerFieldsScreen
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState
import com.shary.app.ui.screens.login.variants.canvas.CanvasLoginScreen
import com.shary.app.ui.screens.login.variants.console.ConsoleLoginScreen
import com.shary.app.ui.screens.login.variants.ledger.LedgerLoginScreen
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.logup.variants.canvas.CanvasLogupScreen
import com.shary.app.ui.screens.logup.variants.console.ConsoleLogupScreen
import com.shary.app.ui.screens.logup.variants.ledger.LedgerLogupScreen
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.canvas.CanvasRequestsScreen
import com.shary.app.ui.screens.request.variants.console.ConsoleRequestsScreen
import com.shary.app.ui.screens.request.variants.ledger.LedgerRequestsScreen
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.screens.settings.variants.canvas.CanvasSettingsScreen
import com.shary.app.ui.screens.settings.variants.console.ConsoleSettingsScreen
import com.shary.app.ui.screens.settings.variants.ledger.LedgerSettingsScreen
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.canvas.CanvasSummaryScreen
import com.shary.app.ui.screens.summary.variants.console.ConsoleSummaryScreen
import com.shary.app.ui.screens.summary.variants.ledger.LedgerSummaryScreen
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.canvas.CanvasContactsScreen
import com.shary.app.ui.screens.user.variants.console.ConsoleContactsScreen
import com.shary.app.ui.screens.user.variants.ledger.LedgerContactsScreen

/**
 * Lab flavor: switches between every research layout and falls back to the
 * production baseline when the selector is on `BASELINE`.
 */
object LabVariantRenderers : VariantRenderers {
    @Composable
    override fun fields(
        state: FieldsUiState,
        onAction: (FieldsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.fields(state, onAction, snackbarHost)
            UiVariant.LEDGER -> LedgerFieldsScreen(state, onAction, snackbarHost)
            UiVariant.CANVAS -> CanvasFieldsScreen(state, onAction, snackbarHost)
            UiVariant.CONSOLE -> ConsoleFieldsScreen(state, onAction, snackbarHost)
        }
    }

    @Composable
    override fun contacts(
        state: ContactsUiState,
        onAction: (ContactsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.contacts(state, onAction, snackbarHost)
            UiVariant.LEDGER -> LedgerContactsScreen(state, onAction, snackbarHost)
            UiVariant.CANVAS -> CanvasContactsScreen(state, onAction, snackbarHost)
            UiVariant.CONSOLE -> ConsoleContactsScreen(state, onAction, snackbarHost)
        }
    }

    @Composable
    override fun requests(
        state: RequestsUiState,
        onAction: (RequestsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.requests(state, onAction, snackbarHost)
            UiVariant.LEDGER -> LedgerRequestsScreen(state, onAction, snackbarHost)
            UiVariant.CANVAS -> CanvasRequestsScreen(state, onAction, snackbarHost)
            UiVariant.CONSOLE -> ConsoleRequestsScreen(state, onAction, snackbarHost)
        }
    }

    @Composable
    override fun summary(
        state: SummaryUiState,
        onAction: (SummaryAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.summary(state, onAction, snackbarHost)
            UiVariant.LEDGER -> LedgerSummaryScreen(state, onAction, snackbarHost)
            UiVariant.CANVAS -> CanvasSummaryScreen(state, onAction, snackbarHost)
            UiVariant.CONSOLE -> ConsoleSummaryScreen(state, onAction, snackbarHost)
        }
    }

    @Composable
    override fun settings(
        state: SettingsUiState,
        onAction: (SettingsAction) -> Unit,
        labSlot: @Composable () -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.settings(state, onAction, labSlot)
            UiVariant.LEDGER -> LedgerSettingsScreen(state, onAction, labSlot)
            UiVariant.CANVAS -> CanvasSettingsScreen(state, onAction, labSlot)
            UiVariant.CONSOLE -> ConsoleSettingsScreen(state, onAction, labSlot)
        }
    }

    @Composable
    override fun connectors(
        state: ConnectorsUiState,
        onAction: (ConnectorsAction) -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.connectors(state, onAction)
            UiVariant.LEDGER -> LedgerConnectorsScreen(state, onAction)
            UiVariant.CANVAS -> CanvasConnectorsScreen(state, onAction)
            UiVariant.CONSOLE -> ConsoleConnectorsScreen(state, onAction)
        }
    }

    @Composable
    override fun login(
        state: LoginUiState,
        onAction: (LoginAction) -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.login(state, onAction)
            UiVariant.LEDGER -> LedgerLoginScreen(state, onAction)
            UiVariant.CANVAS -> CanvasLoginScreen(state, onAction)
            UiVariant.CONSOLE -> ConsoleLoginScreen(state, onAction)
        }
    }

    @Composable
    override fun logup(
        state: LogupUiState,
        onAction: (LogupAction) -> Unit
    ) {
        when (LocalUiVariant.current) {
            UiVariant.BASELINE -> BaselineRenderers.logup(state, onAction)
            UiVariant.LEDGER -> LedgerLogupScreen(state, onAction)
            UiVariant.CANVAS -> CanvasLogupScreen(state, onAction)
            UiVariant.CONSOLE -> ConsoleLogupScreen(state, onAction)
        }
    }
}
