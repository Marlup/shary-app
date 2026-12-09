package com.shary.app.ui.variants

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.shary.app.ui.connector.contract.ConnectorsAction
import com.shary.app.ui.connector.contract.ConnectorsUiState
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsUiState
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsUiState
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsUiState
import com.shary.app.ui.screens.summary.contract.SummaryAction
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.user.contract.ContactsAction
import com.shary.app.ui.screens.user.contract.ContactsUiState

/**
 * Composable renderer set resolved once per build variant.
 *
 * `standard` binds [BaselineRenderers] only, so research layouts are absent
 * from the production binary. `lab` binds the full switch. Hosts depend on this
 * interface instead of a `when (LocalUiVariant.current)`, which is what lets the
 * research sources live in the lab source set.
 */
interface VariantRenderers {
    @Composable
    fun fields(
        state: FieldsUiState,
        onAction: (FieldsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    )

    @Composable
    fun contacts(
        state: ContactsUiState,
        onAction: (ContactsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    )

    @Composable
    fun requests(
        state: RequestsUiState,
        onAction: (RequestsAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    )

    @Composable
    fun summary(
        state: SummaryUiState,
        onAction: (SummaryAction) -> Unit,
        snackbarHost: @Composable () -> Unit
    )

    @Composable
    fun settings(
        state: SettingsUiState,
        onAction: (SettingsAction) -> Unit,
        labSlot: @Composable () -> Unit
    )

    @Composable
    fun connectors(
        state: ConnectorsUiState,
        onAction: (ConnectorsAction) -> Unit
    )

    @Composable
    fun login(
        state: LoginUiState,
        onAction: (LoginAction) -> Unit
    )

    @Composable
    fun logup(
        state: LogupUiState,
        onAction: (LogupAction) -> Unit
    )
}

/**
 * Default renderer, also used as a safe fallback if a composition is created
 * without the flavor provider. The standard flavor binds this object; the lab
 * flavor binds its own switch.
 */
val LocalVariantRenderers = staticCompositionLocalOf<VariantRenderers> {
    BaselineRenderers
}
