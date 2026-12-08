package com.shary.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shary.app.core.designsystem.SharyTagChip
import com.shary.app.core.domain.types.enums.Tag

/**
 * Compatibility wrapper for existing Contacts/Requests/dialog callers.
 *
 * Rendering is delegated to the neutral [SharyTagChip] through [toTagVisual],
 * so the legacy chip and the design-system chip share one implementation.
 */
@Composable
fun TagChip(
    tag: Tag?,
    modifier: Modifier = Modifier
) {
    SharyTagChip(tag = tag.toTagVisual(), modifier = modifier)
}
