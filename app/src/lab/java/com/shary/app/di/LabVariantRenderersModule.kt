package com.shary.app.di

import com.shary.app.ui.variants.LabVariantRenderers
import com.shary.app.ui.variants.VariantRenderers
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Lab flavor: all research layouts stay available behind the debug selector. */
@Module
@InstallIn(SingletonComponent::class)
object LabVariantRenderersModule {
    @Provides
    @Singleton
    fun provideVariantRenderers(): VariantRenderers = LabVariantRenderers
}
