package com.dextop.domain.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import java.util.UUID

/**
 * Represents a desktop window in the window management system.
 *
 * @property id Unique identifier for this window instance.
 * @property title Window title displayed in the title bar.
 * @property packageName Package name of the app (if applicable).
 * @property position Top-left corner position of the window.
 * @property size Window dimensions.
 * @property state Current window state (normal, minimized, maximized).
 * @property zOrder Z-order for window stacking (higher = on top).
 * @property isFocused Whether this window currently has focus.
 * @property contentType Type of content displayed in the window.
 */
data class DesktopWindow(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val packageName: String? = null,
    val position: Offset,
    val size: Size,
    val state: WindowState = WindowState.NORMAL,
    val zOrder: Int = 0,
    val isFocused: Boolean = false,
    val contentType: WindowContentType
) {
    /**
     * Creates a copy with updated position.
     */
    fun withPosition(newPosition: Offset): DesktopWindow {
        return copy(position = newPosition)
    }

    /**
     * Creates a copy with updated size.
     */
    fun withSize(newSize: Size): DesktopWindow {
        return copy(size = newSize)
    }

    /**
     * Creates a copy with updated state.
     */
    fun withState(newState: WindowState): DesktopWindow {
        return copy(state = newState)
    }

    /**
     * Creates a copy with updated focus.
     */
    fun withFocus(focused: Boolean): DesktopWindow {
        return copy(isFocused = focused)
    }

    /**
     * Creates a copy with updated z-order.
     */
    fun withZOrder(order: Int): DesktopWindow {
        return copy(zOrder = order)
    }

    /**
     * Checks if the window contains the given point.
     */
    fun contains(point: Offset): Boolean {
        return point.x >= position.x &&
                point.x <= position.x + size.width &&
                point.y >= position.y &&
                point.y <= position.y + size.height
    }
}

/**
 * Defines the type of content displayed in a window.
 */
sealed class WindowContentType {
    /**
     * Window displays an Android Activity.
     */
    data class Activity(val packageName: String, val className: String? = null) : WindowContentType()

    /**
     * Window displays a WebView with a URL.
     */
    data class WebView(val url: String) : WindowContentType()

    /**
     * Window displays custom Compose content.
     */
    data class Custom(val contentId: String) : WindowContentType()
}
