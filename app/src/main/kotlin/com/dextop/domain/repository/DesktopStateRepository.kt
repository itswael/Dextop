package com.dextop.domain.repository

import com.dextop.domain.model.DesktopWindow
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for persisting and restoring desktop state.
 * Handles window positions, open apps, and desktop configuration.
 */
interface DesktopStateRepository {
    /**
     * Saves the current desktop state.
     *
     * @param windows List of open windows with their positions and states.
     */
    suspend fun saveDesktopState(windows: List<DesktopWindow>)

    /**
     * Restores the previously saved desktop state.
     *
     * @return List of windows to restore, or empty list if no saved state.
     */
    suspend fun restoreDesktopState(): List<DesktopWindow>

    /**
     * Clears all saved desktop state.
     */
    suspend fun clearDesktopState()

    /**
     * Saves user preferences for the desktop environment.
     *
     * @param key Preference key.
     * @param value Preference value.
     */
    suspend fun savePreference(key: String, value: String)

    /**
     * Gets a user preference value.
     *
     * @param key Preference key.
     * @param defaultValue Default value if preference doesn't exist.
     * @return Preference value or default.
     */
    suspend fun getPreference(key: String, defaultValue: String): String

    /**
     * Observes changes to a specific preference.
     *
     * @param key Preference key.
     * @return Flow emitting preference value changes.
     */
    fun observePreference(key: String): Flow<String?>
}
