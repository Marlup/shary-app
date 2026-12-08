package com.shary.app.ui.screens.field.variants

import androidx.compose.ui.graphics.Color
import com.shary.app.ui.screens.field.contract.FieldTagUi

/**
 * Shared, design-neutral helpers for the Fields variant layouts. Keep this file
 * free of ViewModels, domain models, and feature state.
 */
internal fun relativeAgeLabel(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (epochMs <= 0L) return ""
    val delta = (nowMs - epochMs).coerceAtLeast(0L)
    val minutes = delta / 60_000L
    val hours = delta / 3_600_000L
    val days = delta / 86_400_000L
    val weeks = days / 7L
    val months = days / 30L
    return when {
        minutes < 1L -> "now"
        minutes < 60L -> "${minutes}m"
        hours < 24L -> "${hours}h"
        days < 7L -> "${days}d"
        weeks < 5L -> "${weeks}w"
        months < 12L -> "${months}mo"
        else -> "${days / 365L}y"
    }
}

internal fun FieldTagUi.variantColor(fallback: Color): Color =
    colorArgb?.let(::Color) ?: fallback
