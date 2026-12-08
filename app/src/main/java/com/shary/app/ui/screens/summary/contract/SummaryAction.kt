package com.shary.app.ui.screens.summary.contract

/**
 * Every interaction a review/delivery layout can dispatch.
 *
 * Actions describe intent only. The presenter resolves them against business
 * state; variants never see ViewModels, transport controllers, or clipboard
 * access.
 */
sealed interface SummaryAction {
    /** Selects a delivery method. */
    data class MethodSelected(val method: SummaryMethodKind) : SummaryAction

    /** The primary send/continue/done/retry button was pressed. */
    data object PrimaryClicked : SummaryAction

    /** The "Unlock sensitive fields" button was pressed. */
    data object UnlockSensitiveRequested : SummaryAction

    /** A disabled method card was tapped; the host explains why it is blocked. */
    data class DisabledMethodClicked(val method: SummaryMethodKind) : SummaryAction

    data object BackRequested : SummaryAction
}
