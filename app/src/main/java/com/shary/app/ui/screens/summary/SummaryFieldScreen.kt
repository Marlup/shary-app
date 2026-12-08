package com.shary.app.ui.screens.summary

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for the field-value review screen.
 *
 * The screen body, state, and transport actions live in [SummaryFieldHost];
 * layouts are variant-specific and consume only the neutral review contract.
 */
@Composable
fun SummaryFieldScreen(
    navController: NavHostController,
    responseRequestId: String? = null
) {
    SummaryFieldHost(
        navController = navController,
        responseRequestId = responseRequestId
    )
}
