package com.shary.app.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for Settings.
 *
 * Keeps the existing signature so the navigation graph is untouched; all host
 * work lives in [SettingsHost] and all layout work lives in the variants behind
 * `LocalUiVariant`.
 */
@Composable
fun SettingsScreen(navController: NavHostController) {
    SettingsHost(navController)
}
