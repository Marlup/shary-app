package com.shary.app.ui.screens.summary.variants

import com.shary.app.ui.screens.summary.contract.SummaryMethodKind
import com.shary.app.ui.screens.summary.contract.SummaryTone

/**
 * Pure display helpers shared by the review variants.
 *
 * Variants may not depend on each other, so the tiny pieces of presentation
 * math they all need live here. Everything is pure Kotlin and unit-tested.
 */

/** Two-letter monogram for a recipient blob; falls back to email, then "?". */
fun summaryRecipientMonogram(name: String, address: String): String {
    val source = name.trim().ifBlank { address.trim() }
    val parts = source.split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

/**
 * Text glyph paired with a tone so delivery/handoff status is never conveyed by
 * colour alone. Layouts render it next to the status label.
 */
fun summaryToneGlyph(tone: SummaryTone): String = when (tone) {
    SummaryTone.SUCCESS -> "✓"
    SummaryTone.WARNING -> "!"
    SummaryTone.DANGER -> "!"
    SummaryTone.INFO -> "i"
    SummaryTone.NEUTRAL -> "•"
}

fun summaryMethodGlyph(kind: SummaryMethodKind): String = when (kind) {
    SummaryMethodKind.EMAIL -> "✉"
    SummaryMethodKind.CLOUD -> "☁"
}
