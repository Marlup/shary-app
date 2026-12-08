package com.shary.app.infrastructure.persistance.repositories

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shary.app.core.variants.UiVariant
import com.shary.app.core.variants.UiVariantRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.uiVariantDataStore by preferencesDataStore("ui_variant_prefs")

@Singleton
class UiVariantRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : UiVariantRepository {

    private companion object {
        val UI_VARIANT_KEY = stringPreferencesKey("ui_variant")
    }

    override val variant: Flow<UiVariant> = context.uiVariantDataStore.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map { prefs ->
            UiVariant.fromStorage(prefs[UI_VARIANT_KEY])
        }

    override suspend fun setVariant(variant: UiVariant) {
        context.uiVariantDataStore.edit { prefs ->
            prefs[UI_VARIANT_KEY] = variant.storageKey
        }
    }
}
