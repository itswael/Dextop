package com.dextop.data.manager

import android.content.Context
import android.hardware.display.DisplayManager
import android.util.Size
import android.view.Display
import com.dextop.domain.model.DisplayInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager class for detecting and monitoring external displays.
 * Wraps Android DisplayManager and provides a reactive interface.
 */
@Singleton
class ExternalDisplayManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    /**
     * Observes external display connection state.
     * Emits DisplayInfo when an external display is connected,
     * null when no external display is present.
     *
     * @return Flow emitting external display state changes.
     */
    fun observeExternalDisplay(): Flow<DisplayInfo?> = callbackFlow {
        // Send initial state
        trySend(getExternalDisplayInfo())

        // Listen for display changes
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                val display = displayManager.getDisplay(displayId)
                if (display != null && isExternalDisplay(display)) {
                    trySend(display.toDisplayInfo())
                }
            }

            override fun onDisplayRemoved(displayId: Int) {
                // Check if any external display is still connected
                trySend(getExternalDisplayInfo())
            }

            override fun onDisplayChanged(displayId: Int) {
                val display = displayManager.getDisplay(displayId)
                if (display != null && isExternalDisplay(display)) {
                    trySend(display.toDisplayInfo())
                }
            }
        }

        displayManager.registerDisplayListener(listener, null)

        awaitClose {
            displayManager.unregisterDisplayListener(listener)
        }
    }.distinctUntilChanged()

    /**
     * Gets the currently connected external display, if any.
     *
     * @return DisplayInfo if external display exists, null otherwise.
     */
    fun getExternalDisplayInfo(): DisplayInfo? {
        return getAllDisplays()
            .firstOrNull { isExternalDisplay(it) }
            ?.toDisplayInfo()
    }

    /**
     * Gets all currently connected displays.
     *
     * @return List of all Display objects.
     */
    fun getAllDisplays(): List<Display> {
        return displayManager.displays.toList()
    }

    /**
     * Checks if a display is an external display.
     * External displays are non-default displays (display ID != 0).
     *
     * @param display Display to check.
     * @return True if display is external.
     */
    private fun isExternalDisplay(display: Display): Boolean {
        // Display ID 0 is the built-in display
        // External displays have ID > 0
        return display.displayId != Display.DEFAULT_DISPLAY
    }

    /**
     * Converts Android Display to our DisplayInfo model.
     */
    private fun Display.toDisplayInfo(): DisplayInfo {
        val mode = this.mode
        val size = Size(mode.physicalWidth, mode.physicalHeight)

        return DisplayInfo(
            displayId = displayId,
            name = name ?: "External Display",
            resolution = size,
            densityDpi = mode.physicalHeight.let {
                // Calculate DPI from display metrics
                val metrics = android.util.DisplayMetrics()
                getRealMetrics(metrics)
                metrics.densityDpi
            },
            refreshRate = mode.refreshRate,
            isConnected = true
        )
    }
}
