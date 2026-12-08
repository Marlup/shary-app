package com.shary.app.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.shary.app.BuildConfig
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.screens.settings.contract.SettingsAction
import com.shary.app.ui.screens.settings.contract.SettingsChoiceGroup
import com.shary.app.ui.screens.settings.contract.SettingsToggle
import com.shary.app.ui.screens.settings.presentation.SettingsScreenInput
import com.shary.app.ui.screens.settings.presentation.buildSettingsUiState
import com.shary.app.ui.screens.settings.variants.baseline.BaselineSettingsScreen
import com.shary.app.ui.screens.settings.variants.canvas.CanvasSettingsScreen
import com.shary.app.ui.screens.settings.variants.console.ConsoleSettingsScreen
import com.shary.app.ui.screens.settings.variants.ledger.LedgerSettingsScreen
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.viewmodels.configuration.SettingsViewModel
import com.shary.app.viewmodels.configuration.VaultTransferMode
import com.shary.app.viewmodels.user.UserViewModel
import com.shary.app.viewmodels.variants.UiVariantViewModel
import java.time.LocalDate

/**
 * Host boundary for the Settings screen.
 *
 * Resolves the Hilt ViewModels, owns dialogs, launchers, clipboard access,
 * navigation, and the debug variant lab, then projects persisted state into the
 * neutral [com.shary.app.ui.screens.settings.contract.SettingsUiState] contract.
 * Layouts receive only that state and dispatch neutral actions.
 */
@Composable
internal fun SettingsHost(navController: NavHostController) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val userViewModel: UserViewModel = hiltViewModel()
    val variantViewModel: UiVariantViewModel = hiltViewModel()

    val settings by settingsViewModel.settings.collectAsState()
    val transfer by settingsViewModel.vaultTransfer.collectAsState()
    val accountDeletion by settingsViewModel.accountDeletion.collectAsState()
    val recoverySecret by settingsViewModel.recoverySecret.collectAsState()
    val recoveryRotation by settingsViewModel.recoveryRotation.collectAsState()
    val uiVariant by variantViewModel.variant.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) settingsViewModel.exportTo(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) settingsViewModel.inspectImport(uri)
    }

    val ownerEmail = userViewModel.getOwner().email.trim()
    val state = buildSettingsUiState(
        SettingsScreenInput(
            settings = settings,
            ownerEmail = ownerEmail,
            transfer = transfer,
            accountDeletion = accountDeletion,
            recoverySecret = recoverySecret,
            recoveryRotation = recoveryRotation,
            showVariantLab = BuildConfig.DEBUG
        )
    )

    val onAction: (SettingsAction) -> Unit = { action ->
        when (action) {
            SettingsAction.Back -> navController.popBackStack()

            SettingsAction.OpenConnectors ->
                navController.navigate(Screen.Connectors.route)

            SettingsAction.BeginExport -> settingsViewModel.beginExport()

            SettingsAction.BeginImport -> settingsViewModel.beginImport()

            SettingsAction.RevealRecoverySecret ->
                settingsViewModel.revealRecoverySecret()

            SettingsAction.HideRecoverySecret ->
                settingsViewModel.hideRecoverySecret()

            SettingsAction.CopyRecoverySecret -> clipboardManager.setText(
                AnnotatedString(settingsViewModel.recoverySecret.value)
            )

            SettingsAction.BeginRecoveryRotation ->
                settingsViewModel.beginRecoveryRotation()

            SettingsAction.BeginAccountDeletion ->
                settingsViewModel.beginAccountDeletion()

            is SettingsAction.SetToggle -> settingsViewModel.applyToggle(
                toggle = action.toggle,
                enabled = action.enabled
            )

            is SettingsAction.SelectChoice -> settingsViewModel.applyChoice(
                group = action.group,
                value = action.value
            )
        }
    }

    val labSlot: @Composable () -> Unit = {
        if (BuildConfig.DEBUG) {
            VariantLabSection(
                selected = uiVariant,
                onSelect = variantViewModel::select
            )
        }
    }

    when (LocalUiVariant.current) {
        UiVariant.BASELINE -> BaselineSettingsScreen(
            state = state,
            onAction = onAction,
            labSlot = labSlot
        )

        UiVariant.LEDGER -> LedgerSettingsScreen(
            state = state,
            onAction = onAction,
            labSlot = labSlot
        )

        UiVariant.CANVAS -> CanvasSettingsScreen(
            state = state,
            onAction = onAction,
            labSlot = labSlot
        )

        UiVariant.CONSOLE -> ConsoleSettingsScreen(
            state = state,
            onAction = onAction,
            labSlot = labSlot
        )
    }

    VaultPassphraseDialog(
        state = transfer,
        onPassphraseChange = settingsViewModel::updatePassphrase,
        onConfirmPassphraseChange = settingsViewModel::updateConfirmPassphrase,
        onDismiss = settingsViewModel::cancelTransfer,
        onContinue = {
            when (transfer.mode) {
                VaultTransferMode.EXPORT -> {
                    if (settingsViewModel.validateExportPassphrase()) {
                        exportLauncher.launch(
                            "shary-vault-${LocalDate.now()}.sharyvault"
                        )
                    }
                }

                VaultTransferMode.IMPORT -> {
                    if (settingsViewModel.validateImportPassphrase()) {
                        importLauncher.launch(arrayOf("*/*"))
                    }
                }

                else -> Unit
            }
        }
    )

    VaultImportPreviewDialog(
        state = transfer,
        onDismiss = settingsViewModel::cancelTransfer,
        onConfirm = settingsViewModel::confirmImport
    )

    DeleteCloudAccountDialog(
        state = accountDeletion,
        onDismiss = settingsViewModel::cancelAccountDeletion,
        onConfirm = { settingsViewModel.confirmAccountDeletion(context) }
    )

    RecoveryRotationDialog(
        state = recoveryRotation,
        onPasswordChange = settingsViewModel::updateRecoveryRotationPassword,
        onSecretChange = settingsViewModel::updateRecoveryRotationSecret,
        onDismiss = settingsViewModel::cancelRecoveryRotation,
        onConfirm = { settingsViewModel.confirmRecoveryRotation(context) }
    )
}

private fun SettingsViewModel.applyToggle(toggle: SettingsToggle, enabled: Boolean) {
    when (toggle) {
        SettingsToggle.RememberEmailAtLogin -> setRememberEmailAtLogin(enabled)
        SettingsToggle.AutoOpenCloudInboxOnStart -> setAutoOpenCloudInboxOnStart(enabled)
        SettingsToggle.FriendlySenderLabels -> setShowFriendlySenderIdentity(enabled)
        SettingsToggle.BiometricCloudInbox -> setRequireBiometricForCloudInbox(enabled)
        SettingsToggle.CompactListMode -> setCompactListMode(enabled)
        SettingsToggle.WifiOnlyCloudSync -> setWifiOnlyCloudSync(enabled)
    }
}

private fun SettingsViewModel.applyChoice(group: SettingsChoiceGroup, value: Int) {
    when (group) {
        SettingsChoiceGroup.CloudExpiryDays -> setDefaultCloudExpiryDays(value)
        SettingsChoiceGroup.CopyLongPressMillis -> setCopyLongPressMillis(value)
        SettingsChoiceGroup.ClipboardAutoClearSeconds -> setClipboardAutoClearSeconds(value)
    }
}
