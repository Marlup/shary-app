package com.shary.app.ui.screens.logup.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production Create-account controls that dispatch a given
 * [com.shary.app.ui.screens.logup.contract.LogupAction] in each variant, using
 * only text, content descriptions, and text-field semantics that already exist
 * in the layouts.
 *
 * Known gaps in the current layouts (documented instead of patched):
 *
 * - Field labels differ (`Password`/`Confirm Password` in Baseline,
 *   `Passphrase`/`Repeat passphrase` in the others), so fields are addressed by
 *   `hasSetTextAction()` order: email, username, password, confirmation.
 * - Both password fields expose the same `Show password` content description,
 *   so the first node is the passphrase toggle and the last is the
 *   confirmation toggle.
 * - Primary and secondary labels are state-derived and uppercased in
 *   Ledger/Console, so label selectors match case-insensitively. The submit
 *   selector also requires a click action because Canvas/Ledger/Console render
 *   a `Create your account` header that matches the submit label without it.
 * - Baseline disables nothing on the passphrase fields while loading, matching
 *   production; only email/username/submit disablement is asserted.
 */
internal object LogupVariantControls {

    fun submit(compose: ComposeTestRule, label: String = "Create Account") =
        compose.onNode(hasText(label, ignoreCase = true) and hasClickAction())

    fun backToLogin(compose: ComposeTestRule, label: String = "Already have an account? Sign in") =
        compose.onNodeWithText(label, ignoreCase = true)

    fun retryUnlock(compose: ComposeTestRule, label: String = "Retry unlock") =
        compose.onNodeWithText(label, ignoreCase = true)

    fun emailField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction()).onFirst()

    fun usernameField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction())[1]

    fun passwordField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction())[2]

    fun confirmField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(hasSetTextAction())[3]

    fun togglePasswordVisibility(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodesWithContentDescription("Show password").onFirst()

    fun toggleConfirmVisibility(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodesWithContentDescription("Show password").onLast()
}
