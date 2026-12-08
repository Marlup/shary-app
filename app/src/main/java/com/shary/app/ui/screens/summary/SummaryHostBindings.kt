package com.shary.app.ui.screens.summary

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.shary.app.application.cloud.CloudDeliveryState
import com.shary.app.application.email.EmailShareState
import com.shary.app.core.domain.interfaces.states.CloudState
import com.shary.app.core.domain.models.RequestWorkflowState
import com.shary.app.core.domain.models.UserDomain
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.ui.screens.summary.presentation.SummaryHostGateway
import com.shary.app.ui.screens.summary.presentation.SummaryStateSource
import com.shary.app.utils.BiometricAuthManager
import com.shary.app.viewmodels.communication.CloudViewModel
import com.shary.app.viewmodels.communication.EmailViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.request.RequestViewModel
import com.shary.app.viewmodels.user.UserViewModel
import kotlinx.coroutines.flow.StateFlow

/**
 * Host-layer adapters that connect Hilt ViewModels to the neutral review
 * contract. Variants never see these types.
 */
internal class SummaryStateSourceAdapter(
    private val userViewModel: UserViewModel,
    private val requestViewModel: RequestViewModel,
    private val cloudViewModel: CloudViewModel,
    private val emailViewModel: EmailViewModel,
    private val settingsViewModel: SettingsViewModel
) : SummaryStateSource {
    override val users: StateFlow<List<UserDomain>> = userViewModel.users
    override val workflow: StateFlow<RequestWorkflowState> = requestViewModel.requestWorkflow
    override val emailShareState: StateFlow<EmailShareState> = emailViewModel.shareState
    override val cloudDeliveryState: StateFlow<CloudDeliveryState> = cloudViewModel.deliveryState
    override val cloudLoading: StateFlow<Boolean> = cloudViewModel.isLoading
    override val cloudState: StateFlow<CloudState> = cloudViewModel.cloudState
    override val settings: StateFlow<AppSettings> = settingsViewModel.settings
}

internal class AndroidSummaryHostGateway(
    private val context: Context
) : SummaryHostGateway {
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
}
