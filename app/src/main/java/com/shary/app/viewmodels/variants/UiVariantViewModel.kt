package com.shary.app.viewmodels.variants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shary.app.core.variants.UiVariant
import com.shary.app.core.variants.UiVariantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Exposes the persisted frontend variant selection.
 *
 * The selection is only consumed at the app boundary and by the debug-only
 * variant lab; feature screens read `LocalUiVariant` instead.
 */
@HiltViewModel
class UiVariantViewModel @Inject constructor(
    private val uiVariantRepository: UiVariantRepository
) : ViewModel() {

    val variant: StateFlow<UiVariant> = uiVariantRepository.variant.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UiVariant.BASELINE
    )

    fun select(variant: UiVariant) {
        viewModelScope.launch { uiVariantRepository.setVariant(variant) }
    }
}
