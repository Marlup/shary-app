package com.shary.app.ui.screens.login

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.shary.app.core.domain.types.enums.AppTheme

/**
 * Navigation entry point for Sign-in.
 *
 * Keeps the existing signature so the navigation graph is untouched; all host
 * work lives in [LoginHost] and all layout work lives in the variants behind
 * `LocalUiVariant`.
 */
@Composable
fun LoginScreen(
    navController: NavHostController,
    onThemeChosen: (AppTheme) -> Unit = {},
    passwordChanged: Boolean = false
) {
    LoginHost(
        navController = navController,
        onThemeChosen = onThemeChosen,
        passwordChanged = passwordChanged
    )
}
