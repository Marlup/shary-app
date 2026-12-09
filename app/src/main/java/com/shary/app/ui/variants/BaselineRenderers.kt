package com.shary.app.ui.variants

import androidx.compose.runtime.Composable
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.connector.variants.baseline.BaselineConnectorsScreen
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.field.variants.baseline.BaselineFieldsScreen
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState
import com.shary.app.ui.screens.login.variants.baseline.BaselineLoginScreen
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.logup.variants.baseline.BaselineLogupScreen
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.request.variants.baseline.BaselineRequestsScreen
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.screens.settings.variants.baseline.BaselineSettingsScreen
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.variants.baseline.BaselineSummaryScreen
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsUiState
import com.shary.app.ui.screens.user.variants.baseline.BaselineContactsScreen

/** The production renderer set. Also the lab's fallback for `BASELINE`. */
object BaselineRenderers : VariantRenderers {
    @Composable
    override fun fields(
        state: FieldsUiState,
        onAction: (FieldsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        BaselineFieldsScreen(
            state = state,
            onAction = onAction,
            snackbarHost = snackbarHost
        )
    }

    @Composable
    override fun contacts(
        state: ContactsUiState,
        onAction: (ContactsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        BaselineContactsScreen(
            state = state,
            onAction = onAction,
            snackbarHost = snackbarHost
        )
    }

    @Composable
    override fun requests(
        state: RequestsUiState,
        onAction: (RequestsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        BaselineRequestsScreen(
            state = state,
            onAction = onAction,
            snackbarHost = snackbarHost
        )
    }

    @Composable
    override fun summary(
        state: SummaryUiState,
        onAction: (SummaryAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    ) {
        BaselineSummaryScreen(
            state = state,
            onAction = onAction,
            snackbarHost = snackbarHost
        )
    }

    @Composable
    override fun settings(
        state: SettingsUiState,
        onAction: (SettingsAction) -> Unit,
        labSlot: @Composable () -> Unit
    ) {
        BaselineSettingsScreen(
            state = state,
            onAction = onAction,
            labSlot = labSlot
        )
    }

    @Composable
    override fun connectors(
        state: ConnectorsUiState,
        onAction: (ConnectorsAction) -> Unit
    ) {
        BaselineConnectorsScreen(
            state = state,
            onAction = onAction
        )
    }

    @Composable
    override fun login(
        state: LoginUiState,
        onAction: (LoginAction) -> Unit
    ) {
        BaselineLoginScreen(
            state = state,
            onAction = onAction
        )
    }

    @Composable
    override fun logup(
        state: LogupUiState,
        onAction: (LogupAction) -> Unit
    ) {
        BaselineLogupScreen(
            state = state,
            onAction = onAction
        )
    }
}
