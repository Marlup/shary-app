package com.shary.app.ui.screens.request

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for the Requests section.
 *
 * The screen body, state, and dialogs live in [RequestsHost]; layouts are
 * variant-specific and consume only the neutral Requests contract.
 */
@Composable
fun RequestsScreen(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    RequestsHost(navController = navController, onLogout = onLogout)
}
