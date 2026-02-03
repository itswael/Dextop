package com.dextop.data.repository

import com.dextop.data.manager.ExternalDisplayManager
import com.dextop.domain.model.DisplayInfo
import com.dextop.domain.repository.DisplayRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of DisplayRepository.
 * Delegates to ExternalDisplayManager for display detection and monitoring.
 */
@Singleton
class DisplayRepositoryImpl @Inject constructor(
    private val externalDisplayManager: ExternalDisplayManager
) : DisplayRepository {

    override fun observeExternalDisplay(): Flow<DisplayInfo?> {
        return externalDisplayManager.observeExternalDisplay()
    }

    override suspend fun getExternalDisplay(): DisplayInfo? {
        return externalDisplayManager.getExternalDisplayInfo()
    }

    override suspend fun getAllDisplays(): List<DisplayInfo> {
        return externalDisplayManager.getAllDisplays()
            .map { display ->
                val mode = display.mode
                val size = android.util.Size(mode.physicalWidth, mode.physicalHeight)
                val metrics = android.util.DisplayMetrics()
                display.getRealMetrics(metrics)

                DisplayInfo(
                    displayId = display.displayId,
                    name = display.name ?: "Display ${display.displayId}",
                    resolution = size,
                    densityDpi = metrics.densityDpi,
                    refreshRate = mode.refreshRate,
                    isConnected = true
                )
            }
    }

    override suspend fun isExternalDisplayConnected(): Boolean {
        return getExternalDisplay() != null
    }
}
