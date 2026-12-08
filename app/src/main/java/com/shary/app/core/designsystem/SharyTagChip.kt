package com.shary.app.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/**
 * Neutral tag chip with the exact visual output of the legacy
 * `ui/components/TagChip`.
 *
 * Colours, size, padding, typography, radius, alignment, and the luminance
 * threshold for foreground colour are intentionally identical so migrating a
 * caller cannot introduce a visual diff.
 */
@Composable
fun SharyTagChip(
    tag: TagVisual?,
    modifier: Modifier = Modifier
) {
    val bg = tag.displayColor(SharyDesignTokens.Colors.tagFallback)
    val fg = if (bg.luminance() < 0.45f) {
        Color.White
    } else {
        SharyDesignTokens.Colors.onSurface
    }

    Text(
        text = (tag?.name ?: UNKNOWN_TAG_NAME).uppercase(),
        style = SharyDesignTokens.Type.tagChip,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier
            .width(SharyDesignTokens.Sizes.tagChipWidth)
            .height(SharyDesignTokens.Sizes.tagChipHeight)
            .background(bg, SharyDesignTokens.Shapes.tagChip)
            .padding(
                horizontal = SharyDesignTokens.Sizes.tagChipPaddingH,
                vertical = SharyDesignTokens.Sizes.tagChipPaddingV
            )
    )
}
