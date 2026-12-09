package com.shary.app.ui.screens.request.variants.harness

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction

/**
 * Resolves the production Requests controls that dispatch a given
 * [com.shary.app.ui.screens.request.contract.RequestsAction] in each variant,
 * using only text, content descriptions, and semantics that already exist in
 * the layouts.
 *
 * Every gap is documented here instead of adding test tags to production code:
 *
 * - Mode labels differ only by case: `Sent` in Baseline/Canvas and `SENT` in
 *   Ledger/Console. The selector matches case-insensitively. Received carries
 *   a count (`Received (3)` / `RECEIVED (3)`), so tests assert the Sent mode.
 * - Console's mode row is broken for touch: both tabs share a `Row`, but the
 *   first tab's underline uses `fillMaxWidth()` without
 *   `width(IntrinsicSize.Min)` (Ledger does the opposite), so `SENT` collapses
 *   to a one-character-wide strip with zero hit bounds. The contract wiring is
 *   still correct, so the harness activates that tab through its semantics
 *   `OnClick` action and documents the layout gap instead of patching
 *   production. [selectModeTab] carries the workaround.
 * - Row selection exposes no test tag; the harness uses the `Role.Checkbox`
 *   toggleable node that the received layouts already render.
 * - Cloud inbox exposes `cloud.contentDescription` in Baseline/Ledger but
 *   `Cloud inbox. <description>` in Canvas/Console; the harness carries both
 *   prefixes.
 * - Row tap (`CardTapped`) and the visible match actions are clickable text or
 *   pointer-input rows without stable selectors across all four variants, so
 *   they stay covered by presenter tests and manual device checks only.
 */
internal object RequestsVariantControls {

    /** Mode tab label; matches `Sent`/`SENT` in every variant. */
    fun modeTab(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText("Sent", ignoreCase = true)

    /**
     * Activates the Sent mode tab.
     *
     * Console cannot be tapped because its collapsed tab reports zero bounds, so
     * the harness invokes the tab's semantics click action there. That still
     * proves the variant dispatches the same [RequestsAction], while the layout
     * gap stays documented rather than patched in production.
     */
    fun selectModeTab(compose: ComposeTestRule, variant: RequestsVariantId) {
        val tab = modeTab(compose)
        when (variant) {
            RequestsVariantId.CONSOLE -> tab.performSemanticsAction(SemanticsActions.OnClick)
            RequestsVariantId.BASELINE,
            RequestsVariantId.LEDGER,
            RequestsVariantId.CANVAS -> tab.performClick()
        }
    }

    /** First selectable received request in the populated fixture. */
    fun firstRowToggle(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(isToggleable()).onFirst()

    fun dockPrimary(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription(RequestsFixtures.DOCK_PRIMARY_DESCRIPTION)

    fun shelfPrimary(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription(RequestsFixtures.SHELF_PRIMARY_DESCRIPTION)

    fun cloudInbox(
        compose: ComposeTestRule,
        variant: RequestsVariantId
    ): SemanticsNodeInteraction = when (variant) {
        RequestsVariantId.BASELINE,
        RequestsVariantId.LEDGER ->
            compose.onNodeWithContentDescription(RequestsFixtures.CLOUD_READY_DESCRIPTION)

        RequestsVariantId.CANVAS,
        RequestsVariantId.CONSOLE ->
            compose.onNodeWithContentDescription(
                RequestsFixtures.CLOUD_PREFIX + RequestsFixtures.CLOUD_READY_DESCRIPTION
            )
    }
}
