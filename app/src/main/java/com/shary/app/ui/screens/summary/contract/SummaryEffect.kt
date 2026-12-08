package com.shary.app.ui.screens.summary.contract

/**
 * One-shot host effects produced by the review presenters.
 *
 * Effects are intentionally not part of [SummaryUiState]: they are consumed
 * once (snackbar, navigation, transport submission) and must never replay after
 * recomposition.
 */
sealed interface SummaryEffect {
    data class ShowMessage(val message: String) : SummaryEffect

    data object NavigateBack : SummaryEffect

    /**
     * The host should run the transport action for the selected method. The
     * presenter keeps transport, sharing, and navigation host-side while
     * centralising the preconditions (sensitive unlock, CTA label, enabled).
     */
    data object SubmitPrimary : SummaryEffect
}
