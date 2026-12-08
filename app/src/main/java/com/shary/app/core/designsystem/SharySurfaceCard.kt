package com.shary.app.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Neutral row/card shell shared by list variants.
 *
 * It owns only presentation: shape, surface colour, border, optional selected
 * state, and elevation. It knows nothing about fields, contacts, requests,
 * gestures, or actions; callers supply content and behaviour.
 *
 * Selection defaults to the Shary selection colours, but variants can pass
 * their own container/border colours while keeping the same structure.
 */
@Composable
fun SharySurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = SharyDesignTokens.Shapes.card,
    containerColor: Color = SharyDesignTokens.Colors.surface,
    borderColor: Color = SharyDesignTokens.Colors.outline,
    borderWidth: Dp = 1.dp,
    selected: Boolean = false,
    selectedContainerColor: Color = SharyDesignTokens.Colors.selectionContainer,
    selectedBorderColor: Color = SharyDesignTokens.Colors.selectionBorder,
    selectedBorderWidth: Dp = borderWidth,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = if (selected) selectedContainerColor else containerColor,
        border = BorderStroke(
            width = if (selected) selectedBorderWidth else borderWidth,
            color = if (selected) selectedBorderColor else borderColor
        ),
        shadowElevation = shadowElevation
    ) {
        content()
    }
}
