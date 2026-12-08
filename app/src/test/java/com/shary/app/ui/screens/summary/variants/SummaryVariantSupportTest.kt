package com.shary.app.ui.screens.summary.variants

import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryTone
import org.junit.Assert.assertEquals
import org.junit.Test

class SummaryVariantSupportTest {

    @Test
    fun recipientMonogramUsesTheFirstTwoWords() {
        assertEquals("MS", summaryRecipientMonogram("Mara Solís", "mara@example.com"))
        assertEquals("DR", summaryRecipientMonogram("Dr. Riera", "clinic@riera.es"))
    }

    @Test
    fun recipientMonogramFallsBackToEmailThenPlaceholder() {
        assertEquals("NO", summaryRecipientMonogram("Northwind", "billing@northwind.studio"))
        assertEquals("BI", summaryRecipientMonogram("", "billing@northwind.studio"))
        assertEquals("?", summaryRecipientMonogram("   ", "   "))
    }

    @Test
    fun toneGlyphsPairEveryToneWithATextualMarker() {
        assertEquals("✓", summaryToneGlyph(SummaryTone.SUCCESS))
        assertEquals("!", summaryToneGlyph(SummaryTone.WARNING))
        assertEquals("!", summaryToneGlyph(SummaryTone.DANGER))
        assertEquals("i", summaryToneGlyph(SummaryTone.INFO))
        assertEquals("•", summaryToneGlyph(SummaryTone.NEUTRAL))
    }

    @Test
    fun methodGlyphsDistinguishEmailAndCloud() {
        assertEquals("✉", summaryMethodGlyph(SummaryMethodKind.EMAIL))
        assertEquals("☁", summaryMethodGlyph(SummaryMethodKind.CLOUD))
    }
}
