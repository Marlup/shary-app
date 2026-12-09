package com.shary.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shary.app.core.variants.UiVariant

/**
 * Material theme overlay for the research variants.
 *
 * The variant screens hardcode their own palette for primary surfaces. This
 * overlay covers the shared Material surfaces they do not own: dialogs, bottom
 * sheets, dropdown menus, snackbars, switches, and the generic top bar. Baseline
 * is a no-op so the production theme remains exactly [SharyTheme].
 */
@Composable
fun VariantTheme(
    variant: UiVariant,
    content: @Composable () -> Unit
) {
    when (variant) {
        UiVariant.BASELINE -> content()
        UiVariant.LEDGER -> MaterialTheme(
            colorScheme = LedgerScheme,
            typography = ledgerTypography,
            shapes = LedgerShapes,
            content = content
        )
        UiVariant.CANVAS -> MaterialTheme(
            colorScheme = CanvasScheme,
            typography = canvasTypography,
            shapes = CanvasShapes,
            content = content
        )
        UiVariant.CONSOLE -> MaterialTheme(
            colorScheme = ConsoleScheme,
            typography = consoleTypography,
            shapes = ConsoleShapes,
            content = content
        )
    }
}

private val LedgerScheme = lightColorScheme(
    primary = Color(0xFF0F5C4A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4F0EA),
    onPrimaryContainer = Color(0xFF0F5C4A),
    secondary = Color(0xFF6E6C64),
    onSecondary = Color.White,
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF131619),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF131619),
    surfaceDim = Color(0xFFE7E6DF),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBFAF5),
    surfaceContainer = Color(0xFFF3F2EC),
    surfaceContainerHigh = Color(0xFFEDECE5),
    surfaceContainerHighest = Color(0xFFE7E6DF),
    surfaceVariant = Color(0xFFEFEEE8),
    onSurfaceVariant = Color(0xFF6E6C64),
    outline = Color(0xFFC8C3B6),
    outlineVariant = Color(0xFFDDD9CF),
    error = Color(0xFF9A3C1C),
    onError = Color.White,
    errorContainer = Color(0xFFF6E4DC),
    onErrorContainer = Color(0xFF7A2E12)
)

private val CanvasScheme = lightColorScheme(
    primary = Color(0xFFB4522F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E9E1),
    onPrimaryContainer = Color(0xFF7E3218),
    secondary = Color(0xFF2F6F68),
    onSecondary = Color.White,
    background = Color(0xFFFBF7F0),
    onBackground = Color(0xFF26201B),
    surface = Color(0xFFFFFDF9),
    onSurface = Color(0xFF26201B),
    surfaceDim = Color(0xFFEFE7DB),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFDF9),
    surfaceContainer = Color(0xFFFBF7F0),
    surfaceContainerHigh = Color(0xFFF5EFE5),
    surfaceContainerHighest = Color(0xFFEFE7DB),
    surfaceVariant = Color(0xFFF1ECE3),
    onSurfaceVariant = Color(0xFF7A6F63),
    outline = Color(0xFFE7DED2),
    outlineVariant = Color(0xFFE7DED2),
    error = Color(0xFFA33126),
    onError = Color.White,
    errorContainer = Color(0xFFF8E3DF),
    onErrorContainer = Color(0xFF7E241C)
)

private val ConsoleScheme = darkColorScheme(
    primary = Color(0xFFC8F24E),
    onPrimary = Color(0xFF16210A),
    primaryContainer = Color(0xFF26331A),
    onPrimaryContainer = Color(0xFFD8F98A),
    secondary = Color(0xFF5AD7E8),
    onSecondary = Color(0xFF06191C),
    background = Color(0xFF0E1116),
    onBackground = Color(0xFFE9EEF3),
    surface = Color(0xFF151A20),
    onSurface = Color(0xFFE9EEF3),
    surfaceDim = Color(0xFF0B0E12),
    surfaceBright = Color(0xFF2B3540),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF12171C),
    surfaceContainer = Color(0xFF1B222B),
    surfaceContainerHigh = Color(0xFF232C36),
    surfaceContainerHighest = Color(0xFF2B3540),
    surfaceVariant = Color(0xFF1B222B),
    onSurfaceVariant = Color(0xFF94A1AE),
    outline = Color(0xFF33404D),
    outlineVariant = Color(0xFF262F3A),
    error = Color(0xFFFF7A6B),
    onError = Color(0xFF2A0A06),
    errorContainer = Color(0xFF3A1714),
    onErrorContainer = Color(0xFFFFB4AA)
)

private val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

private val CanvasShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val ConsoleShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(9.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

private val ledgerTypography = SharyTypography.withFonts(
    display = OutfitFamily,
    body = OutfitFamily,
    label = JetBrainsMonoFamily
)

private val canvasTypography = SharyTypography.withFonts(
    display = GupterFamily,
    body = OutfitFamily,
    label = OutfitFamily
)

private val consoleTypography = SharyTypography.withFonts(
    display = JetBrainsMonoFamily,
    body = JetBrainsMonoFamily,
    label = JetBrainsMonoFamily
)

private fun Typography.withFonts(
    display: FontFamily,
    body: FontFamily,
    label: FontFamily
): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = display),
    displayMedium = displayMedium.copy(fontFamily = display),
    displaySmall = displaySmall.copy(fontFamily = display),
    headlineLarge = headlineLarge.copy(fontFamily = display),
    headlineMedium = headlineMedium.copy(fontFamily = display),
    headlineSmall = headlineSmall.copy(fontFamily = display),
    titleLarge = titleLarge.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    titleMedium = titleMedium.copy(fontFamily = body),
    titleSmall = titleSmall.copy(fontFamily = body),
    bodyLarge = bodyLarge.copy(fontFamily = body),
    bodyMedium = bodyMedium.copy(fontFamily = body),
    bodySmall = bodySmall.copy(fontFamily = body),
    labelLarge = labelLarge.copy(fontFamily = label),
    labelMedium = labelMedium.copy(fontFamily = label),
    labelSmall = labelSmall.copy(fontFamily = label)
)
