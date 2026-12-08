package com.shary.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shary.app.core.designsystem.TagVisual
import com.shary.app.core.designsystem.UNKNOWN_TAG_NAME
import com.shary.app.core.domain.types.enums.Tag
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * JVM tests for the host-side domain/contract to [TagVisual] adapters.
 *
 * These lock the legacy chip semantics the baseline Fields layout relied on, so
 * moving the chip into `core/designsystem` cannot change rendered values.
 */
class TagVisualAdapterTest {

    private val legacyFallbackArgb = Color.Gray.copy(alpha = 0.7f).toArgb()

    @Test
    fun nullDomainTagMapsToLegacyUnknownVisual() {
        val visual = (null as Tag?).toTagVisual()

        assertEquals(UNKNOWN_TAG_NAME, visual.name)
        assertEquals(legacyFallbackArgb, visual.colorArgb)
    }

    @Test
    fun domainUnknownTagMapsToLegacyUnknownVisual() {
        val visual = Tag.Unknown.toTagVisual()

        assertEquals(UNKNOWN_TAG_NAME, visual.name)
        assertEquals(legacyFallbackArgb, visual.colorArgb)
    }

    @Test
    fun domainEntryTagKeepsNameAndColour() {
        val colour = Color(0xFFDCD0FF)

        val visual = Tag.Entry("Personal", colour).toTagVisual()

        assertEquals("Personal", visual.name)
        assertEquals(colour.toArgb(), visual.colorArgb)
    }

    @Test
    fun contractTagWithoutColourPreservesLegacyUnknownFallback() {
        val visual = tagVisualOf(name = "Personal", colorArgb = null)

        assertEquals(UNKNOWN_TAG_NAME, visual.name)
        assertEquals(legacyFallbackArgb, visual.colorArgb)
    }

    @Test
    fun contractTagWithBlankNamePreservesLegacyUnknownFallback() {
        val visual = tagVisualOf(name = "   ", colorArgb = 0xFF112233.toInt())

        assertEquals(UNKNOWN_TAG_NAME, visual.name)
        assertEquals(legacyFallbackArgb, visual.colorArgb)
    }

    @Test
    fun contractTagTrimsNameAndKeepsColour() {
        val visual = tagVisualOf(name = "  Work  ", colorArgb = 0xFF445566.toInt())

        assertEquals("Work", visual.name)
        assertEquals(0xFF445566.toInt(), visual.colorArgb)
    }

    @Test
    fun composeColourOverloadMatchesArgbOverload() {
        val colour = Color(0xFF778899)

        assertEquals(
            tagVisualOf(name = "Work", colorArgb = colour.toArgb()),
            tagVisualOf(name = "Work", color = colour)
        )
    }

    @Test
    fun nullableContractAdapterHidesUnusableTags() {
        assertEquals(null, tagVisualOrNull(name = "", colorArgb = 0xFF112233.toInt()))
        assertEquals(null, tagVisualOrNull(name = "Work", colorArgb = null))
        assertEquals(
            TagVisual(name = "Work", colorArgb = 0xFF445566.toInt()),
            tagVisualOrNull(name = "  Work  ", colorArgb = 0xFF445566.toInt())
        )
    }
}
