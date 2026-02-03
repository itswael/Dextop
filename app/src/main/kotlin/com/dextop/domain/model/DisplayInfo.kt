package com.dextop.domain.model

import android.util.Size

/**
 * Represents information about an external display.
 *
 * @property displayId Unique identifier for the display.
 * @property name Human-readable display name.
 * @property resolution Display resolution in pixels.
 * @property densityDpi Display density in DPI.
 * @property refreshRate Refresh rate in Hz.
 * @property isConnected Whether the display is currently connected.
 */
data class DisplayInfo(
    val displayId: Int,
    val name: String,
    val resolution: Size,
    val densityDpi: Int,
    val refreshRate: Float,
    val isConnected: Boolean
) {
    /**
     * Returns a formatted string representation of the resolution.
     */
    fun getResolutionString(): String {
        return "${resolution.width} × ${resolution.height}"
    }

    /**
     * Calculates the display's diagonal size in inches (approximate).
     */
    fun getDiagonalInches(): Float {
        val widthInches = resolution.width / densityDpi.toFloat()
        val heightInches = resolution.height / densityDpi.toFloat()
        return kotlin.math.sqrt(widthInches * widthInches + heightInches * heightInches)
    }
}
