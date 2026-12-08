package com.shary.app.ui.screens.summary

import CloudEvent
import android.content.Context
import android.content.Intent
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.interfaces.events.RequestEvent
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.summary.contract.SummaryEffect
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryUiState
import com.shary.app.ui.screens.summary.presentation.SummaryReviewPresenter
import com.shary.app.ui.screens.summary.presentation.summaryFieldReviewPresenter
import com.shary.app.ui.screens.summary.variants.baseline.BaselineSummaryScreen
import com.shary.app.ui.screens.summary.variants.canvas.CanvasSummaryScreen
import com.shary.app.ui.screens.summary.variants.console.ConsoleSummaryScreen
import com.shary.app.ui.screens.summary.variants.ledger.LedgerSummaryScreen
import com.shary.app.ui.screens.utils.cloudErrorMessage
import com.shary.app.ui.utils.isOnWifiNetwork
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.utils.log.AppLogger
import com.shary.app.viewmodels.communication.CloudViewModel
import com.shary.app.viewmodels.communication.EmailViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.field.FieldViewModel
import com.shary.app.viewmodels.request.RequestViewModel
import com.shary.app.viewmodels.user.UserViewModel

/**
 * Host boundary for the field-value review screen.
 *
 * Resolves the Hilt ViewModels, builds the presenter, owns snackbars, lifecycle,
 * biometrics, the email share chooser, and transport submission. Layouts receive
 * only [SummaryUiState] and dispatch neutral actions.
 */
@Composable
internal fun SummaryFieldHost(
    navController: NavHostController,
    responseRequestId: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val emailViewModel: EmailViewModel = hiltViewModel()
    val cloudViewModel: CloudViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val fieldViewModel: FieldViewModel = hiltViewModel()
    val requestViewModel: RequestViewModel = hiltViewModel()
    val userViewModel: UserViewModel = hiltViewModel()

    val cachedFields = remember { fieldViewModel.getCachedFields() }
    val cachedRecipients = remember { userViewModel.getCachedUsers() }
    val source = remember(
        userViewModel,
        requestViewModel,
        cloudViewModel,
        emailViewModel,
        settingsViewModel
    ) {
        SummaryStateSourceAdapter(
            userViewModel = userViewModel,
            requestViewModel = requestViewModel,
            cloudViewModel = cloudViewModel,
            emailViewModel = emailViewModel,
            settingsViewModel = settingsViewModel
        )
    }
    val gateway = remember(context) { AndroidSummaryHostGateway(context) }
    val presenter = remember(source, gateway, cachedFields, cachedRecipients, responseRequestId, scope) {
        summaryFieldReviewPresenter(
            source = source,
            fields = fieldViewModel.fields,
            gateway = gateway,
            cachedFields = cachedFields,
            cachedRecipients = cachedRecipients,
            responseRequestId = responseRequestId,
            scope = scope
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val submitter = remember(
        context,
        emailViewModel,
        cloudViewModel,
        settingsViewModel,
        fieldViewModel,
        requestViewModel,
        userViewModel,
        navController,
        presenter,
        snackbarHostState
    ) {
        SummaryFieldSubmitter(
            context = context,
            emailViewModel = emailViewModel,
            cloudViewModel = cloudViewModel,
            settingsViewModel = settingsViewModel,
            fieldViewModel = fieldViewModel,
            requestViewModel = requestViewModel,
            userViewModel = userViewModel,
            navController = navController,
            presenter = presenter,
            snackbarHostState = snackbarHostState
        )
    }

    val snapshot by presenter.snapshot.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val emailShareState by emailViewModel.shareState.collectAsState()
    val cloudDeliveryState by cloudViewModel.deliveryState.collectAsState()
    val workflowRestoreComplete by requestViewModel.isWorkflowRestoreComplete.collectAsState()
    val cloudReceipt = (cloudDeliveryState as? CloudDeliveryState.Receipt)?.receipt

    LaunchedEffect(presenter, snackbarHostState) {
        presenter.effects.collect { effect ->
            when (effect) {
                is SummaryEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                SummaryEffect.NavigateBack -> navController.popBackStack()
                SummaryEffect.SubmitPrimary -> submitter.submit()
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                presenter.onScreenStopped()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(snapshot.state.sensitive.hasSensitiveFields) {
        if (snapshot.state.sensitive.hasSensitiveFields) presenter.requestSensitiveAccess()
    }

    LaunchedEffect(emailShareState) {
        val preparedState = emailShareState as? EmailShareState.Prepared ?: return@LaunchedEffect
        val attachmentId = preparedState.lease.attachmentId
        val prepared = emailViewModel.claimPreparedShare(attachmentId) ?: return@LaunchedEffect
        try {
            context.startActivity(Intent.createChooser(prepared.intent, "Choose sharing app"))
            emailViewModel.onShareSheetOpened(attachmentId)
        } catch (error: Throwable) {
            emailViewModel.onChooserLaunchFailed(attachmentId, error)
        }
    }

    LaunchedEffect(responseRequestId) {
        responseRequestId?.let(cloudViewModel::restoreResponseDelivery)
    }

    LaunchedEffect(Unit) {
        cloudViewModel.events.collect { event ->
            when (event) {
                is CloudEvent.Error -> {
                    snackbarHostState.showSnackbar(cloudErrorMessage(event.throwable))
                }

                else -> Unit
            }
        }
    }

    LaunchedEffect(Unit) {
        emailViewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        requestViewModel.events.collect { event ->
            if (event is RequestEvent.ResponseStatusUpdateFailed) {
                presenter.onResponseStatusUpdateFailed()
                snackbarHostState.showSnackbar(
                    "Data was sent, but request history could not be updated: " +
                        (event.throwable.message ?: "unknown error")
                )
            }
        }
    }

    LaunchedEffect(cloudReceipt, responseRequestId, snapshot.responseCompleted) {
        if (
            cloudReceipt?.summary == CloudDeliverySummary.SENT &&
            responseRequestId != null &&
            !snapshot.responseCompleted
        ) {
            presenter.onResponseStatusRetryRequested()
            requestViewModel.markActiveReceivedRequestAsResponded(responseRequestId)
        }
    }

    LaunchedEffect(snapshot.responseStateMissing, workflowRestoreComplete) {
        if (snapshot.responseStateMissing && workflowRestoreComplete) {
            snackbarHostState.showSnackbar(
                "This response draft is no longer available. Return to Requests and select it again."
            )
        }
    }

    val state = snapshot.state
    when (LocalUiVariant.current) {
        UiVariant.BASELINE -> BaselineSummaryScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.LEDGER -> LedgerSummaryScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CANVAS -> CanvasSummaryScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )

        UiVariant.CONSOLE -> ConsoleSummaryScreen(
            state = state,
            onAction = presenter::onAction,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        )
    }
}

/**
 * Executes the field-review transport action. This stays host-side so variants
 * never touch ViewModels, clipboard, or sharing.
 */
private class SummaryFieldSubmitter(
    private val context: Context,
    private val emailViewModel: EmailViewModel,
    private val cloudViewModel: CloudViewModel,
    private val settingsViewModel: SettingsViewModel,
    private val fieldViewModel: FieldViewModel,
    private val requestViewModel: RequestViewModel,
    private val userViewModel: UserViewModel,
    private val navController: NavHostController,
    private val presenter: SummaryReviewPresenter,
    private val snackbarHostState: SnackbarHostState
) {
    suspend fun submit() {
        val snapshot = presenter.snapshot.value
        val payload = snapshot.payload
        if (payload.selectedMethod == SummaryMethodKind.EMAIL) {
            emailViewModel.sendResponse(payload.fields, payload.recipients)
            return
        }

        val receipt = (cloudViewModel.deliveryState.value as? CloudDeliveryState.Receipt)?.receipt
        val responseRequestId = payload.responseRequestId
        if (receipt?.summary == CloudDeliverySummary.SENT) {
            if (responseRequestId != null && !snapshot.responseCompleted) {
                presenter.onResponseStatusRetryRequested()
                requestViewModel.markActiveReceivedRequestAsResponded(responseRequestId)
                return
            }
            if (responseRequestId == null) {
                fieldViewModel.clearSelectedFields()
                userViewModel.clearSelectedUsers()
            } else {
                requestViewModel.clearActiveReceivedRequest()
            }
            cloudViewModel.resetDeliveryState()
            navController.popBackStack()
            return
        }

        val settings = settingsViewModel.settings.value
        if (settings.wifiOnlyCloudSync && !isOnWifiNetwork(context)) {
            snackbar("Wi-Fi only sync is enabled. Connect to Wi-Fi to continue.")
            return
        }
        val owner = userViewModel.getOwner()
        if (owner.email.isBlank()) {
            snackbar("Owner email unavailable. Sign in again.")
            return
        }
        AppLogger.info("SummaryFieldScreen", "event=send_to_cloud")
        if (receipt == null) {
            cloudViewModel.uploadData(
                fields = payload.fields,
                owner = owner,
                recipients = payload.recipients,
                expiryDays = settings.defaultCloudExpiryDays,
                responseRequestId = responseRequestId
            )
        } else {
            cloudViewModel.retryFailedData(
                fields = payload.fields,
                owner = owner,
                recipients = payload.recipients,
                expiryDays = settings.defaultCloudExpiryDays,
                responseRequestId = responseRequestId
            )
        }
    }

    private suspend fun snackbar(message: String) {
        snackbarHostState.showSnackbar(message)
    }
}
