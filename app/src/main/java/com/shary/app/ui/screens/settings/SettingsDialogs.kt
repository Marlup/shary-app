package com.shary.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.shary.app.viewmodels.configuration.AccountDeletionUiState
import com.shary.app.viewmodels.configuration.RecoveryRotationUiState
import com.shary.app.viewmodels.configuration.VaultTransferMode
import com.shary.app.viewmodels.configuration.VaultTransferUiState

/**
 * Host-owned confirmation and passphrase dialogs for Settings.
 *
 * These stay outside the variants so every layout shares the same validation
 * text, busy states, and destructive confirmations.
 */

@Composable
internal fun RecoveryRotationDialog(
    state: RecoveryRotationUiState,
    onPasswordChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (!state.isConfirming) return

    AlertDialog(
        onDismissRequest = { if (!state.isBusy) onDismiss() },
        title = { Text("Rotate recovery secret?") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Enter the current password and the existing recovery secret. " +
                        "The old secret stops working immediately and a new one is " +
                        "shown in Settings."
                )
                OutlinedTextField(
                    value = state.currentPassword,
                    onValueChange = onPasswordChange,
                    label = { Text("Current password") },
                    singleLine = true,
                    enabled = !state.isBusy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.currentSecret,
                    onValueChange = onSecretChange,
                    label = { Text("Current recovery secret") },
                    singleLine = true,
                    enabled = !state.isBusy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                state.error?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !state.isBusy) {
                Text(if (state.isBusy) "Rotating…" else "Rotate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isBusy) {
                Text("Cancel")
            }
        }
    )
}

@Composable
internal fun DeleteCloudAccountDialog(
    state: AccountDeletionUiState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (!state.isConfirming) return

    AlertDialog(
        onDismissRequest = { if (!state.isBusy) onDismiss() },
        title = { Text("Delete cloud account?") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "This permanently deletes the cloud identity, relay data, MCP " +
                        "grants/devices, and Firebase sign-in. It cannot be undone."
                )
                Text(
                    "Export your vault first. The local vault remains on this device " +
                        "but will be inaccessible after sign-out. Cancel any active " +
                        "Google Play subscription separately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.error?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (state.isBusy) {
                    Text(
                        text = "Deleting cloud account...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !state.isBusy) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isBusy) {
                Text("Cancel")
            }
        }
    )
}

@Composable
internal fun VaultPassphraseDialog(
    state: VaultTransferUiState,
    onPassphraseChange: (String) -> Unit,
    onConfirmPassphraseChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    if (state.mode != VaultTransferMode.EXPORT && state.mode != VaultTransferMode.IMPORT) {
        return
    }

    val isExport = state.mode == VaultTransferMode.EXPORT
    AlertDialog(
        onDismissRequest = { if (!state.isBusy) onDismiss() },
        title = {
            Text(if (isExport) "Export encrypted vault" else "Import encrypted vault")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isExport) {
                        "Choose a passphrase for the backup file. It is not stored " +
                            "and cannot be recovered."
                    } else {
                        "Enter the passphrase used when the backup was created."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = state.passphrase,
                    onValueChange = onPassphraseChange,
                    label = { Text("Passphrase") },
                    singleLine = true,
                    enabled = !state.isBusy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isExport) {
                    OutlinedTextField(
                        value = state.confirmPassphrase,
                        onValueChange = onConfirmPassphraseChange,
                        label = { Text("Confirm passphrase") },
                        singleLine = true,
                        enabled = !state.isBusy,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                state.error?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (state.isBusy) {
                    Text(
                        text = if (isExport) "Encrypting..." else "Reading backup...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onContinue, enabled = !state.isBusy) {
                Text("Choose file")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isBusy) {
                Text("Cancel")
            }
        }
    )
}

@Composable
internal fun VaultImportPreviewDialog(
    state: VaultTransferUiState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (state.mode != VaultTransferMode.IMPORT_PREVIEW) return
    val preview = state.preview ?: return

    AlertDialog(
        onDismissRequest = { if (!state.isBusy) onDismiss() },
        title = { Text("Import vault backup?") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Fields: ${preview.fieldCount}")
                Text("Contacts: ${preview.contactCount}")
                Text("Requests: ${preview.requestCount}")
                Text("Tags: ${preview.tagCount}")
                Text(
                    text = "Existing items are kept. Duplicate keys, emails, and " +
                        "request IDs are skipped.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.error?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (state.isBusy) {
                    Text(
                        text = "Importing...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !state.isBusy) {
                Text("Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isBusy) {
                Text("Cancel")
            }
        }
    )
}
