package com.shary.app.ui.screens.settings.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production Settings controls that dispatch a given
 * [com.shary.app.ui.screens.settings.contract.SettingsAction] in each variant,
 * using only text, content descriptions, and semantics that already exist in
 * the layouts.
 *
 * Known gaps in the current layouts (documented instead of patched):
 *
 * - Only the Back icon exposes a content description; every other control is
 *   matched by its state-derived label.
 * - Ledger and Console uppercase action and chip labels, so label selectors
 *   match case-insensitively.
 * - Switches expose no id or content description. The harness uses the first
 *   `Role.Switch` toggleable node, which is `Remember email at login` because
 *   the preferences section renders toggles in contract order. Reordering the
 *   presenter rows moves that selector.
 * - Choice chips expose no id; the harness picks `14d` because it is unique
 *   across all three choice groups.
 * - Preferences render first in the `verticalScroll` column; selectors may
 *   still call `performScrollTo()` so the control is fully visible.
 */
internal object SettingsVariantControls {

    fun back(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription("Back")

    fun action(compose: ComposeTestRule, label: String): SemanticsNodeInteraction =
        compose.onNodeWithText(label, ignoreCase = true)

    /** First switch in the preferences section: `Remember email at login`. */
    fun firstToggle(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(isToggleable()).onFirst()

    /** Cloud-expiry chip; unique across the three choice groups. */
    fun cloudExpiryChip(compose: ComposeTestRule, label: String): SemanticsNodeInteraction =
        compose.onNodeWithText(label, ignoreCase = true)
}
