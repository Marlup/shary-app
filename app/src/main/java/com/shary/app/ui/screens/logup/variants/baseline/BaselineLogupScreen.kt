package com.shary.app.ui.screens.logup.variants.baseline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.ui.components.SharyPrimaryButton
import com.shary.app.ui.components.SharySoftButton
import com.shary.app.ui.components.SharyTextButton
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.contract.LogupUiState
import com.shary.app.ui.screens.utils.PasswordOutlinedTextField
import com.shary.app.ui.theme.SharyRadius
import com.shary.app.ui.theme.SurfaceLight
import com.shary.app.ui.theme.Violet600

/**
 * The current production Create-account layout, now expressed through the
 * neutral contract.
 *
 * Keep this visually and behaviourally identical to the pre-variant screen:
 * same hero, locked-credentials block, four fields, password components, and
 * button order.
 */
@Composable
fun BaselineLogupScreen(
    state: LogupUiState,
    onAction: (LogupAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceLight)
    ) {
        BaselineLogupHero(
            title = state.heroTitle,
            subtitle = state.heroSubtitle
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.credentialsLocked) {
                Text(
                    text = state.lockedMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(10.dp))
                SharySoftButton(
                    text = state.unlockLabel,
                    onClick = { onAction(LogupAction.RetryUnlock) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
            OutlinedTextField(
                value = state.email,
                onValueChange = { onAction(LogupAction.UpdateEmail(it)) },
                label = { Text("Email") },
                singleLine = true,
                enabled = state.fieldsEnabled,
                shape = SharyRadius.input,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = state.username,
                onValueChange = { onAction(LogupAction.UpdateUsername(it)) },
                label = { Text("Username") },
                singleLine = true,
                enabled = state.fieldsEnabled,
                shape = SharyRadius.input,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            PasswordOutlinedTextField(
                secret = state.password,
                isVisible = state.passwordVisible,
                onValueChange = { onAction(LogupAction.UpdatePassword(it)) },
                onClick = { onAction(LogupAction.TogglePasswordVisibility) },
                label = "Password"
            )
            Spacer(Modifier.height(10.dp))
            PasswordOutlinedTextField(
                secret = state.passwordConfirm,
                isVisible = state.confirmVisible,
                onValueChange = { onAction(LogupAction.UpdatePasswordConfirm(it)) },
                onClick = { onAction(LogupAction.ToggleConfirmVisibility) },
                label = "Confirm Password"
            )

            Spacer(Modifier.height(20.dp))
            SharyPrimaryButton(
                text = state.submitLabel,
                onClick = { onAction(LogupAction.Submit) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            SharyTextButton(
                text = state.signInLabel,
                onClick = { onAction(LogupAction.BackToLogin) },
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun BaselineLogupHero(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Violet600)
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .border(1.dp, Color.White.copy(alpha = 0.2f), SharyRadius.avatar)
                .background(Color.White.copy(alpha = 0.2f), SharyRadius.avatar)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "S",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.65f)
        )
    }
}
