package com.shary.app.di

import com.shary.app.ui.variants.BaselineRenderers
import com.shary.app.ui.variants.VariantRenderers
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Standard flavor: the production binary only links the baseline renderer. */
@Module
@InstallIn(SingletonComponent::class)
object StandardVariantRenderersModule {
    @Provides
    @Singleton
    fun provideVariantRenderers(): VariantRenderers = BaselineRenderers
}
