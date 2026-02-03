package com.dextop.domain.model

import android.graphics.drawable.Drawable

/**
 * Represents information about an installed application.
 *
 * @property packageName Unique package identifier.
 * @property appName Human-readable application name.
 * @property icon Application icon drawable.
 * @property supportsMultiWindow Whether the app explicitly supports multi-window mode.
 * @property supportsResizeableActivity Whether the app supports resizeable activities.
 * @property isSystemApp Whether this is a system application.
 */
data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val supportsMultiWindow: Boolean,
    val supportsResizeableActivity: Boolean,
    val isSystemApp: Boolean
) {
    /**
     * Returns true if the app is suitable for desktop mode.
     * Generally, we prefer non-system apps that support multi-window.
     */
    fun isSuitableForDesktop(): Boolean {
        return !isSystemApp && (supportsMultiWindow || supportsResizeableActivity)
    }
}
