package com.dextop.domain.repository

import com.dextop.domain.model.AppInfo
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing installed applications.
 * Provides access to app metadata and launch capabilities.
 */
interface AppRepository {
    /**
     * Gets all installed user applications.
     *
     * @param includeSystemApps Whether to include system applications.
     * @return Flow emitting list of installed apps.
     */
    fun getInstalledApps(includeSystemApps: Boolean = false): Flow<List<AppInfo>>

    /**
     * Gets applications suitable for desktop mode.
     * Filters apps that support multi-window or resizeable activities.
     *
     * @return Flow emitting list of desktop-compatible apps.
     */
    fun getDesktopCompatibleApps(): Flow<List<AppInfo>>

    /**
     * Searches for apps matching the given query.
     *
     * @param query Search query (matches app name or package name).
     * @return Flow emitting filtered app list.
     */
    fun searchApps(query: String): Flow<List<AppInfo>>

    /**
     * Gets detailed information about a specific app.
     *
     * @param packageName The package name of the app.
     * @return AppInfo if found, null otherwise.
     */
    suspend fun getAppInfo(packageName: String): AppInfo?

    /**
     * Refreshes the cached app list.
     */
    suspend fun refreshAppList()
}
