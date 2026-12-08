package com.shary.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.designsystem.TagVisual
import com.shary.app.core.domain.types.enums.Tag
import com.shary.app.core.domain.types.enums.safeColor
import com.shary.app.core.domain.types.enums.safeTagString

/**
 * Host-side adapter from the domain tag model to the neutral design-system
 * [TagVisual].
 *
 * This file lives in `ui/components` on purpose: the design system must not
 * import `core.domain`, and variants must not import `core.domain` either. The
 * adapter is therefore the single place that knows both worlds.
 */
fun Tag?.toTagVisual(): TagVisual =
    TagVisual(
        name = safeTagString(),
        colorArgb = safeColor().toArgb()
    )

/**
 * Adapts a display-ready contract tag (`name` + optional ARGB colour) while
 * preserving the legacy chip semantics used by the baseline Fields layout:
 *
 * - blank name -> neutral "Unknown" chip;
 * - missing colour -> neutral "Unknown" chip;
 * - otherwise -> trimmed name with the stored colour.
 *
 * The legacy `Tag.fromString` behaved the same way, so this keeps the baseline
 * pixel-identical for colourless and blank tags.
 */
fun tagVisualOf(name: String, colorArgb: Int?): TagVisual =
    if (name.isBlank() || colorArgb == null) {
        TagVisual.Unknown
    } else {
        TagVisual(name = name.trim(), colorArgb = colorArgb)
    }

/**
 * Variant adapter for surfaces that hide the chip when there is no usable tag
 * (current Contacts baseline behaviour): blank names and missing colours yield
 * `null` instead of the neutral "Unknown" chip.
 */
fun tagVisualOrNull(name: String, colorArgb: Int?): TagVisual? =
    if (name.isBlank() || colorArgb == null) null else TagVisual(name.trim(), colorArgb)

/** Convenience for callers that already have a Compose colour. */
fun tagVisualOf(name: String, color: Color?): TagVisual =
    tagVisualOf(name, color?.toArgb())
