package com.shary.app.ui.screens.summary

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Navigation entry point for the outgoing-request review screen.
 *
 * The screen body, state, and transport actions live in [SummaryRequestHost];
 * it shares the review contract with [SummaryFieldScreen].
 */
@Composable
fun SummaryRequestScreen(
    navController: NavHostController,
    draftRequestId: String? = null
) {
    SummaryRequestHost(
        navController = navController,
        draftRequestId = draftRequestId
    )
}
