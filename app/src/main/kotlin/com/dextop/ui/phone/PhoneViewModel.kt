package com.dextop.ui.phone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dextop.domain.model.DisplayInfo
import com.dextop.domain.usecase.ObserveExternalDisplayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel for the phone screen.
 * Monitors external display connection state.
 */
@HiltViewModel
class PhoneViewModel @Inject constructor(
    observeExternalDisplayUseCase: ObserveExternalDisplayUseCase
) : ViewModel() {

    /**
     * Current external display state.
     * Null when no external display is connected.
     */
    val externalDisplay: StateFlow<DisplayInfo?> = observeExternalDisplayUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}
