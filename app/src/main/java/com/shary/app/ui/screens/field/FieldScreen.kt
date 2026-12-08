package com.shary.app.ui.screens.field

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for the Fields section.
 *
 * The screen body, state, and dialogs live in [FieldsHost]; layouts are
 * variant-specific and consume only the neutral Fields contract.
 */
@Composable
fun FieldsScreen(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    FieldsHost(navController = navController, onLogout = onLogout)
}
