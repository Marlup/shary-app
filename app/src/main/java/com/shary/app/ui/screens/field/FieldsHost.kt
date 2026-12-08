package com.shary.app.ui.screens.field

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.application.session.SessionDataState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.SearchFieldBy
import com.shary.app.core.domain.types.enums.SortByParameter
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.core.domain.types.valueobjects.FieldValueContract
import com.shary.app.core.domain.types.valueobjects.FieldValueTypes
import com.shary.app.core.variants.UiVariant
import com.shary.app.infrastructure.security.helper.SecurityUtils.hashMessageB64
import com.shary.app.ui.screens.field.components.AddCopiedFieldDialog
import com.shary.app.ui.screens.field.components.AddFieldDialog
import com.shary.app.ui.screens.field.components.ChangePasswordDialog
import com.shary.app.ui.screens.field.components.CloudInboxReviewDialog
import com.shary.app.ui.screens.field.components.EditFieldTagDialog
import com.shary.app.ui.screens.field.components.FieldDetailDialog
import com.shary.app.ui.screens.field.components.UpdateFieldDialog
import com.shary.app.ui.screens.field.contract.FieldsAction
import com.shary.app.ui.screens.field.contract.FieldsEffect
import com.shary.app.ui.screens.field.contract.FieldsNavigationTarget
import com.shary.app.ui.screens.field.presentation.FieldsCommandSink
import com.shary.app.ui.screens.field.presentation.FieldsEditorTarget
import com.shary.app.ui.screens.field.presentation.FieldsHostGateway
import com.shary.app.ui.screens.field.presentation.FieldsHostUiState
import com.shary.app.ui.screens.field.presentation.FieldsPresenter
import com.shary.app.ui.screens.field.presentation.FieldsStateSource
import com.shary.app.ui.screens.field.presentation.typedValueItems
import com.shary.app.ui.screens.field.presentation.typedValueLabel
import com.shary.app.ui.screens.field.variants.baseline.BaselineFieldsScreen
import com.shary.app.ui.screens.field.variants.canvas.CanvasFieldsScreen
import com.shary.app.ui.screens.field.variants.console.ConsoleFieldsScreen
import com.shary.app.ui.screens.field.variants.ledger.LedgerFieldsScreen
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.utils.CopyFeedback
import com.shary.app.ui.utils.isOnWifiNetwork
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.utils.BiometricAuthManager
import com.shary.app.viewmodels.clipboard.ClipboardViewModel
import com.shary.app.viewmodels.communication.CloudViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.field.FieldEditorOperationState
import com.shary.app.viewmodels.field.FieldViewModel
import com.shary.app.viewmodels.user.UserViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Host boundary for the Fields screen.
 *
 * Resolves the Hilt ViewModels once, builds the presenter, renders the shared
 * dialogs/editor/snackbar host, and hands only neutral state/actions to the
 * selected layout variant.
 */
@Composable
fun FieldsHost(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fieldViewModel: FieldViewModel = hiltViewModel()
    val userViewModel: UserViewModel = hiltViewModel()
    val cloudViewModel: CloudViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val clipboardViewModel: ClipboardViewModel = hiltViewModel()

    val settings by settingsViewModel.settings.collectAsState()
    val users by userViewModel.users.collectAsState()

    val stateSource = remember(fieldViewModel, userViewModel, cloudViewModel, settingsViewModel) {
        ViewModelFieldsStateSource(
            fieldViewModel = fieldViewModel,
            userViewModel = userViewModel,
            cloudViewModel = cloudViewModel,
            settingsViewModel = settingsViewModel
        )
    }
    val commands = remember(fieldViewModel) {
        ViewModelFieldsCommands(fieldViewModel)
    }
    val gateway = remember(context, fieldViewModel, userViewModel, clipboardViewModel) {
        AndroidFieldsHostGateway(
            context = context,
            userViewModel = userViewModel,
            clipboardViewModel = clipboardViewModel,
            fieldViewModel = fieldViewModel
        )
    }
    val presenter = remember(stateSource, commands, gateway, scope) {
        FieldsPresenter(
            source = stateSource,
            commands = commands,
            host = gateway,
            scope = scope
        )
    }

    val state by presenter.state.collectAsState()
    val hostState by presenter.hostState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var autoInboxAttempted by rememberSaveable { mutableStateOf(false) }
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)

    LaunchedEffect(presenter) {
        var messageJob: Job? = null
        presenter.effects.collect { effect ->
            when (effect) {
                is FieldsEffect.ShowMessage -> {
                    messageJob?.cancel()
                    messageJob = launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }

                is FieldsEffect.ShowUndoMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    launch {
                        val result = snackbarHostState.showSnackbar(
                            message = effect.message,
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            presenter.onUndoDelete()
                        }
                    }
                }

                is FieldsEffect.Navigate -> navigate(navController, effect.target)
                FieldsEffect.Logout -> onLogout()
            }
        }
    }

    DisposableEffect(lifecycleOwner.value) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> presenter.refreshCachedUsers()
                Lifecycle.Event.ON_STOP -> {
                    presenter.onScreenStopped()
                    autoInboxAttempted = false
                }

                else -> Unit
            }
        }
        val lifecycle = lifecycleOwner.value.lifecycle
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(settings.autoOpenCloudInboxOnStart, state.cloud.ready) {
        if (settings.autoOpenCloudInboxOnStart && state.cloud.ready && !autoInboxAttempted) {
            autoInboxAttempted = true
            presenter.onAction(FieldsAction.CloudInboxRequested)
        }
    }

    when (LocalUiVariant.current) {
        UiVariant.BASELINE -> BaselineFieldsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.LEDGER -> LedgerFieldsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CANVAS -> CanvasFieldsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CONSOLE -> ConsoleFieldsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )
    }

    RenderFieldsDialogs(
        hostState = hostState,
        users = users,
        settings = settings,
        presenter = presenter
    )
}

@Composable
private fun RenderFieldsDialogs(
    hostState: FieldsHostUiState,
    users: List<UserDomain>,
    settings: AppSettings,
    presenter: FieldsPresenter
) {
    hostState.detailField?.let { field ->
        FieldDetailDialog(
            keyName = field.key,
            value = FieldValueContract.parse(field.value).plainData,
            valueItems = field.typedValueItems(),
            alias = field.keyAlias,
            tag = field.tag,
            typedValueLabel = field.typedValueLabel(),
            dateAdded = field.dateAdded,
            onCopyValue = presenter::copyDetailValue,
            onDuplicateField = presenter::duplicateDetailField,
            onEdit = presenter::editDetailField,
            onEditTag = presenter::editDetailTag,
            onDeleteField = presenter::deleteDetailField,
            showMcpShareable = FieldValueTypes.isSensitive(field.value),
            isMcpShareable = field.isMcpShareable,
            onMcpShareableChange = presenter::setDetailMcpShareable,
            onDismiss = presenter::dismissDetail
        )
    }

    when (val editor = hostState.editor) {
        FieldsEditorTarget.Add -> AddFieldDialog(
            onDismiss = presenter::dismissEditor,
            onAddField = presenter::submitEditor,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError
        )

        is FieldsEditorTarget.Copy -> AddCopiedFieldDialog(
            targetField = editor.source,
            onDismiss = presenter::dismissEditor,
            onAddCopiedField = presenter::submitEditor,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError
        )

        is FieldsEditorTarget.Update -> UpdateFieldDialog(
            targetField = editor.target,
            onDismiss = presenter::dismissEditor,
            onUpdateField = presenter::submitEditor,
            canRecoverPreviousValue = hostState.canRecoverPreviousValue,
            onRecoverPreviousValue = presenter::recoverPreviousValue,
            isSaving = hostState.editorSaving,
            errorMessage = hostState.editorError
        )

        null -> Unit
    }

    hostState.tagEditorField?.let { field ->
        EditFieldTagDialog(
            initialTag = field.tag,
            onDismiss = presenter::dismissTagEditor,
            onConfirm = presenter::submitTag
        )
    }

    hostState.stats?.let { stats ->
        AlertDialog(
            onDismissRequest = presenter::dismissStats,
            title = { Text("Fields info") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total stored: ${stats.total}")
                    if (stats.showVisible) {
                        Text("Currently shown: ${stats.visible}")
                    }
                    if (stats.tagCounts.isEmpty()) {
                        Text("No tag usage available yet.")
                    } else {
                        Text("By tag")
                        stats.tagCounts.forEach { stat ->
                            Text("${stat.tagName}: ${stat.count}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = presenter::dismissStats) {
                    Text("Close")
                }
            }
        )
    }

    if (hostState.cloudInboxVisible) {
        val knownSendersByHash = remember(users) {
            users.associateBy { user -> hashMessageB64(user.email.trim().lowercase()) }
        }
        CloudInboxReviewDialog(
            isLoading = hostState.cloudInboxLoading,
            pendingItems = hostState.cloudInboxItems,
            resolveSenderLabel = { senderHash ->
                if (settings.showFriendlySenderIdentity) {
                    val matched = knownSendersByHash[senderHash]
                    if (matched != null) {
                        if (matched.username.isNotBlank()) {
                            "${matched.username} <${matched.email}>"
                        } else {
                            matched.email
                        }
                    } else {
                        "Unknown sender (${senderHash.take(12)}...)"
                    }
                } else {
                    "Sender hash: ${senderHash.take(16)}..."
                }
            },
            onAccept = presenter::acceptCloudInbox,
            onReject = presenter::rejectCloudInbox,
            onCancel = presenter::dismissCloudInbox
        )
    }

    if (hostState.changePasswordVisible) {
        ChangePasswordDialog(
            isLoading = hostState.changePasswordBusy,
            onDismiss = presenter::dismissChangePassword,
            onAccept = presenter::submitChangePassword
        )
    }
}

private fun navigate(navController: NavHostController, target: FieldsNavigationTarget) {
    when (target) {
        FieldsNavigationTarget.SETTINGS -> navController.navigate(Screen.Settings.route)
        FieldsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE ->
            navController.navigate(Screen.Login.routeWithPasswordChanged(true)) {
                popUpTo(Screen.Fields.route) { inclusive = true }
                launchSingleTop = true
            }

        FieldsNavigationTarget.SEND_CONTACTS -> navController.navigate(Screen.Users.route)
        FieldsNavigationTarget.SEND_FIELD_REVIEW -> navController.navigate(Screen.SummaryField.route)
        FieldsNavigationTarget.CONNECTORS -> navController.navigate(Screen.Connectors.route) {
            launchSingleTop = true
        }

        FieldsNavigationTarget.USERS_SECTION -> navController.navigate(Screen.Users.route) {
            launchSingleTop = true
        }

        FieldsNavigationTarget.REQUESTS_SECTION -> navController.navigate(Screen.Requests.route) {
            launchSingleTop = true
        }
    }
}

// ------------------------------------------------------------------ adapters

private class ViewModelFieldsStateSource(
    private val fieldViewModel: FieldViewModel,
    private val userViewModel: UserViewModel,
    private val cloudViewModel: CloudViewModel,
    private val settingsViewModel: SettingsViewModel
) : FieldsStateSource {
    override val fields: StateFlow<List<FieldDomain>> = fieldViewModel.fields
    override val selectedFields: StateFlow<List<FieldDomain>> = fieldViewModel.selectedFields
    override val filteredFields: StateFlow<List<FieldDomain>> = fieldViewModel.filteredFields
    override val recoverableKeys: StateFlow<Set<String>> = fieldViewModel.recoverableKeys
    override val sortByParameter: StateFlow<SortByParameter> = fieldViewModel.sortByParameter
    override val ascendingSortByMap: StateFlow<Map<SortByParameter, Boolean>> =
        fieldViewModel.ascendingSortByMap
    override val isLoading: StateFlow<Boolean> = fieldViewModel.isLoading
    override val editorOperationState: StateFlow<FieldEditorOperationState> =
        fieldViewModel.editorOperationState
    override val sessionDataState: StateFlow<SessionDataState> = fieldViewModel.sessionDataState
    override val cloudInboxItems: StateFlow<List<CloudInboxItem>> = fieldViewModel.cloudInboxItems
    override val isCloudInboxLoading: StateFlow<Boolean> = fieldViewModel.isCloudInboxLoading
    override val cloudState: StateFlow<CloudState> = cloudViewModel.cloudState
    override val settings: StateFlow<AppSettings> = settingsViewModel.settings
    override val events: SharedFlow<FieldEvent> = fieldViewModel.events

    override fun anyCachedUser(): Boolean = userViewModel.anyCachedUser()
}

private class ViewModelFieldsCommands(
    private val fieldViewModel: FieldViewModel
) : FieldsCommandSink {
    override fun updateSearch(query: String, attribute: SearchFieldBy) =
        fieldViewModel.updateSearch(query, attribute)

    override fun toggleFieldSelection(field: FieldDomain) =
        fieldViewModel.toggleFieldSelection(field)

    override fun setSelectedFields(fields: List<FieldDomain>) =
        fieldViewModel.setSelectedFields(fields)

    override fun clearSelectedFields() = fieldViewModel.clearSelectedFields()

    override fun updateSort(parameter: SortByParameter, ascending: Boolean) =
        fieldViewModel.updateSort(parameter, ascending)

    override fun deleteFields(fields: List<FieldDomain>) = fieldViewModel.deleteFields(fields)

    override fun restoreDeletedFields(fields: List<FieldDomain>) =
        fieldViewModel.restoreDeletedFields(fields)

    override fun setMcpShareable(field: FieldDomain, shareable: Boolean) =
        fieldViewModel.setMcpShareable(field, shareable)

    override fun submitEditorAddField(field: FieldDomain) =
        fieldViewModel.submitEditorAddField(field)

    override fun submitEditorUpdateField(field: FieldDomain, newField: FieldDomain) =
        fieldViewModel.submitEditorUpdateField(field, newField)

    override fun resetEditorOperationState() = fieldViewModel.resetEditorOperationState()

    override fun recoverPreviousValue(field: FieldDomain) =
        fieldViewModel.recoverPreviousValue(field)

    override fun updateField(field: FieldDomain, newField: FieldDomain) =
        fieldViewModel.updateField(field, newField)

    override fun loadCloudInbox(email: String) = fieldViewModel.loadCloudInbox(email)

    override fun acceptCloudInboxItem(email: String, item: CloudInboxItem) =
        fieldViewModel.acceptCloudInboxItem(email, item)

    override fun rejectCloudInboxItem(email: String, item: CloudInboxItem) =
        fieldViewModel.rejectCloudInboxItem(email, item)
}

private class AndroidFieldsHostGateway(
    private val context: Context,
    private val userViewModel: UserViewModel,
    private val clipboardViewModel: ClipboardViewModel,
    private val fieldViewModel: FieldViewModel
) : FieldsHostGateway {
    override fun ownerEmail(): String = userViewModel.getOwner().email

    override fun isOnWifi(): Boolean = isOnWifiNetwork(context)

    override fun authenticateSensitive(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        val activity = context as? FragmentActivity
        if (activity == null) {
            onError("Device authentication is unavailable on this screen")
            return
        }
        val error = BiometricAuthManager(
            context = context,
            activity = activity,
            onAuthSuccess = onAuthorized
        ).authenticate()
        if (error != null) onError(error)
    }

    override fun authenticateCloudInbox(onAuthorized: () -> Unit, onError: (String) -> Unit) {
        val activity = context as? FragmentActivity
        if (activity == null) {
            onError("Biometric check unavailable on this screen")
            return
        }
        val error = BiometricAuthManager(
            context = context,
            activity = activity,
            onAuthSuccess = onAuthorized
        ).authenticate()
        if (error != null) onError(error)
    }

    override fun copyToClipboard(text: String, sensitive: Boolean, clearAfterSeconds: Int) {
        clipboardViewModel.copyText(
            label = "field_value",
            text = text,
            sensitive = sensitive,
            clearAfterSeconds = clearAfterSeconds
        )
        CopyFeedback.playSuccessTone()
    }

    override fun changePassword(
        oldPassword: String,
        newPassword: String,
        repeatNewPassword: String
    ) {
        fieldViewModel.changePasswordAndRewrapDataKey(
            context = context,
            oldPassword = oldPassword,
            newPassword = newPassword,
            repeatNewPassword = repeatNewPassword
        )
    }
}
