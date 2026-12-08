package com.shary.app.ui.screens.request

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.application.request.RequestDraftFieldAddOutcome
import com.shary.app.application.request.RequestInboxDecisionState
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.interfaces.events.RequestEvent
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.FieldDomain
import com.shary.app.core.domain.models.RequestDomain
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.enums.RequestListMode
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.CloudInboxItem
import com.shary.app.core.variants.UiVariant
import com.shary.app.infrastructure.security.helper.SecurityUtils.hashMessageB64
import com.shary.app.ui.components.SharyModalAction
import com.shary.app.ui.screens.field.components.ChangePasswordDialog
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.screens.request.contract.RequestsAction
import com.shary.app.ui.screens.request.contract.RequestsEffect
import com.shary.app.ui.screens.request.contract.RequestsNavigationTarget
import com.shary.app.ui.screens.request.presentation.RequestsCommandSink
import com.shary.app.ui.screens.request.presentation.RequestsHostGateway
import com.shary.app.ui.screens.request.presentation.RequestsHostUiState
import com.shary.app.ui.screens.request.presentation.RequestsPresenter
import com.shary.app.ui.screens.request.presentation.RequestsStateSource
import com.shary.app.ui.screens.request.utils.AddRequestDialog
import com.shary.app.ui.screens.request.utils.RequestDetailDialog
import com.shary.app.ui.screens.request.utils.RequestInboxReviewDialog
import com.shary.app.ui.screens.request.variants.baseline.BaselineRequestsScreen
import com.shary.app.ui.screens.request.variants.canvas.CanvasRequestsScreen
import com.shary.app.ui.screens.request.variants.console.ConsoleRequestsScreen
import com.shary.app.ui.screens.request.variants.ledger.LedgerRequestsScreen
import com.shary.app.ui.screens.utils.FieldMatchingDialog
import com.shary.app.ui.utils.isOnWifiNetwork
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.utils.BiometricAuthManager
import com.shary.app.viewmodels.communication.CloudViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.field.FieldViewModel
import com.shary.app.viewmodels.request.RequestViewModel
import com.shary.app.viewmodels.user.UserViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Host boundary for the Requests screen.
 *
 * Resolves the Hilt ViewModels once, builds the presenter, renders the shared
 * dialogs and snackbar host, and hands only neutral state/actions to the
 * selected layout variant.
 */
@Composable
fun RequestsHost(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fieldViewModel: FieldViewModel = hiltViewModel()
    val userViewModel: UserViewModel = hiltViewModel()
    val requestViewModel: RequestViewModel = hiltViewModel()
    val cloudViewModel: CloudViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val users by userViewModel.users.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()

    val stateSource = remember(
        fieldViewModel,
        requestViewModel,
        cloudViewModel,
        settingsViewModel
    ) {
        ViewModelRequestsStateSource(
            fieldViewModel = fieldViewModel,
            requestViewModel = requestViewModel,
            cloudViewModel = cloudViewModel,
            settingsViewModel = settingsViewModel
        )
    }
    val commands = remember(fieldViewModel, requestViewModel) {
        ViewModelRequestsCommands(
            fieldViewModel = fieldViewModel,
            requestViewModel = requestViewModel
        )
    }
    val gateway = remember(context, userViewModel, fieldViewModel) {
        AndroidRequestsHostGateway(
            context = context,
            userViewModel = userViewModel,
            fieldViewModel = fieldViewModel
        )
    }
    val presenter = remember(stateSource, commands, gateway, scope) {
        RequestsPresenter(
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
                is RequestsEffect.ShowMessage -> {
                    messageJob?.cancel()
                    messageJob = launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }

                is RequestsEffect.ShowUndoMessage -> {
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

                is RequestsEffect.Navigate -> navigate(navController, effect.target)

                is RequestsEffect.OpenResponseReview -> navController.navigate(
                    Screen.SummaryField.responseRoute(effect.responseRequestId)
                )

                RequestsEffect.Logout -> onLogout()
            }
        }
    }

    DisposableEffect(lifecycleOwner.value) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                autoInboxAttempted = false
            }
        }
        val lifecycle = lifecycleOwner.value.lifecycle
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(settings.autoOpenCloudInboxOnStart, state.cloud.ready) {
        if (settings.autoOpenCloudInboxOnStart && state.cloud.ready && !autoInboxAttempted) {
            autoInboxAttempted = true
            presenter.onAction(RequestsAction.CloudInboxClicked)
        }
    }

    when (LocalUiVariant.current) {
        UiVariant.BASELINE -> BaselineRequestsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.LEDGER -> LedgerRequestsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CANVAS -> CanvasRequestsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CONSOLE -> ConsoleRequestsScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )
    }

    RenderRequestsDialogs(
        hostState = hostState,
        users = users,
        settings = settings,
        presenter = presenter
    )
}

@Composable
private fun RenderRequestsDialogs(
    hostState: RequestsHostUiState,
    users: List<UserDomain>,
    settings: AppSettings,
    presenter: RequestsPresenter
) {
    hostState.detail?.let { detail ->
        RequestDetailDialog(
            request = detail.request,
            mode = detail.mode,
            onDismiss = presenter::dismissDetail,
            matchedFieldCount = detail.matchedFieldCount,
            primaryAction = detail.primaryActionLabel?.let { label ->
                SharyModalAction(
                    label = label,
                    onClick = presenter::openMatchFromDetail
                )
            }
        )
    }

    if (hostState.addRequestVisible) {
        AddRequestDialog(
            onDismiss = presenter::dismissAddRequest,
            onAddRequest = presenter::submitAddRequestedField
        )
    }

    hostState.match?.let { match ->
        FieldMatchingDialog(
            storedFields = match.storedFields,
            requestFields = match.requestFields,
            onDismiss = presenter::dismissMatch,
            onAccept = presenter::submitMatch,
            onAddField = presenter::addStoredField
        )
    }

    if (hostState.inboxVisible) {
        val knownSendersByHash = remember(users) {
            users.associateBy { user -> hashMessageB64(user.email.trim().lowercase()) }
        }
        RequestInboxReviewDialog(
            isLoading = hostState.inboxLoading,
            pendingItems = hostState.inboxItems,
            decisionState = hostState.inboxDecisionState,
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
            onAccept = presenter::acceptInboxItem,
            onReject = presenter::rejectInboxItem,
            onReceiptConsumed = presenter::consumeInboxReceipt,
            onCancel = presenter::dismissInbox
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

private fun navigate(navController: NavHostController, target: RequestsNavigationTarget) {
    when (target) {
        RequestsNavigationTarget.SETTINGS -> navController.navigate(Screen.Settings.route)
        RequestsNavigationTarget.LOGIN_AFTER_PASSWORD_CHANGE ->
            navController.navigate(Screen.Login.routeWithPasswordChanged(true)) {
                popUpTo(Screen.Fields.route) { inclusive = true }
                launchSingleTop = true
            }

        RequestsNavigationTarget.FIELDS_SECTION -> navController.navigate(Screen.Fields.route) {
            launchSingleTop = true
        }

        RequestsNavigationTarget.CONNECTORS_SECTION ->
            navController.navigate(Screen.Connectors.route) {
                launchSingleTop = true
            }

        RequestsNavigationTarget.CONTACTS_SECTION -> navController.navigate(Screen.Users.route) {
            launchSingleTop = true
        }
    }
}

// ------------------------------------------------------------------ adapters

private class ViewModelRequestsStateSource(
    private val fieldViewModel: FieldViewModel,
    private val requestViewModel: RequestViewModel,
    private val cloudViewModel: CloudViewModel,
    private val settingsViewModel: SettingsViewModel
) : RequestsStateSource {
    override val fields: StateFlow<List<FieldDomain>> = fieldViewModel.fields
    override val requestWorkflow: StateFlow<RequestWorkflowState> = requestViewModel.requestWorkflow
    override val draftFields: StateFlow<List<FieldDomain>> = requestViewModel.draftFields
    override val receivedRequests: StateFlow<List<RequestDomain>> =
        requestViewModel.receivedRequests
    override val sentRequests: StateFlow<List<RequestDomain>> = requestViewModel.sentRequests
    override val requestInboxItems: StateFlow<List<CloudInboxItem>> =
        requestViewModel.requestInboxItems
    override val isRequestInboxLoading: StateFlow<Boolean> =
        requestViewModel.isCloudInboxLoading
    override val requestInboxDecisionState: StateFlow<RequestInboxDecisionState> =
        requestViewModel.requestInboxDecisionState
    override val isFieldLoading: StateFlow<Boolean> = fieldViewModel.isLoading
    override val cloudState: StateFlow<CloudState> = cloudViewModel.cloudState
    override val settings: StateFlow<AppSettings> = settingsViewModel.settings
    override val requestEvents: SharedFlow<RequestEvent> = requestViewModel.events
    override val fieldEvents: SharedFlow<FieldEvent> = fieldViewModel.events
}

private class ViewModelRequestsCommands(
    private val fieldViewModel: FieldViewModel,
    private val requestViewModel: RequestViewModel
) : RequestsCommandSink {
    override fun setListMode(mode: RequestListMode) = requestViewModel.setListMode(mode)

    override fun setActiveReceivedRequest(request: RequestDomain): Boolean =
        requestViewModel.setActiveReceivedRequest(request)

    override fun clearActiveReceivedRequest() = requestViewModel.clearActiveReceivedRequest()

    override fun clearDraftFields() = requestViewModel.clearDraftFields()

    override fun restoreDraftFields(fields: List<FieldDomain>) =
        requestViewModel.restoreDraftFields(fields)

    override fun addDraftField(field: FieldDomain): RequestDraftFieldAddOutcome =
        requestViewModel.addDraftField(field)

    override fun addField(field: FieldDomain) = fieldViewModel.addField(field)

    override fun clearFieldSelection() = fieldViewModel.clearSelectedFields()

    override suspend fun prepareResponse(fields: List<FieldDomain>): String? =
        requestViewModel.prepareResponse(fields)

    override fun loadRequestInbox(email: String) = requestViewModel.loadRequestInbox(email)

    override fun acceptRequestInboxItem(email: String, item: CloudInboxItem) =
        requestViewModel.acceptRequestInboxItem(email, item)

    override fun rejectRequestInboxItem(email: String, item: CloudInboxItem) =
        requestViewModel.rejectRequestInboxItem(email, item)

    override fun consumeRequestInboxDecisionReceipt() =
        requestViewModel.consumeRequestInboxDecisionReceipt()
}

private class AndroidRequestsHostGateway(
    private val context: Context,
    private val userViewModel: UserViewModel,
    private val fieldViewModel: FieldViewModel
) : RequestsHostGateway {
    override fun ownerEmail(): String = userViewModel.getOwner().email

    override fun isOnWifi(): Boolean = isOnWifiNetwork(context)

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
