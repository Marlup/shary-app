package com.shary.app.ui.screens.field.variants.harness

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/**
 * Resolves the production controls that dispatch a given Fields action in each
 * variant, using only text, content descriptions, and semantics that already
 * exist in the layouts.
 *
 * Every gap is documented here instead of adding test tags to production code.
 * Known gaps in the current layouts:
 *
 * - Ledger's cloud-inbox control exposes only the visible label `Cloud`; it has
 *   no content description, unlike Baseline/Canvas/Console.
 * - Clear-selection is an icon with a content description in Baseline
 *   (`Deselect all`) and Ledger (`Clear selection`), but a count label in Canvas
 *   (`1 selected`) and Console (`1 SEL`).
 * - The sort trigger label is `Key`/`KEY` depending on the variant and is
 *   clickable only on the trigger, never on the list header.
 * - The selected-count label is derived from [state.selectedCount], so the
 *   count-sensitive selectors assume the one-selected fixture.
 */
internal object FieldsVariantControls {

    fun addField(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText("Add field")

    fun cloudInbox(compose: ComposeTestRule, variant: FieldsVariantId): SemanticsNodeInteraction =
        when (variant) {
            FieldsVariantId.LEDGER -> compose.onNodeWithText("Cloud")
            FieldsVariantId.BASELINE,
            FieldsVariantId.CANVAS,
            FieldsVariantId.CONSOLE ->
                compose.onNodeWithContentDescription(FieldsFixtures.CLOUD_ACCESSIBILITY_LABEL)
        }

    /** A filter value that never appears as a row tag, so the chip is unambiguous. */
    fun tagFilter(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(FieldsFixtures.FILTER_ONLY, ignoreCase = true)

    /** First selectable row checkbox in the one-selected fixture. */
    fun firstSelectionToggle(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onAllNodes(isToggleable()).onFirst()

    fun clearSelection(compose: ComposeTestRule, variant: FieldsVariantId): SemanticsNodeInteraction =
        when (variant) {
            FieldsVariantId.BASELINE -> compose.onNodeWithContentDescription("Deselect all")
            FieldsVariantId.LEDGER -> compose.onNodeWithContentDescription("Clear selection")
            FieldsVariantId.CANVAS -> compose.onNodeWithText("1 selected")
            FieldsVariantId.CONSOLE -> compose.onNodeWithText("1 SEL")
        }

    fun sortTrigger(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNode(
            hasText(FieldsFixtures.SORT_TRIGGER_LABEL, ignoreCase = true) and hasClickAction()
        )

    fun sortOption(compose: ComposeTestRule): SemanticsNodeInteraction =
        compose.onNodeWithText(FieldsFixtures.SORT_OPTION_TEXT)
}
