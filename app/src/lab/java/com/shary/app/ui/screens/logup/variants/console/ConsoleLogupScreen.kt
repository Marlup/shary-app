package com.shary.app.ui.screens.logup.variants.console

import com.shary.app.ui.screens.auth.variants.console.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState

/**
 * Dark command-style Create-account: uppercase field labels, bordered panels,
 * one lime action, and an isolated red locked-credentials notice.
 */
@Composable
fun ConsoleLogupScreen(
    state: LogupUiState,
    onAction: (LogupAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ConsoleBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(26.dp))
        ConsoleAuthHeader(
            status = "New account",
            title = "Create account",
            subtitle = state.heroSubtitle
        )
        Spacer(Modifier.height(20.dp))

        if (state.credentialsLocked) {
            ConsoleLockedNotice(
                message = state.lockedMessage,
                unlockLabel = state.unlockLabel,
                enabled = !state.isLoading,
                onRetryUnlock = { onAction(LogupAction.RetryUnlock) }
            )
            Spacer(Modifier.height(14.dp))
        }

        ConsoleAuthField(
            label = "Email",
            status = "Local",
            value = state.email,
            onValueChange = { onAction(LogupAction.UpdateEmail(it)) },
            enabled = state.fieldsEnabled,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(12.dp))
        ConsoleAuthField(
            label = "Username",
            status = "Required",
            value = state.username,
            onValueChange = { onAction(LogupAction.UpdateUsername(it)) },
            enabled = state.fieldsEnabled,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(12.dp))
        ConsolePasswordField(
            label = "Passphrase",
            status = "Required",
            value = state.password,
            visible = state.passwordVisible,
            onValueChange = { onAction(LogupAction.UpdatePassword(it)) },
            onToggleVisibility = { onAction(LogupAction.TogglePasswordVisibility) },
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(12.dp))
        ConsolePasswordField(
            label = "Repeat",
            status = "Required",
            value = state.passwordConfirm,
            visible = state.confirmVisible,
            onValueChange = { onAction(LogupAction.UpdatePasswordConfirm(it)) },
            onToggleVisibility = { onAction(LogupAction.ToggleConfirmVisibility) },
            imeAction = ImeAction.Done
        )

        Spacer(Modifier.height(18.dp))
        ConsolePrimaryAction(
            label = state.submitLabel,
            enabled = !state.isLoading,
            onClick = { onAction(LogupAction.Submit) }
        )
        Spacer(Modifier.height(4.dp))
        ConsoleTextLink(
            label = state.signInLabel,
            onClick = { onAction(LogupAction.BackToLogin) }
        )
        Spacer(Modifier.height(24.dp))
    }
}
