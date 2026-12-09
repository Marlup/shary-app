package com.shary.app.ui.screens.summary.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production Summary controls that dispatch a given
 * [com.shary.app.ui.screens.summary.contract.SummaryAction] in each variant,
 * using only text and content descriptions that already exist in the layouts.
 *
 * Known gaps in the current layouts (documented instead of patched):
 *
 * - Method cards carry no stable test tag. The harness selects the card by its
 *   contract title (`Email` / `Cloud`) plus a click action, and matches
 *   case-insensitively because Ledger and Console uppercase the title. The
 *   click-action requirement separates the card from Console's non-clickable
 *   `CHANNEL` summary cell, which repeats the selected method title.
 * - The same title appears in no other clickable contract field in the fixtures,
 *   but a future state whose clickable label collides with a method title would
 *   make the selector ambiguous.
 * - The primary CTA and the unlock button are matched by their state-derived
 *   labels; Ledger and Console uppercase those labels, so both selectors match
 *   case-insensitively.
 * - The baseline delivery/handoff sections render the tone only as text, so no
 *   selector depends on a colour.
 */
internal object SummaryVariantControls {

    fun back(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription("Back")

    fun method(compose: ComposeTestRule, title: String): SemanticsNodeInteraction =
        compose.onNode(hasText(title, ignoreCase = true) and hasClickAction())

    fun unlockSensitive(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(SummaryFixtures.UNLOCK_LABEL, ignoreCase = true)

    fun primary(compose: ComposeTestRule, label: String): SemanticsNodeInteraction =
        compose.onNodeWithText(label, ignoreCase = true)
}
