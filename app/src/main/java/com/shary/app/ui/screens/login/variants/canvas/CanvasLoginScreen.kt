package com.shary.app.ui.screens.login.variants.canvas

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
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState

/**
 * Warm record-style Sign-in: ivory surface, serif heading, card inputs, and a
 * single terracotta action. Authentication copy and calls are unchanged.
 */
@Composable
fun CanvasLoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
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
            title = "Welcome back",
            subtitle = state.heroSubtitle
        )
        Spacer(Modifier.height(14.dp))

        CanvasAuthCard {
            CanvasAuthField(
                label = "Email",
                value = state.email,
                onValueChange = { onAction(LoginAction.UpdateEmail(it)) },
                enabled = state.fieldsEnabled,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(10.dp))
            CanvasPasswordField(
                label = "Passphrase",
                value = state.password,
                visible = state.passwordVisible,
                onValueChange = { onAction(LoginAction.UpdatePassword(it)) },
                onToggleVisibility = { onAction(LoginAction.TogglePasswordVisibility) },
                enabled = state.fieldsEnabled,
                imeAction = ImeAction.Done
            )
            Spacer(Modifier.height(14.dp))
            CanvasPrimaryAction(
                label = state.submitLabel,
                enabled = !state.isLoading,
                onClick = { onAction(LoginAction.Submit) }
            )
        }

        Spacer(Modifier.height(8.dp))
        CanvasTextLink(
            label = state.signupLabel,
            onClick = { onAction(LoginAction.OpenSignup) }
        )
        Spacer(Modifier.height(18.dp))
    }
}
