package com.shary.app.ui.screens.login.variants.ledger

import com.shary.app.ui.screens.auth.variants.ledger.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.contract.LoginUiState

/**
 * Register-style Sign-in: paper surface, monospaced labels, ruled fields, and a
 * single green action. All copy that concerns authentication stays identical
 * to production; only the composition and typography change.
 */
@Composable
fun LedgerLoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LedgerPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(26.dp))
        LedgerAuthHeader(
            kicker = "Shary / Private workspace",
            title = "Unlock your vault",
            subtitle = state.heroSubtitle
        )
        Spacer(Modifier.height(22.dp))

        LedgerAuthField(
            label = "Email",
            value = state.email,
            onValueChange = { onAction(LoginAction.UpdateEmail(it)) },
            enabled = state.fieldsEnabled,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(14.dp))
        LedgerPasswordField(
            label = "Passphrase",
            value = state.password,
            visible = state.passwordVisible,
            onValueChange = { onAction(LoginAction.UpdatePassword(it)) },
            onToggleVisibility = { onAction(LoginAction.TogglePasswordVisibility) },
            enabled = state.fieldsEnabled,
            imeAction = ImeAction.Done
        )

        Spacer(Modifier.height(20.dp))
        LedgerPrimaryAction(
            label = state.submitLabel,
            enabled = !state.isLoading,
            onClick = { onAction(LoginAction.Submit) }
        )
        Spacer(Modifier.height(4.dp))
        LedgerTextLink(
            label = state.signupLabel,
            onClick = { onAction(LoginAction.OpenSignup) }
        )

        Spacer(Modifier.height(10.dp))
        Text(
            text = "SIGN IN TO CONTINUE",
            style = LedgerMono.copy(fontSize = 8.sp),
            color = LedgerAccent
        )
        LedgerRegisterRule()
        Spacer(Modifier.height(28.dp))
    }
}
