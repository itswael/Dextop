package com.dextop.domain.usecase

import com.dextop.domain.model.AppInfo
import com.dextop.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case for retrieving installed applications.
 * Handles filtering and sorting of apps for desktop compatibility.
 */
class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: AppRepository
) {
    /**
     * Gets all desktop-compatible applications.
     * Returns apps sorted alphabetically by name.
     *
     * @return Flow emitting sorted list of desktop-compatible apps.
     */
    operator fun invoke(): Flow<List<AppInfo>> {
        return appRepository.getDesktopCompatibleApps()
            .map { apps -> apps.sortedBy { it.appName.lowercase() } }
    }

    /**
     * Gets all installed apps including system apps.
     *
     * @param includeSystemApps Whether to include system applications.
     * @return Flow emitting sorted list of all apps.
     */
    fun getAllApps(includeSystemApps: Boolean = false): Flow<List<AppInfo>> {
        return appRepository.getInstalledApps(includeSystemApps)
            .map { apps -> apps.sortedBy { it.appName.lowercase() } }
    }

    /**
     * Searches for apps matching the query.
     *
     * @param query Search query.
     * @return Flow emitting filtered app list.
     */
    fun searchApps(query: String): Flow<List<AppInfo>> {
        return appRepository.searchApps(query)
            .map { apps -> apps.sortedBy { it.appName.lowercase() } }
    }
}
