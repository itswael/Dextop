package com.dextop.domain.repository

import com.dextop.domain.model.DisplayInfo
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing external displays.
 * Abstracts display detection, monitoring, and information retrieval.
 */
interface DisplayRepository {
    /**
     * Observes external display connection state.
     * Emits DisplayInfo when an external display is connected,
     * or null when disconnected.
     *
     * @return Flow emitting current external display state.
     */
    fun observeExternalDisplay(): Flow<DisplayInfo?>

    /**
     * Gets the currently connected external display, if any.
     *
     * @return DisplayInfo if external display is connected, null otherwise.
     */
    suspend fun getExternalDisplay(): DisplayInfo?

    /**
     * Gets all currently connected displays (including primary).
     *
     * @return List of all connected displays.
     */
    suspend fun getAllDisplays(): List<DisplayInfo>

    /**
     * Checks if an external display is currently connected.
     *
     * @return True if external display is connected.
     */
    suspend fun isExternalDisplayConnected(): Boolean
}
