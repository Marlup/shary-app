package com.shary.app.ui.screens.logup.variants.canvas

import com.shary.app.ui.screens.auth.variants.canvas.*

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
 * Warm record-style Create-account: serif heading, one card, terracotta action,
 * and a soft isolated locked-credentials notice. Validation stays host-owned.
 */
@Composable
fun CanvasLogupScreen(
    state: LogupUiState,
    onAction: (LogupAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasIvory)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        CanvasAuthHeader(
            kicker = "Personal vault",
            title = "Create your account",
            subtitle = state.heroSubtitle
        )
        Spacer(Modifier.height(14.dp))

        if (state.credentialsLocked) {
            CanvasLockedNotice(
                message = state.lockedMessage,
                unlockLabel = state.unlockLabel,
                enabled = !state.isLoading,
                onRetryUnlock = { onAction(LogupAction.RetryUnlock) }
            )
            Spacer(Modifier.height(14.dp))
        }

        CanvasAuthCard {
            CanvasAuthField(
                label = "Email",
                value = state.email,
                onValueChange = { onAction(LogupAction.UpdateEmail(it)) },
                enabled = state.fieldsEnabled,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(10.dp))
            CanvasAuthField(
                label = "Username",
                value = state.username,
                onValueChange = { onAction(LogupAction.UpdateUsername(it)) },
                enabled = state.fieldsEnabled,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(10.dp))
            CanvasPasswordField(
                label = "Passphrase",
                value = state.password,
                visible = state.passwordVisible,
                onValueChange = { onAction(LogupAction.UpdatePassword(it)) },
                onToggleVisibility = { onAction(LogupAction.TogglePasswordVisibility) },
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(10.dp))
            CanvasPasswordField(
                label = "Repeat passphrase",
                value = state.passwordConfirm,
                visible = state.confirmVisible,
                onValueChange = { onAction(LogupAction.UpdatePasswordConfirm(it)) },
                onToggleVisibility = { onAction(LogupAction.ToggleConfirmVisibility) },
                imeAction = ImeAction.Done
            )
            Spacer(Modifier.height(14.dp))
            CanvasPrimaryAction(
                label = state.submitLabel,
                enabled = !state.isLoading,
                onClick = { onAction(LogupAction.Submit) }
            )
        }

        Spacer(Modifier.height(8.dp))
        CanvasTextLink(
            label = state.signInLabel,
            onClick = { onAction(LogupAction.BackToLogin) }
        )
        Spacer(Modifier.height(18.dp))
    }
}
