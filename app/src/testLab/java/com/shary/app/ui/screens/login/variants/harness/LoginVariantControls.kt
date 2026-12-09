package com.shary.app.ui.screens.login.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production Sign-in controls that dispatch a given
 * [com.shary.app.ui.screens.login.contract.LoginAction] in each variant, using
 * only text, content descriptions, and semantics that already exist in the
 * layouts.
 *
 * Known gaps in the current layouts (documented instead of patched):
 *
 * - Text fields expose no test tag and their labels differ (`Passphrase` in
 *   Ledger/Canvas/Console, an unlabelled `Password` component in Baseline), so
 *   fields are addressed by `hasSetTextAction()` order instead. Baseline renders
 *   `Email` then password; every other variant matches that order.
 * - Baseline's password component keeps its visibility toggle in local layout
 *   state and never dispatches [com.shary.app.ui.screens.login.contract.LoginAction.TogglePasswordVisibility].
 *   Only Ledger/Canvas/Console are asserted for that action; the baseline gap
 *   is a production behaviour difference and is tracked here.
 * - Submit and signup labels are state-derived and uppercased in Ledger/Console,
 *   so label selectors match case-insensitively.
 */
internal object LoginVariantControls {

    fun submit(compose: ComposeTestRule, label: String = "Sign in"): SemanticsNodeInteraction =
        compose.onNode(hasText(label, ignoreCase = true) and hasClickAction())

    fun openSignup(compose: ComposeTestRule, label: String = "Create account"): SemanticsNodeInteraction =
        compose.onNodeWithText(label, ignoreCase = true)

    fun emailField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction()).onFirst()

    fun passwordField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction())[1]

    fun togglePasswordVisibility(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription("Show password")
}
