package com.shary.app.ui.connector.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.shary.app.ui.connector.contract.ConnectorsCopy

/**
 * Resolves the production Connectors controls that dispatch a given
 * [com.shary.app.ui.connector.contract.ConnectorsAction] in each variant, using
 * only text, content descriptions, and semantics that already exist in the
 * layouts.
 *
 * Known gaps in the current layouts (documented instead of patched):
 *
 * - The capability switch exposes one shared content description in all four
 *   variants, so it is the only uniformly addressable control.
 * - Per-grant Revoke renders as `Revoke` in Baseline/Ledger/Canvas and
 *   `REVOKE` in Console; the selector matches case-insensitively and assumes a
 *   single-grant fixture so exactly one node matches.
 * - `Revoke all` renders uppercase in Console/Ledger and title case in
 *   Baseline/Canvas; the selector matches case-insensitively.
 * - Baseline has no page title, policy section, or status line, so assertions
 *   stay on the two controls every layout renders.
 * - Grant and audit rows sit below the fold in the longer layouts, so selectors
 *   `performScrollTo()` before clicking.
 */
internal object ConnectorsVariantControls {

    fun capabilitySwitch(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription(ConnectorsCopy.CAPABILITY_SWITCH_DESCRIPTION)

    /** Per-grant revoke; requires a single-grant fixture. */
    fun revokeGrant(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(ConnectorsCopy.REVOKE, ignoreCase = true)

    fun revokeAll(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(ConnectorsCopy.REVOKE_ALL, ignoreCase = true)
}
