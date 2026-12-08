package com.shary.app.ui.variants

import androidx.compose.runtime.staticCompositionLocalOf
import com.shary.app.core.variants.UiVariant

/**
 * The variant resolved once at the navigation/app boundary.
 *
 * Feature hosts and variant layouts read this local. They must not read the
 * variant repository, DataStore, or debug switcher directly.
 */
val LocalUiVariant = staticCompositionLocalOf { UiVariant.BASELINE }
