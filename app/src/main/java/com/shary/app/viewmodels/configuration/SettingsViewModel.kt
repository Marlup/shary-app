package com.shary.app.viewmodels.configuration

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shary.app.application.backup.VaultBackupManager
import com.shary.app.application.security.RotateRecoverySecretUseCase
import com.shary.app.core.domain.interfaces.repositories.SettingsRepository
import com.shary.app.core.domain.interfaces.security.AuthenticationService
import com.shary.app.core.domain.interfaces.services.CloudService
import com.shary.app.core.domain.security.PassphrasePolicy
import com.shary.app.core.domain.types.valueobjects.AppSettings
import com.shary.app.core.domain.types.valueobjects.VaultBackupPreview
import com.shary.app.infrastructure.security.backup.VaultBackupFormatException
import com.shary.app.infrastructure.security.backup.VaultBackupWrongPassphraseException
import com.shary.app.infrastructure.services.backup.VaultBackupFileService
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultTransferMode {
    EXPORT,
    IMPORT,
    IMPORT_PREVIEW
}

data class VaultTransferUiState(
    val mode: VaultTransferMode? = null,
    val passphrase: String = "",
    val confirmPassphrase: String = "",
    val preview: VaultBackupPreview? = null,
    val isBusy: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

data class AccountDeletionUiState(
    val isConfirming: Boolean = false,
    val isBusy: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

data class RecoveryRotationUiState(
    val isConfirming: Boolean = false,
    val currentPassword: String = "",
    val currentSecret: String = "",
    val isBusy: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val vaultBackupManager: VaultBackupManager,
    private val vaultBackupFileService: VaultBackupFileService,
    private val cloudService: CloudService,
    private val authenticationService: AuthenticationService,
    private val rotateRecoverySecret: RotateRecoverySecretUseCase
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppSettings()
    )

    private val _vaultTransfer = MutableStateFlow(VaultTransferUiState())
    val vaultTransfer: StateFlow<VaultTransferUiState> = _vaultTransfer.asStateFlow()

    private val _accountDeletion = MutableStateFlow(AccountDeletionUiState())
    val accountDeletion: StateFlow<AccountDeletionUiState> = _accountDeletion.asStateFlow()

    private val _recoveryRotation = MutableStateFlow(RecoveryRotationUiState())
    val recoveryRotation: StateFlow<RecoveryRotationUiState> = _recoveryRotation.asStateFlow()

    private val _recoverySecret = MutableStateFlow("")
    val recoverySecret: StateFlow<String> = _recoverySecret.asStateFlow()

    fun revealRecoverySecret() {
        _recoverySecret.value = authenticationService.getRecoverySecretB64()
    }

    fun hideRecoverySecret() {
        _recoverySecret.value = ""
    }

    fun beginRecoveryRotation() {
        _recoveryRotation.value = RecoveryRotationUiState(isConfirming = true)
    }

    fun cancelRecoveryRotation() {
        if (_recoveryRotation.value.isBusy) return
        _recoveryRotation.value = RecoveryRotationUiState()
    }

    fun updateRecoveryRotationPassword(value: String) {
        _recoveryRotation.value = _recoveryRotation.value.copy(
            currentPassword = value,
            error = null
        )
    }

    fun updateRecoveryRotationSecret(value: String) {
        _recoveryRotation.value = _recoveryRotation.value.copy(
            currentSecret = value.trim(),
            error = null
        )
    }

    fun confirmRecoveryRotation(context: Context) {
        val state = _recoveryRotation.value
        if (state.isBusy) return
        val validationError = when {
            state.currentPassword.isBlank() -> "Enter the current password."
            state.currentSecret.isBlank() -> "Enter the current recovery secret."
            else -> null
        }
        if (validationError != null) {
            _recoveryRotation.value = state.copy(error = validationError)
            return
        }

        _recoveryRotation.value = state.copy(isBusy = true, error = null)
        viewModelScope.launch {
            rotateRecoverySecret(
                context = context,
                currentPassword = state.currentPassword,
                currentSecretB64 = state.currentSecret
            ).onSuccess { newSecret ->
                _recoverySecret.value = newSecret
                _recoveryRotation.value = RecoveryRotationUiState(
                    message = "Recovery secret rotated. Store the new secret now."
                )
            }.onFailure { error ->
                _recoveryRotation.value = state.copy(
                    isBusy = false,
                    error = error.message ?: "Recovery secret rotation failed."
                )
            }
        }
    }

    fun dismissRecoveryRotationMessage() {
        if (_recoveryRotation.value.isConfirming) return
        _recoveryRotation.value = RecoveryRotationUiState()
    }

    fun setRememberEmailAtLogin(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setRememberEmailAtLogin(enabled) }
    }

    fun rememberEmailIfEnabled(email: String) {
        viewModelScope.launch { settingsRepository.saveRememberedEmail(email) }
    }

    fun clearRememberedEmail() {
        viewModelScope.launch { settingsRepository.clearRememberedEmail() }
    }

    fun setMcpEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMcpEnabled(enabled) }
    }

    fun setAutoOpenCloudInboxOnStart(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoOpenCloudInboxOnStart(enabled) }
    }

    fun setDefaultCloudExpiryDays(days: Int) {
        viewModelScope.launch { settingsRepository.setDefaultCloudExpiryDays(days) }
    }

    fun setShowFriendlySenderIdentity(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowFriendlySenderIdentity(enabled) }
    }

    fun setRequireBiometricForCloudInbox(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setRequireBiometricForCloudInbox(enabled) }
    }

    fun setCompactListMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCompactListMode(enabled) }
    }

    fun setWifiOnlyCloudSync(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWifiOnlyCloudSync(enabled) }
    }

    fun setCopyLongPressMillis(milliseconds: Int) {
        viewModelScope.launch { settingsRepository.setCopyLongPressMillis(milliseconds) }
    }

    fun setClipboardAutoClearSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setClipboardAutoClearSeconds(seconds) }
    }

    fun beginExport() {
        _vaultTransfer.value = VaultTransferUiState(mode = VaultTransferMode.EXPORT)
    }

    fun beginImport() {
        _vaultTransfer.value = VaultTransferUiState(mode = VaultTransferMode.IMPORT)
    }

    fun updatePassphrase(value: String) {
        _vaultTransfer.value = _vaultTransfer.value.copy(
            passphrase = value,
            error = null
        )
    }

    fun updateConfirmPassphrase(value: String) {
        _vaultTransfer.value = _vaultTransfer.value.copy(
            confirmPassphrase = value,
            error = null
        )
    }

    fun validateExportPassphrase(): Boolean {
        val state = _vaultTransfer.value
        val policy = PassphrasePolicy.evaluate(state.passphrase)
        val error = when {
            !policy.isValid -> policy.message
            state.passphrase != state.confirmPassphrase ->
                "The passphrases do not match."
            else -> null
        }
        if (error != null) {
            _vaultTransfer.value = state.copy(error = error)
            return false
        }
        _vaultTransfer.value = state.copy(error = null)
        return true
    }

    fun validateImportPassphrase(): Boolean {
        val state = _vaultTransfer.value
        if (state.passphrase.isBlank()) {
            _vaultTransfer.value = state.copy(error = "Enter the backup passphrase.")
            return false
        }
        _vaultTransfer.value = state.copy(error = null)
        return true
    }

    fun exportTo(uri: Uri) {
        val state = _vaultTransfer.value
        if (state.isBusy || state.mode != VaultTransferMode.EXPORT) return
        if (!validateExportPassphrase()) return

        val passphrase = _vaultTransfer.value.passphrase.toCharArray()
        _vaultTransfer.value = _vaultTransfer.value.copy(isBusy = true, error = null)
        viewModelScope.launch {
            try {
                val bytes = vaultBackupManager.export(passphrase)
                vaultBackupFileService.write(uri, bytes)
                _vaultTransfer.value = VaultTransferUiState(
                    message = "Encrypted vault exported."
                )
            } catch (error: Exception) {
                _vaultTransfer.value = _vaultTransfer.value.copy(
                    isBusy = false,
                    error = vaultErrorMessage(error)
                )
            } finally {
                passphrase.fill('\u0000')
            }
        }
    }

    fun inspectImport(uri: Uri) {
        val state = _vaultTransfer.value
        if (state.isBusy || state.mode != VaultTransferMode.IMPORT) return
        if (!validateImportPassphrase()) return

        val passphrase = _vaultTransfer.value.passphrase.toCharArray()
        _vaultTransfer.value = _vaultTransfer.value.copy(isBusy = true, error = null)
        viewModelScope.launch {
            try {
                val bytes = vaultBackupFileService.read(uri)
                val preview = vaultBackupManager.inspect(bytes, passphrase)
                _vaultTransfer.value = VaultTransferUiState(
                    mode = VaultTransferMode.IMPORT_PREVIEW,
                    preview = preview
                )
            } catch (error: Exception) {
                _vaultTransfer.value = _vaultTransfer.value.copy(
                    isBusy = false,
                    error = vaultErrorMessage(error)
                )
            } finally {
                passphrase.fill('\u0000')
            }
        }
    }

    fun confirmImport() {
        val preview = _vaultTransfer.value.preview ?: return
        if (_vaultTransfer.value.isBusy) return

        _vaultTransfer.value = _vaultTransfer.value.copy(isBusy = true, error = null)
        viewModelScope.launch {
            try {
                val result = vaultBackupManager.apply(preview)
                val warningSuffix = if (result.warnings.isEmpty()) {
                    ""
                } else {
                    " ${result.warnings.size} warning(s)."
                }
                _vaultTransfer.value = VaultTransferUiState(
                    message = "Imported ${result.fieldsCreated} field(s), " +
                        "${result.contactsCreated} contact(s), " +
                        "${result.requestsCreated} request(s)." + warningSuffix
                )
            } catch (error: Exception) {
                _vaultTransfer.value = _vaultTransfer.value.copy(
                    isBusy = false,
                    error = vaultErrorMessage(error)
                )
            }
        }
    }

    fun cancelTransfer() {
        if (_vaultTransfer.value.isBusy) return
        _vaultTransfer.value = VaultTransferUiState()
    }

    fun beginAccountDeletion() {
        _accountDeletion.value = AccountDeletionUiState(isConfirming = true)
    }

    fun cancelAccountDeletion() {
        if (_accountDeletion.value.isBusy) return
        _accountDeletion.value = AccountDeletionUiState()
    }

    fun confirmAccountDeletion(context: Context) {
        val state = _accountDeletion.value
        if (state.isBusy) return
        val email = authenticationService.state.value.email.trim()
        if (email.isEmpty()) {
            _accountDeletion.value = state.copy(
                isConfirming = false,
                error = "No signed-in cloud account was found."
            )
            return
        }

        _accountDeletion.value = state.copy(isBusy = true, error = null)
        viewModelScope.launch {
            try {
                cloudService.eraseUserIdentity(email)
                val signOutResult = runCatching { authenticationService.signOut(context) }
                _accountDeletion.value = AccountDeletionUiState(
                    message = if (signOutResult.isSuccess) {
                        "Cloud account erased. The local vault remains on this device."
                    } else {
                        "Cloud account erased, but local sign-out cleanup failed. " +
                            "Sign out manually."
                    }
                )
            } catch (error: Exception) {
                _accountDeletion.value = _accountDeletion.value.copy(
                    isBusy = false,
                    isConfirming = false,
                    error = error.message ?: "Cloud account deletion failed."
                )
            }
        }
    }

    fun dismissAccountDeletionMessage() {
        _accountDeletion.value = AccountDeletionUiState()
    }

    private fun vaultErrorMessage(error: Throwable): String = when (error) {
        is VaultBackupWrongPassphraseException ->
            "Wrong passphrase or corrupted vault backup."
        is VaultBackupFormatException ->
            error.message ?: "Unsupported or damaged vault backup."
        is IOException ->
            error.message ?: "Could not read or write the selected file."
        else ->
            error.message ?: "Vault transfer failed."
    }

    private companion object {
        const val MIN_PASSPHRASE_LENGTH = 12
    }
}
