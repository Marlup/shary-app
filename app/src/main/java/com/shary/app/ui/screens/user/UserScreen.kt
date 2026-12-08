package com.shary.app.ui.screens.user

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for the Contacts section.
 *
 * The screen body, state, and dialogs live in [ContactsHost]; layouts are
 * variant-specific and consume only the neutral Contacts contract.
 */
@Composable
fun UsersScreen(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    ContactsHost(navController = navController, onLogout = onLogout)
}
