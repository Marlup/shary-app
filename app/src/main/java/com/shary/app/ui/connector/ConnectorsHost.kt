package com.shary.app.ui.connector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.shary.app.BuildConfig
import com.shary.app.core.domain.interfaces.events.FieldEvent
import com.shary.app.core.domain.types.valueobjects.ConnectorAuditEvent
import com.shary.app.core.domain.types.valueobjects.ConnectorClient
import com.shary.app.ui.components.PrimaryTabOverflowMenu
import com.shary.app.ui.components.SectionTab
import com.shary.app.ui.components.SharySectionNavigationBar
import com.shary.app.ui.connector.presentation.ConnectorsCommandSink
import com.shary.app.ui.connector.presentation.ConnectorsPresenter
import com.shary.app.ui.connector.presentation.ConnectorsStateSource
import com.shary.app.ui.screens.field.components.ChangePasswordDialog
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.variants.LocalVariantRenderers
import com.shary.app.viewmodels.configuration.ConnectorSettingsViewModel
import com.shary.app.viewmodels.field.FieldViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Host boundary for the Connectors screen.
 *
 * Resolves the Hilt ViewModels once, owns the screen chrome (top bar, section
 * navigation, snackbar), the password dialog, and the field-password event
 * collection. It hands only neutral [com.shary.app.ui.connector.contract.ConnectorsUiState]
 * and actions to the selected layout variant.
 *
 * Variants render only the connector list/status/audit surfaces; every dialog,
 * navigation call, and business action stays here so the OAuth/approval dialogs
 * in `MainActivity` and the existing navigation signatures are untouched.
 */
@Composable
fun ConnectorsHost(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    val connectorSettingsViewModel: ConnectorSettingsViewModel = hiltViewModel()
    val fieldViewModel: FieldViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()

    val snackbarHostState = remember { SnackbarHostState() }

    val source = remember(connectorSettingsViewModel, scope) {
        ViewModelConnectorsStateSource(connectorSettingsViewModel, scope)
    }
    val commands = remember(connectorSettingsViewModel) {
        ViewModelConnectorsCommands(connectorSettingsViewModel)
    }
    val presenter = remember(source, commands) {
        ConnectorsPresenter(
            source = source,
            commands = commands,
            endpoint = BuildConfig.SHARY_MCP_BASE_URL,
            scope = scope
        )
    }
    val state by presenter.state.collectAsState()

    var openChangePasswordDialog by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        fieldViewModel.events.collect { event ->
            when (event) {
                FieldEvent.PasswordChanged -> {
                    openChangePasswordDialog = false
                    navController.navigate(Screen.Login.routeWithPasswordChanged(true)) {
                        popUpTo(Screen.Fields.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                is FieldEvent.Error -> {
                    if (openChangePasswordDialog) {
                        snackbarMessage = event.throwable.message ?: "Unable to change password"
                    }
                }
                else -> Unit
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            ConnectorsTopBar(
                statusLine = state.statusLine,
                onOpenSettings = { navController.navigate(Screen.Settings.route) },
                onChangePassword = { openChangePasswordDialog = true },
                onLogout = {
                    fieldViewModel.clearSelectedFields()
                    onLogout()
                }
            )
        },
        bottomBar = {
            SharySectionNavigationBar(
                currentTab = SectionTab.CONNECT,
                onTabSelected = { tab ->
                    when (tab) {
                        SectionTab.FIELDS -> navController.navigate(Screen.Fields.route) {
                            launchSingleTop = true
                        }
                        SectionTab.CONNECT -> Unit
                        SectionTab.USERS -> navController.navigate(Screen.Users.route) {
                            launchSingleTop = true
                        }
                        SectionTab.REQUESTS -> navController.navigate(Screen.Requests.route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LocalVariantRenderers.current.connectors(
                state = state,
                onAction = presenter::onAction
            )
        }
    }

    if (openChangePasswordDialog) {
        val isLoading by fieldViewModel.isLoading.collectAsState()
        ChangePasswordDialog(
            isLoading = isLoading,
            onDismiss = { openChangePasswordDialog = false },
            onAccept = { oldPassword, newPassword, repeatNewPassword ->
                fieldViewModel.changePasswordAndRewrapDataKey(
                    context = navController.context,
                    oldPassword = oldPassword,
                    newPassword = newPassword,
                    repeatNewPassword = repeatNewPassword
                )
            }
        )
    }
}

/**
 * Connect uses the same header geometry as the other primary tabs: the page
 * background runs edge to edge, the title/status sit at the variant type scale,
 * and the overflow trigger is a borderless icon instead of a filled pill.
 */
@Composable
private fun ConnectorsTopBar(
    statusLine: String,
    onOpenSettings: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Connect",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = statusLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            PrimaryTabOverflowMenu(
                onOpenSettings = onOpenSettings,
                onChangePassword = onChangePassword,
                onLogout = onLogout,
                iconContainerColor = Color.Transparent,
                iconContentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private class ViewModelConnectorsStateSource(
    private val viewModel: ConnectorSettingsViewModel,
    scope: CoroutineScope
) : ConnectorsStateSource {
    override val clients: StateFlow<List<ConnectorClient>> = viewModel.connectorClients
    override val auditEvents: StateFlow<List<ConnectorAuditEvent>> = viewModel.connectorAuditEvents
    override val pendingApprovalCount: StateFlow<Int> = viewModel.pendingOperations
        .map { it.size }
        .stateIn(scope, SharingStarted.Eagerly, viewModel.pendingOperations.value.size)
    override val renewalRequiredCount: StateFlow<Int> = viewModel.renewalRequired
        .map { it.size }
        .stateIn(scope, SharingStarted.Eagerly, viewModel.renewalRequired.value.size)
    override val mcpEnabled: StateFlow<Boolean> = viewModel.mcpEnabled
    override val message: StateFlow<String?> = viewModel.connectorMessage
}

private class ViewModelConnectorsCommands(
    private val viewModel: ConnectorSettingsViewModel
) : ConnectorsCommandSink {
    override fun setMcpEnabled(enabled: Boolean) = viewModel.setMcpEnabled(enabled)
    override fun revokeConnector(clientId: String) = viewModel.revokeConnector(clientId)
    override fun revokeAllConnectors() = viewModel.revokeAllConnectors()
}
