package com.shary.app.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow

/**
 * Semantic tone for delivery, request, and value-kind badges.
 *
 * The tone is resolved from the label so hosts only pass display strings. This
 * keeps the design system free of request/field enums while still giving
 * RECEIVED/PENDING/SENT/PARTIAL/FAILED a stable, consistent treatment.
 */
enum class SharyStatusTone {
    Neutral,
    Info,
    Success,
    Warning,
    Danger
}

object SharyStatusPolicy {
    fun toneOf(label: String): SharyStatusTone = when (label.trim().uppercase()) {
        "RECEIVED" -> SharyStatusTone.Info
        "PENDING", "PARTIAL", "WAITING" -> SharyStatusTone.Warning
        "SENT", "DELIVERED", "COMPLETE", "COMPLETED", "READY", "SUCCESS" ->
            SharyStatusTone.Success
        "FAILED", "ERROR", "DENIED", "REJECTED", "REVOKED" -> SharyStatusTone.Danger
        else -> SharyStatusTone.Neutral
    }
}

/** Pure, testable tone lookup for a display label. */
fun statusToneOf(label: String): SharyStatusTone = SharyStatusPolicy.toneOf(label)

object SharyStatusColors {
    fun container(tone: SharyStatusTone): Color = when (tone) {
        SharyStatusTone.Neutral -> SharyDesignTokens.Colors.neutralContainer
        SharyStatusTone.Info -> SharyDesignTokens.Colors.infoContainer
        SharyStatusTone.Success -> SharyDesignTokens.Colors.successContainer
        SharyStatusTone.Warning -> SharyDesignTokens.Colors.warningContainer
        SharyStatusTone.Danger -> SharyDesignTokens.Colors.dangerContainer
    }

    fun content(tone: SharyStatusTone): Color = when (tone) {
        SharyStatusTone.Neutral -> SharyDesignTokens.Colors.neutralContent
        SharyStatusTone.Info -> SharyDesignTokens.Colors.infoContent
        SharyStatusTone.Success -> SharyDesignTokens.Colors.successContent
        SharyStatusTone.Warning -> SharyDesignTokens.Colors.warningContent
        SharyStatusTone.Danger -> SharyDesignTokens.Colors.dangerContent
    }
}

/**
 * Small neutral badge for status labels (RECEIVED/PENDING/SENT/PARTIAL/FAILED)
 * and for sensitivity or typed-value labels.
 *
 * The default tone comes from [SharyStatusPolicy]; callers may override it for
 * labels that are not delivery states.
 */
@Composable
fun SharyStatusBadge(
    label: String,
    modifier: Modifier = Modifier,
    tone: SharyStatusTone = SharyStatusPolicy.toneOf(label)
) {
    Text(
        text = label.uppercase(),
        style = SharyDesignTokens.Type.statusBadge,
        color = SharyStatusColors.content(tone),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(
                color = SharyStatusColors.container(tone),
                shape = SharyDesignTokens.Shapes.statusBadge
            )
            .padding(
                horizontal = SharyDesignTokens.Sizes.statusBadgePaddingH,
                vertical = SharyDesignTokens.Sizes.statusBadgePaddingV
            )
    )
}
