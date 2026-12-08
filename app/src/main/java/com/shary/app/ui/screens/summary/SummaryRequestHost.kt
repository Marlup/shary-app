package com.shary.app.ui.screens.summary

import CloudEvent
import android.content.Context
import android.content.Intent
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.cloud.CloudDeliverySummary
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.summary.contract.SummaryEffect
import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.presentation.SummaryReviewPresenter
import com.shary.app.ui.screens.summary.presentation.summaryRequestReviewPresenter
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
import com.shary.app.viewmodels.request.RequestViewModel
import com.shary.app.viewmodels.user.UserViewModel

/**
 * Host boundary for the outgoing-request review screen.
 *
 * Shares the review contract with [SummaryFieldHost]; only draft resolution,
 * send command, and post-send cleanup differ.
 */
@Composable
internal fun SummaryRequestHost(
    navController: NavHostController,
    draftRequestId: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val emailViewModel: EmailViewModel = hiltViewModel()
    val cloudViewModel: CloudViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val requestViewModel: RequestViewModel = hiltViewModel()
    val userViewModel: UserViewModel = hiltViewModel()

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
    val presenter = remember(source, gateway, draftRequestId, scope) {
        summaryRequestReviewPresenter(
            source = source,
            gateway = gateway,
            draftRequestId = draftRequestId,
            draftFields = requestViewModel::getDraftFields,
            scope = scope
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val submitter = remember(
        context,
        emailViewModel,
        cloudViewModel,
        settingsViewModel,
        requestViewModel,
        userViewModel,
        navController,
        presenter,
        snackbarHostState
    ) {
        SummaryRequestSubmitter(
            context = context,
            emailViewModel = emailViewModel,
            cloudViewModel = cloudViewModel,
            settingsViewModel = settingsViewModel,
            requestViewModel = requestViewModel,
            userViewModel = userViewModel,
            navController = navController,
            presenter = presenter,
            snackbarHostState = snackbarHostState
        )
    }

    val snapshot by presenter.snapshot.collectAsState()
    val emailShareState by emailViewModel.shareState.collectAsState()

    LaunchedEffect(presenter, snackbarHostState) {
        presenter.effects.collect { effect ->
            when (effect) {
                is SummaryEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                SummaryEffect.NavigateBack -> navController.popBackStack()
                SummaryEffect.SubmitPrimary -> submitter.submit()
            }
        }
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

    LaunchedEffect(snapshot.payload.requestId) {
        val requestId = snapshot.payload.requestId
        if (requestId.isNotBlank()) cloudViewModel.restoreRequestDelivery(requestId)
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
 * Executes the outgoing-request transport action. Host-side by design so
 * variants never touch ViewModels or sharing.
 */
private class SummaryRequestSubmitter(
    private val context: Context,
    private val emailViewModel: EmailViewModel,
    private val cloudViewModel: CloudViewModel,
    private val settingsViewModel: SettingsViewModel,
    private val requestViewModel: RequestViewModel,
    private val userViewModel: UserViewModel,
    private val navController: NavHostController,
    private val presenter: SummaryReviewPresenter,
    private val snackbarHostState: SnackbarHostState
) {
    suspend fun submit() {
        val payload = presenter.snapshot.value.payload
        if (payload.selectedMethod == SummaryMethodKind.EMAIL) {
            emailViewModel.sendRequest(payload.fields, payload.recipients)
            return
        }

        val receipt = (cloudViewModel.deliveryState.value as? CloudDeliveryState.Receipt)?.receipt
        if (receipt?.summary == CloudDeliverySummary.SENT) {
            requestViewModel.removeDraftFields()
            userViewModel.clearSelectedUsers()
            cloudViewModel.resetDeliveryState()
            navController.popBackStack()
            return
        }

        val settings = settingsViewModel.settings.value
        if (settings.wifiOnlyCloudSync && !isOnWifiNetwork(context)) {
            snackbarHostState.showSnackbar("Wi-Fi only sync is enabled. Connect to Wi-Fi to continue.")
            return
        }
        val owner = userViewModel.getOwner()
        if (owner.email.isBlank()) {
            snackbarHostState.showSnackbar("Owner email unavailable. Sign in again.")
            return
        }
        AppLogger.info("SummaryRequestScreen", "event=send_request_to_cloud")
        val requestId = payload.requestId
        if (receipt == null) {
            cloudViewModel.uploadRequest(
                fields = payload.fields,
                owner = owner,
                recipients = payload.recipients,
                requestId = requestId,
                expiryDays = settings.defaultCloudExpiryDays
            )
        } else {
            cloudViewModel.retryFailedRequest(
                fields = payload.fields,
                owner = owner,
                recipients = payload.recipients,
                requestId = requestId,
                expiryDays = settings.defaultCloudExpiryDays
            )
        }
    }
}
