package com.shary.app.core.variants

import kotlinx.coroutines.flow.Flow

/**
 * Persists the selected frontend variant for local research builds.
 *
 * Feature screens must not depend on this repository; the selection is resolved
 * once at the navigation boundary and provided through `LocalUiVariant`.
 */
interface UiVariantRepository {
    val variant: Flow<UiVariant>

    suspend fun setVariant(variant: UiVariant)
}
