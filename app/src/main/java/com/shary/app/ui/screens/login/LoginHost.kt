package com.shary.app.ui.screens.login

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.core.domain.interfaces.viewmodels.AuthenticationEvent
import com.shary.app.core.domain.types.enums.AppTheme
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.screens.login.contract.LoginAction
import com.shary.app.ui.screens.login.presentation.ApplyAuthWindowChrome
import com.shary.app.ui.screens.login.presentation.LoginScreenInput
import com.shary.app.ui.screens.login.presentation.buildLoginUiState
import com.shary.app.ui.screens.login.presentation.resolveLoginEmail
import com.shary.app.ui.screens.login.variants.baseline.BaselineLoginScreen
import com.shary.app.ui.screens.login.variants.canvas.CanvasLoginScreen
import com.shary.app.ui.screens.login.variants.console.ConsoleLoginScreen
import com.shary.app.ui.screens.login.variants.ledger.LedgerLoginScreen
import com.shary.app.ui.screens.utils.LoadingOverlay
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.viewmodels.authentication.AuthenticationMode
import com.shary.app.viewmodels.authentication.AuthenticationViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import kotlinx.coroutines.launch

/**
 * Host boundary for Sign-in.
 *
 * Owns the Hilt ViewModels, remembered-email prefill, the password-changed
 * notice, one-shot auth events, navigation, and the loading overlay. Layouts
 * receive only [com.shary.app.ui.screens.login.contract.LoginUiState] and
 * dispatch neutral [LoginAction]s, so no authentication, validation, or
 * security logic moves out of the existing ViewModel/services.
 */
@Composable
internal fun LoginHost(
    navController: NavHostController,
    onThemeChosen: (AppTheme) -> Unit,
    passwordChanged: Boolean
) {
    val authenticationViewModel: AuthenticationViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val loginForm by authenticationViewModel.logForm.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val loading by authenticationViewModel.loading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val variant = LocalUiVariant.current

    LaunchedEffect(Unit, settings.rememberEmailAtLogin, settings.rememberedEmail) {
        authenticationViewModel.setMode(AuthenticationMode.LOGIN)
        val email = resolveLoginEmail(loginForm.email, settings.rememberedEmail)
        if (email != loginForm.email) {
            authenticationViewModel.updateEmail(email)
        }
    }

    LaunchedEffect(passwordChanged) {
        if (passwordChanged) {
            snackbarHostState.showSnackbar("Password changed. Please sign in again.")
        }
    }

    LaunchedEffect(Unit) {
        authenticationViewModel.events.collect { ev ->
            when (ev) {
                is AuthenticationEvent.Success -> {
                    scope.launch {
                        settingsViewModel.rememberEmailIfEnabled(loginForm.email)
                        authenticationViewModel.onLoginSuccess(loginForm.email)
                    }
                    navController.navigate(Screen.Fields.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
                is AuthenticationEvent.CloudSignedOut -> {
                    Toast.makeText(context, "Signed out", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Signup.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
                is AuthenticationEvent.Error -> snackbarHostState.showSnackbar(ev.message)
                else -> Unit
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) authenticationViewModel.clearLogFormStates()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ApplyAuthWindowChrome(variant)

    val state = buildLoginUiState(
        LoginScreenInput(
            email = loginForm.email,
            password = loginForm.password,
            passwordVisible = authenticationViewModel.passwordVisible,
            isLoading = loading
        )
    )

    val onAction: (LoginAction) -> Unit = { action ->
        when (action) {
            is LoginAction.UpdateEmail -> authenticationViewModel.updateEmail(action.value)
            is LoginAction.UpdatePassword -> authenticationViewModel.updatePassword(action.value)
            LoginAction.TogglePasswordVisibility ->
                authenticationViewModel.togglePasswordVisibility()
            LoginAction.Submit -> authenticationViewModel.submit(context)
            LoginAction.OpenSignup -> navController.navigate(Screen.Signup.route)
        }
    }

    LoadingOverlay(isLoading = loading) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (variant) {
                UiVariant.BASELINE -> BaselineLoginScreen(state = state, onAction = onAction)
                UiVariant.LEDGER -> LedgerLoginScreen(state = state, onAction = onAction)
                UiVariant.CANVAS -> CanvasLoginScreen(state = state, onAction = onAction)
                UiVariant.CONSOLE -> ConsoleLoginScreen(state = state, onAction = onAction)
            }
            SnackbarHost(hostState = snackbarHostState)
        }
    }
}
