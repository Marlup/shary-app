package com.shary.app.core.variants

import org.junit.Assert.assertEquals
import org.junit.Test

class UiVariantPolicyTest {

    @Test
    fun debugResolvesStoredVariant() {
        UiVariant.entries.forEach { stored ->
            assertEquals(stored, UiVariantPolicy.activeVariant(isDebug = true, stored = stored))
        }
    }

    @Test
    fun debugResolvesResearchVariants() {
        assertEquals(
            UiVariant.LEDGER,
            UiVariantPolicy.activeVariant(isDebug = true, stored = UiVariant.LEDGER)
        )
        assertEquals(
            UiVariant.CANVAS,
            UiVariantPolicy.activeVariant(isDebug = true, stored = UiVariant.CANVAS)
        )
        assertEquals(
            UiVariant.CONSOLE,
            UiVariantPolicy.activeVariant(isDebug = true, stored = UiVariant.CONSOLE)
        )
    }

    @Test
    fun releaseForcesBaselineRegardlessOfStoredVariant() {
        UiVariant.entries.forEach { stored ->
            assertEquals(
                UiVariant.BASELINE,
                UiVariantPolicy.activeVariant(isDebug = false, stored = stored)
            )
        }
    }
}
