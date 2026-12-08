package com.shary.app.infrastructure.di

import android.content.Context
import com.shary.app.core.variants.UiVariantRepository
import com.shary.app.infrastructure.persistance.repositories.UiVariantRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UiVariantModule {

    @Provides
    @Singleton
    fun provideUiVariantRepository(
        @ApplicationContext context: Context
    ): UiVariantRepository = UiVariantRepositoryImpl(context)
}
