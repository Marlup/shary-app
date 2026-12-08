package com.shary.app.ui.screens.login.presentation

import com.shary.app.core.variants.UiVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthWindowChromeTest {

    @Test
    fun baselineKeepsTheVioletStatusBarWithLightIcons() {
        assertEquals(0xFF6541D9L, authStatusBarArgb(UiVariant.BASELINE))
        assertFalse(authUsesLightStatusBarIcons(UiVariant.BASELINE))
    }

    @Test
    fun ledgerAndCanvasUseTheirPaperSurfaceWithDarkIcons() {
        assertEquals(0xFFF7F6F2L, authStatusBarArgb(UiVariant.LEDGER))
        assertEquals(0xFFFBF7F0L, authStatusBarArgb(UiVariant.CANVAS))
        assertTrue(authUsesLightStatusBarIcons(UiVariant.LEDGER))
        assertTrue(authUsesLightStatusBarIcons(UiVariant.CANVAS))
    }

    @Test
    fun consoleUsesTheDarkCommandSurfaceWithLightIcons() {
        assertEquals(0xFF0E1116L, authStatusBarArgb(UiVariant.CONSOLE))
        assertFalse(authUsesLightStatusBarIcons(UiVariant.CONSOLE))
    }

    @Test
    fun everyVariantHasADistinctStatusBarSurface() {
        assertEquals(
            UiVariant.entries.size,
            UiVariant.entries.map(::authStatusBarArgb).distinct().size
        )
    }
}
