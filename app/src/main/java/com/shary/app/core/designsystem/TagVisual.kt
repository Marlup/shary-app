package com.shary.app.core.designsystem

import androidx.compose.ui.graphics.Color

/** Neutral display name used when a tag is missing or blank. */
const val UNKNOWN_TAG_NAME: String = "Unknown"

/**
 * Variant-neutral projection of a tag.
 *
 * The design system never sees the domain `Tag` type. Hosts adapt domain or
 * contract tags to this shape once, at the boundary, and every variant renders
 * the same data.
 *
 * [colorArgb] is nullable so contract tags without a stored colour stay
 * distinguishable from a deliberate fallback colour. Use [displayColor] to
 * resolve the colour that should actually be painted.
 */
data class TagVisual(
    val name: String,
    val colorArgb: Int? = null
) {
    companion object {
        /** Chip shape used when no tag data is available at all. */
        val Unknown: TagVisual = TagVisual(
            name = UNKNOWN_TAG_NAME,
            colorArgb = SharyDesignTokens.Colors.tagFallbackArgb
        )
    }
}

/** Display name with the historical "Unknown" fallback for null or blank tags. */
fun TagVisual?.displayName(): String =
    this?.name?.trim()?.takeIf { it.isNotEmpty() } ?: UNKNOWN_TAG_NAME

/** Tag colour, or [fallback] when the tag carries no stored colour. */
fun TagVisual?.displayColor(fallback: Color): Color =
    this?.colorArgb?.let(::Color) ?: fallback
