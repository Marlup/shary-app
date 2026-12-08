package com.shary.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.shary.app.ui.theme.DestructiveBg
import com.shary.app.ui.theme.DestructiveText
import com.shary.app.ui.theme.SelectionCardBg
import com.shary.app.ui.theme.SharyRadius
import com.shary.app.ui.theme.SharySpacing
import com.shary.app.ui.theme.SharyTypography
import com.shary.app.ui.theme.SurfaceMid
import com.shary.app.ui.theme.SurfaceWhite
import com.shary.app.ui.theme.TagMintBg
import com.shary.app.ui.theme.TagMintText
import com.shary.app.ui.theme.TagPeachBg
import com.shary.app.ui.theme.TagPeachText
import com.shary.app.ui.theme.TagSkyBg
import com.shary.app.ui.theme.TagSkyText
import com.shary.app.ui.theme.TagVioletBg
import com.shary.app.ui.theme.TagVioletText
import com.shary.app.ui.theme.TextMuted
import com.shary.app.ui.theme.Violet200
import com.shary.app.ui.theme.Violet300
import com.shary.app.ui.theme.Violet600
import com.shary.app.ui.theme.Violet900

/**
 * Design tokens for variant-neutral UI.
 *
 * Every value here aliases the existing Shary theme (`ui/theme`) so the design
 * system never introduces a second palette, type scale, spacing scale, or set
 * of radii. Variants should read these tokens instead of hard-coding literals
 * when they build new layouts.
 */
object SharyDesignTokens {

    object Colors {
        val surface: Color = SurfaceWhite
        val surfaceMuted: Color = SurfaceMid
        val onSurface: Color = Violet900
        val textMuted: Color = TextMuted
        val outline: Color = Violet200
        val outlineStrong: Color = Violet300
        val accent: Color = Violet600

        val selectionContainer: Color = SelectionCardBg
        val selectionBorder: Color = Violet600

        /** Domain-compatible fallback for tags without a stored colour. */
        val tagFallback: Color = Color.Gray.copy(alpha = 0.7f)
        val tagFallbackArgb: Int = tagFallback.toArgb()

        val neutralContainer: Color = TagVioletBg
        val neutralContent: Color = TagVioletText
        val infoContainer: Color = TagSkyBg
        val infoContent: Color = TagSkyText
        val successContainer: Color = TagMintBg
        val successContent: Color = TagMintText
        val warningContainer: Color = TagPeachBg
        val warningContent: Color = TagPeachText
        val dangerContainer: Color = DestructiveBg
        val dangerContent: Color = DestructiveText
    }

    object Type {
        val tagChip = SharyTypography.labelMedium
        val statusBadge = SharyTypography.labelSmall
    }

    object Shapes {
        val tagChip = SharyRadius.chip
        val statusBadge = SharyRadius.chip
        val card = SharyRadius.card
        val avatar = SharyRadius.avatar
    }

    object Spacing {
        val xxs = SharySpacing.xxs
        val xs = SharySpacing.xs
        val sm = SharySpacing.sm
        val md = SharySpacing.md
        val lg = SharySpacing.lg
        val xl = SharySpacing.xl
        val cardPaddingH = SharySpacing.cardPaddingH
        val cardPaddingV = SharySpacing.cardPaddingV
        val screenPaddingH = SharySpacing.screenPaddingH
    }

    object Sizes {
        val tagChipWidth = 82.dp
        val tagChipHeight = 24.dp
        val tagChipPaddingH = 9.dp
        val tagChipPaddingV = 3.dp
        val statusBadgePaddingH = 8.dp
        val statusBadgePaddingV = 3.dp
    }
}
