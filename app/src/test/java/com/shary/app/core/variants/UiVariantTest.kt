package com.shary.app.core.variants

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UiVariantTest {

    @Test
    fun fromStorageFallsBackToBaselineWhenMissing() {
        assertEquals(UiVariant.BASELINE, UiVariant.fromStorage(null))
    }

    @Test
    fun fromStorageFallsBackToBaselineWhenUnknown() {
        assertEquals(UiVariant.BASELINE, UiVariant.fromStorage("unknown-variant"))
    }

    @Test
    fun everyStorageKeyRoundTrips() {
        UiVariant.entries.forEach { variant ->
            assertEquals(variant, UiVariant.fromStorage(variant.storageKey))
        }
    }

    @Test
    fun storageKeysAreUnique() {
        val storageKeys = UiVariant.entries.map { it.storageKey }
        assertEquals(storageKeys.size, storageKeys.toSet().size)
        storageKeys.forEach { storageKey ->
            assertNotEquals("", storageKey)
        }
    }

    @Test
    fun labelsAreNonBlank() {
        UiVariant.entries.forEach { variant ->
            assertTrue(variant.label.isNotBlank())
        }
    }
}
