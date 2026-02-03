package com.dextop.domain.usecase

import com.dextop.domain.model.DisplayInfo
import com.dextop.domain.repository.DisplayRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing external display connection state.
 * Provides a clean interface for the UI layer to react to display changes.
 */
class ObserveExternalDisplayUseCase @Inject constructor(
    private val displayRepository: DisplayRepository
) {
    /**
     * Observes external display connection state.
     *
     * @return Flow emitting DisplayInfo when connected, null when disconnected.
     */
    operator fun invoke(): Flow<DisplayInfo?> {
        return displayRepository.observeExternalDisplay()
    }

    /**
     * Checks if an external display is currently connected.
     *
     * @return True if external display is connected.
     */
    suspend fun isConnected(): Boolean {
        return displayRepository.isExternalDisplayConnected()
    }
}
