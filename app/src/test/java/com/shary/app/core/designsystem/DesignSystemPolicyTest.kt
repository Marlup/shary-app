package com.shary.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shary.app.ui.theme.SharyRadius
import com.shary.app.ui.theme.SharyTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Pure policy tests for the variant-neutral design system. */
class DesignSystemPolicyTest {

    @Test
    fun tagDisplayNameFallsBackOnlyForNullBlankOrWhitespace() {
        assertEquals(UNKNOWN_TAG_NAME, (null as TagVisual?).displayName())
        assertEquals(UNKNOWN_TAG_NAME, TagVisual("   ").displayName())
        assertEquals("Work", TagVisual("  Work  ").displayName())
    }

    @Test
    fun tagDisplayColourFallsBackForMissingColour() {
        val fallback = Color(0xFF123456)

        assertEquals(fallback, (null as TagVisual?).displayColor(fallback))
        assertEquals(fallback, TagVisual("Work").displayColor(fallback))
        assertEquals(Color(0xFFABCDEF), TagVisual("Work", 0xFFABCDEF.toInt()).displayColor(fallback))
    }

    @Test
    fun unknownTagVisualUsesDesignSystemFallback() {
        assertEquals(UNKNOWN_TAG_NAME, TagVisual.Unknown.name)
        assertEquals(SharyDesignTokens.Colors.tagFallbackArgb, TagVisual.Unknown.colorArgb)
    }

    @Test
    fun deliveryStatusesMapToStableTones() {
        assertEquals(SharyStatusTone.Info, statusToneOf("RECEIVED"))
        assertEquals(SharyStatusTone.Warning, statusToneOf("PENDING"))
        assertEquals(SharyStatusTone.Success, statusToneOf("SENT"))
        assertEquals(SharyStatusTone.Warning, statusToneOf("PARTIAL"))
        assertEquals(SharyStatusTone.Danger, statusToneOf("FAILED"))
    }

    @Test
    fun statusToneLookupIsCaseInsensitiveAndTrims() {
        assertEquals(SharyStatusTone.Success, statusToneOf("  sent "))
        assertEquals(SharyStatusTone.Danger, statusToneOf("Failed"))
    }

    @Test
    fun unknownStatusAndTypedValueLabelsStayNeutral() {
        assertEquals(SharyStatusTone.Neutral, statusToneOf("TEXT"))
        assertEquals(SharyStatusTone.Neutral, statusToneOf(""))
        assertEquals(SharyStatusTone.Neutral, statusToneOf("SENSITIVE"))
    }

    @Test
    fun tagChipTokensMatchTheLegacyChipMetrics() {
        assertEquals(82.dp, SharyDesignTokens.Sizes.tagChipWidth)
        assertEquals(24.dp, SharyDesignTokens.Sizes.tagChipHeight)
        assertEquals(9.dp, SharyDesignTokens.Sizes.tagChipPaddingH)
        assertEquals(3.dp, SharyDesignTokens.Sizes.tagChipPaddingV)
        assertEquals(SharyRadius.chip, SharyDesignTokens.Shapes.tagChip)
        assertEquals(SharyTypography.labelMedium, SharyDesignTokens.Type.tagChip)
    }

    @Test
    fun everyToneResolvesOpaqueContainerAndContentColours() {
        SharyStatusTone.entries.forEach { tone ->
            assertNotEquals(0f, SharyStatusColors.container(tone).alpha)
            assertNotEquals(0f, SharyStatusColors.content(tone).alpha)
        }
    }
}
