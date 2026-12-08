package com.shary.app.ui.screens.logup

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.shary.app.core.domain.interfaces.navigator.CredentialsEntryPoint
import com.shary.app.core.domain.interfaces.persistance.CredentialsStore
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.interfaces.viewmodels.AuthenticationEvent
import com.shary.app.core.variants.UiVariant
import com.shary.app.ui.screens.home.utils.Screen
import com.shary.app.ui.screens.login.presentation.ApplyAuthWindowChrome
import com.shary.app.ui.screens.logup.contract.LogupAction
import com.shary.app.ui.screens.logup.presentation.LogupScreenInput
import com.shary.app.ui.screens.logup.presentation.buildLogupUiState
import com.shary.app.ui.screens.logup.variants.baseline.BaselineLogupScreen
import com.shary.app.ui.screens.logup.variants.canvas.CanvasLogupScreen
import com.shary.app.ui.screens.logup.variants.console.ConsoleLogupScreen
import com.shary.app.ui.screens.logup.variants.ledger.LedgerLogupScreen
import com.shary.app.ui.screens.utils.LoadingOverlay
import com.shary.app.ui.variants.LocalUiVariant
import com.shary.app.utils.log.AppLogger
import com.shary.app.viewmodels.authentication.AuthenticationMode
import com.shary.app.viewmodels.authentication.AuthenticationViewModel
import com.shary.app.viewmodels.communication.CloudViewModel
import com.shary.app.viewmodels.configuration.SettingsViewModel
import dagger.hilt.EntryPoints
import kotlinx.coroutines.launch

/**
 * Host boundary for Create-account.
 *
 * Owns the Hilt ViewModels, the device credential-lock check and unlock retry,
 * one-shot auth events, toasts, navigation, and the loading overlay. Layouts
 * receive only [com.shary.app.ui.screens.logup.contract.LogupUiState] and
 * dispatch neutral [LogupAction]s, so sign-up validation and credential
 * handling stay in the existing ViewModel/services.
 */
@Composable
internal fun LogupHost(navController: NavHostController) {
    val authenticationViewModel: AuthenticationViewModel = hiltViewModel()
    val cloudViewModel: CloudViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val signupForm by authenticationViewModel.logForm.collectAsState()
    val loading by authenticationViewModel.loading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val creds: CredentialsStore = remember {
        val ep = EntryPoints.get(context.applicationContext, CredentialsEntryPoint::class.java)
        ep.credentialsStore()
    }
    val crypto: CryptographyManager = remember {
        val ep = EntryPoints.get(context.applicationContext, CredentialsEntryPoint::class.java)
        ep.cryptographyManager()
    }
    var locked by remember { mutableStateOf(creds.isCredentialsLocked(context)) }
    val variant = LocalUiVariant.current

    LaunchedEffect(Unit) { authenticationViewModel.setMode(AuthenticationMode.SIGNUP) }

    LaunchedEffect(Unit) {
        authenticationViewModel.events.collect { ev ->
            when (ev) {
                is AuthenticationEvent.Success -> {
                    scope.launch {
                        creds.clearCredentialsLocked(context)
                        locked = false
                        authenticationViewModel.onLoginSuccess(signupForm.email)
                        val authToken = authenticationViewModel.getToken()
                        if (authToken.isNullOrEmpty()) {
                            Toast.makeText(
                                context,
                                "Account created. Check your inbox to verify email before cloud sync.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(context, "User created successfully!", Toast.LENGTH_LONG).show()
                        }
                        settingsViewModel.rememberEmailIfEnabled(signupForm.email)
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Signup.route) { inclusive = true }
                        }
                    }
                }
                is AuthenticationEvent.Error -> snackbarHostState.showSnackbar(ev.message)
                is AuthenticationEvent.CloudAnonymousReady -> {
                    val msg = "Anonymous cloud session ready (uid=${ev.uid.take(8)}…)"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    AppLogger.info("SignupEvents", "event=cloud_anonymous_ready")
                    scope.launch { cloudViewModel.uploadUser(signupForm.email) }
                }
                is AuthenticationEvent.CloudSignedOut -> {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
                else -> Unit
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) authenticationViewModel.resetForm()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ApplyAuthWindowChrome(variant)

    val state = buildLogupUiState(
        LogupScreenInput(
            email = signupForm.email,
            username = signupForm.username,
            password = signupForm.password,
            passwordConfirm = signupForm.passwordConfirm,
            passwordVisible = authenticationViewModel.passwordVisible,
            confirmVisible = authenticationViewModel.confirmVisible,
            isLoading = loading,
            credentialsLocked = locked
        )
    )

    val onAction: (LogupAction) -> Unit = { action ->
        when (action) {
            is LogupAction.UpdateEmail -> authenticationViewModel.updateEmail(action.value)
            is LogupAction.UpdateUsername -> authenticationViewModel.updateUsername(action.value)
            is LogupAction.UpdatePassword -> authenticationViewModel.updatePassword(action.value)
            is LogupAction.UpdatePasswordConfirm ->
                authenticationViewModel.updatePasswordConfirm(action.value)
            LogupAction.TogglePasswordVisibility ->
                authenticationViewModel.togglePasswordVisibility()
            LogupAction.ToggleConfirmVisibility ->
                authenticationViewModel.toggleConfirmVisibility()
            LogupAction.Submit -> authenticationViewModel.submit(context)
            LogupAction.BackToLogin -> navController.navigate(Screen.Login.route)
            LogupAction.RetryUnlock -> {
                val usable = creds.hasUsableCredentials(context, crypto)
                locked = !usable
                if (usable) {
                    Toast.makeText(
                        context,
                        "Credentials unlocked. Please sign in.",
                        Toast.LENGTH_LONG
                    ).show()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                } else {
                    Toast.makeText(context, "Still locked. Try again later.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LoadingOverlay(isLoading = loading) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (variant) {
                UiVariant.BASELINE -> BaselineLogupScreen(state = state, onAction = onAction)
                UiVariant.LEDGER -> LedgerLogupScreen(state = state, onAction = onAction)
                UiVariant.CANVAS -> CanvasLogupScreen(state = state, onAction = onAction)
                UiVariant.CONSOLE -> ConsoleLogupScreen(state = state, onAction = onAction)
            }
            SnackbarHost(hostState = snackbarHostState)
        }
    }
}
