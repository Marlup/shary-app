package com.shary.app.ui.screens.field.variants

import org.junit.Assert.assertEquals
import org.junit.Test

class FieldsVariantSupportTest {
    private val now = 1_700_000_000_000L

    @Test
    fun relativeAgeUsesCompactUnits() {
        assertEquals("now", relativeAgeLabel(now - 30_000L, now))
        assertEquals("5m", relativeAgeLabel(now - 5 * 60_000L, now))
        assertEquals("2h", relativeAgeLabel(now - 2 * 3_600_000L, now))
        assertEquals("3d", relativeAgeLabel(now - 3 * 86_400_000L, now))
        assertEquals("2w", relativeAgeLabel(now - 14 * 86_400_000L, now))
        assertEquals("3mo", relativeAgeLabel(now - 95 * 86_400_000L, now))
        assertEquals("1y", relativeAgeLabel(now - 400 * 86_400_000L, now))
    }

    @Test
    fun missingDateProducesNoAge() {
        assertEquals("", relativeAgeLabel(0L, now))
    }
}
