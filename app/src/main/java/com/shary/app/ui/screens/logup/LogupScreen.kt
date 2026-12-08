package com.shary.app.ui.screens.logup

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for Create-account.
 *
 * Keeps the existing signature so the navigation graph is untouched; all host
 * work lives in [LogupHost] and all layout work lives in the variants behind
 * `LocalUiVariant`.
 */
@Composable
fun LogupScreen(navController: NavHostController) {
    LogupHost(navController)
}
