package com.shary.app.ui.screens.login.variants.console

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
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState

/**
 * Dark command-style Sign-in: uppercase field labels, bordered dark inputs, and
 * a single lime action. Every authentication call and message is unchanged.
 */
@Composable
fun ConsoleLoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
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
            status = "Vault · Local",
            title = "Unlock vault",
            subtitle = state.heroSubtitle
        )
        Spacer(Modifier.height(20.dp))

        ConsoleAuthField(
            label = "Email",
            status = "Local",
            value = state.email,
            onValueChange = { onAction(LoginAction.UpdateEmail(it)) },
            enabled = state.fieldsEnabled,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(12.dp))
        ConsolePasswordField(
            label = "Passphrase",
            status = "Required",
            value = state.password,
            visible = state.passwordVisible,
            onValueChange = { onAction(LoginAction.UpdatePassword(it)) },
            onToggleVisibility = { onAction(LoginAction.TogglePasswordVisibility) },
            enabled = state.fieldsEnabled,
            imeAction = ImeAction.Done
        )

        Spacer(Modifier.height(18.dp))
        ConsolePrimaryAction(
            label = state.submitLabel,
            enabled = !state.isLoading,
            onClick = { onAction(LoginAction.Submit) }
        )
        Spacer(Modifier.height(4.dp))
        ConsoleTextLink(
            label = state.signupLabel,
            onClick = { onAction(LoginAction.OpenSignup) }
        )
        Spacer(Modifier.height(24.dp))
    }
}
