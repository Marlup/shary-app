package com.shary.app.ui.screens.user.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production Contacts controls that dispatch a given
 * [com.shary.app.ui.screens.user.contract.ContactsAction] in each variant,
 * using only text, content descriptions, and semantics that already exist in
 * the layouts.
 *
 * Every gap is documented here instead of adding test tags to production code:
 *
 * - Add contact is `Add contact` in Baseline/Ledger/Canvas and `ADD CONTACT` in
 *   Console, so the selector matches case-insensitively.
 * - Clear-selection is an icon content description in Baseline (`Deselect all`)
 *   and Ledger (`Clear selection`), but a selected-count label in Canvas
 *   (`1 selected`) and Console (`1 SEL`). The count-sensitive selectors assume
 *   the `single-selected` fixture.
 * - Row selection exposes no test tag; the harness uses the `Role.Checkbox`
 *   toggleable node that every variant already renders.
 * - Row tap (`CardTapped`) and long-press copy (`CopyRequested`) are wired
 *   through `pointerInput { detectTapGestures }` without `onClick` semantics in
 *   Baseline, Ledger, Canvas, and Console. They stay covered by presenter tests
 *   and manual device checks only.
 * - Edit/Duplicate are icon content descriptions in Baseline and visible text
 *   (`EDIT`/`DUPLICATE` in Ledger and Console, `Edit`/`Duplicate` in Canvas);
 *   they are not asserted here because the required contract coverage stops at
 *   the primary send action.
 */
internal object ContactsVariantControls {

    fun addContact(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText("Add contact", ignoreCase = true)

    /** A filter value that never appears as a row tag, so the chip is unambiguous. */
    fun tagFilter(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(ContactsFixtures.FILTER_ONLY, ignoreCase = true)

    /** First selectable row checkbox in the single-selected fixture. */
    fun firstSelectionToggle(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(isToggleable()).onFirst()

    fun clearSelection(
        compose: ComposeTestRule,
        variant: ContactsVariantId
    ): SemanticsNodeInteraction = when (variant) {
        ContactsVariantId.BASELINE -> compose.onNodeWithContentDescription("Deselect all")
        ContactsVariantId.LEDGER -> compose.onNodeWithContentDescription("Clear selection")
        ContactsVariantId.CANVAS -> compose.onNodeWithText("1 selected")
        ContactsVariantId.CONSOLE -> compose.onNodeWithText("1 SEL")
    }

    /**
     * Primary send action. Baseline renders the CTA label inside
     * `SharyPrimaryButton` (no content description), while the other variants
     * render the same label inside their selection bar, so the label is the one
     * selector that works everywhere.
     */
    fun sendPrimary(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(ContactsFixtures.SEND_LABEL)
}
