package com.shary.app.ui.screens.login.presentation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.shary.app.core.variants.UiVariant

/**
 * Host-owned window chrome for the auth routes.
 *
 * The production sign-in screen paints the status bar with the violet hero
 * colour. The research layouts use a paper, ivory, or console background, so
 * the status bar has to follow the active variant instead of being hard-coded
 * inside a layout. Variants never touch `Window` or `Activity`.
 */
@Composable
fun ApplyAuthWindowChrome(variant: UiVariant) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    DisposableEffect(activity, variant) {
        val window = activity.window
        window.statusBarColor = authStatusBarArgb(variant).toInt()
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = authUsesLightStatusBarIcons(variant)
        onDispose { }
    }
}

/**
 * ARGB colour for the status bar.
 *
 * Kept as a plain `Long` so the mapping is unit-testable without Compose or
 * Android. The baseline value is `Violet600`; the others match the first
 * surface of each layout.
 */
fun authStatusBarArgb(variant: UiVariant): Long = when (variant) {
    UiVariant.BASELINE -> 0xFF6541D9L
    UiVariant.LEDGER -> 0xFFF7F6F2L
    UiVariant.CANVAS -> 0xFFFBF7F0L
    UiVariant.CONSOLE -> 0xFF0E1116L
}

/** True when the status bar background is light and needs dark icons. */
fun authUsesLightStatusBarIcons(variant: UiVariant): Boolean = when (variant) {
    UiVariant.BASELINE -> false
    UiVariant.LEDGER -> true
    UiVariant.CANVAS -> true
    UiVariant.CONSOLE -> false
}
