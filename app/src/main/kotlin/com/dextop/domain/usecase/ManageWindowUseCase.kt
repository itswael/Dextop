package com.dextop.domain.usecase

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowState
import javax.inject.Inject

/**
 * Use case for managing desktop window operations.
 * Handles window manipulation (move, resize, focus, close).
 */
class ManageWindowUseCase @Inject constructor() {

    /**
     * Calculates new window position after a drag operation.
     * Ensures window stays within screen bounds.
     *
     * @param window Current window.
     * @param delta Drag delta.
     * @param screenSize Screen dimensions.
     * @return Updated window with new position.
     */
    fun moveWindow(
        window: DesktopWindow,
        delta: Offset,
        screenSize: Size
    ): DesktopWindow {
        val newX = (window.position.x + delta.x).coerceIn(
            0f,
            screenSize.width - window.size.width
        )
        val newY = (window.position.y + delta.y).coerceIn(
            0f,
            screenSize.height - window.size.height
        )

        return window.withPosition(Offset(newX, newY))
    }

    /**
     * Calculates new window size after a resize operation.
     * Enforces minimum and maximum size constraints.
     *
     * @param window Current window.
     * @param delta Resize delta.
     * @param anchor Resize anchor point (which corner/edge is being dragged).
     * @param screenSize Screen dimensions.
     * @return Updated window with new size and possibly new position.
     */
    fun resizeWindow(
        window: DesktopWindow,
        delta: Offset,
        anchor: ResizeAnchor,
        screenSize: Size,
        minSize: Size = Size(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT),
        maxSize: Size = screenSize
    ): DesktopWindow {
        var newWidth = window.size.width
        var newHeight = window.size.height
        var newX = window.position.x
        var newY = window.position.y

        when (anchor) {
            ResizeAnchor.TOP_LEFT -> {
                newWidth = (window.size.width - delta.x).coerceIn(minSize.width, maxSize.width)
                newHeight = (window.size.height - delta.y).coerceIn(minSize.height, maxSize.height)
                newX = window.position.x + (window.size.width - newWidth)
                newY = window.position.y + (window.size.height - newHeight)
            }
            ResizeAnchor.TOP_RIGHT -> {
                newWidth = (window.size.width + delta.x).coerceIn(minSize.width, maxSize.width)
                newHeight = (window.size.height - delta.y).coerceIn(minSize.height, maxSize.height)
                newY = window.position.y + (window.size.height - newHeight)
            }
            ResizeAnchor.BOTTOM_LEFT -> {
                newWidth = (window.size.width - delta.x).coerceIn(minSize.width, maxSize.width)
                newHeight = (window.size.height + delta.y).coerceIn(minSize.height, maxSize.height)
                newX = window.position.x + (window.size.width - newWidth)
            }
            ResizeAnchor.BOTTOM_RIGHT -> {
                newWidth = (window.size.width + delta.x).coerceIn(minSize.width, maxSize.width)
                newHeight = (window.size.height + delta.y).coerceIn(minSize.height, maxSize.height)
            }
            ResizeAnchor.LEFT -> {
                newWidth = (window.size.width - delta.x).coerceIn(minSize.width, maxSize.width)
                newX = window.position.x + (window.size.width - newWidth)
            }
            ResizeAnchor.RIGHT -> {
                newWidth = (window.size.width + delta.x).coerceIn(minSize.width, maxSize.width)
            }
            ResizeAnchor.TOP -> {
                newHeight = (window.size.height - delta.y).coerceIn(minSize.height, maxSize.height)
                newY = window.position.y + (window.size.height - newHeight)
            }
            ResizeAnchor.BOTTOM -> {
                newHeight = (window.size.height + delta.y).coerceIn(minSize.height, maxSize.height)
            }
        }

        return window
            .withSize(Size(newWidth, newHeight))
            .withPosition(Offset(newX, newY))
    }

    /**
     * Toggles window between normal and maximized states.
     *
     * @param window Current window.
     * @param screenSize Screen dimensions (excluding taskbar).
     * @return Updated window.
     */
    fun toggleMaximize(
        window: DesktopWindow,
        screenSize: Size,
        taskbarHeight: Float = TASKBAR_HEIGHT
    ): DesktopWindow {
        return when (window.state) {
            WindowState.MAXIMIZED -> {
                // Restore to normal (would need to store previous size/position)
                window.withState(WindowState.NORMAL)
            }
            else -> {
                // Maximize: fill screen except taskbar
                window
                    .withState(WindowState.MAXIMIZED)
                    .withPosition(Offset.Zero)
                    .withSize(Size(screenSize.width, screenSize.height - taskbarHeight))
            }
        }
    }

    /**
     * Minimizes a window.
     *
     * @param window Window to minimize.
     * @return Updated window.
     */
    fun minimizeWindow(window: DesktopWindow): DesktopWindow {
        return window.withState(WindowState.MINIMIZED)
    }

    /**
     * Restores a minimized window.
     *
     * @param window Window to restore.
     * @return Updated window.
     */
    fun restoreWindow(window: DesktopWindow): DesktopWindow {
        return window.withState(WindowState.NORMAL)
    }

    /**
     * Brings a window to front by updating its z-order.
     *
     * @param window Window to bring to front.
     * @param windows All current windows.
     * @return Updated list of windows with adjusted z-orders.
     */
    fun bringToFront(
        window: DesktopWindow,
        windows: List<DesktopWindow>
    ): List<DesktopWindow> {
        val maxZOrder = windows.maxOfOrNull { it.zOrder } ?: 0

        return windows.map { w ->
            when {
                w.id == window.id -> w.withZOrder(maxZOrder + 1).withFocus(true)
                else -> w.withFocus(false)
            }
        }
    }

    companion object {
        const val MIN_WINDOW_WIDTH = 300f
        const val MIN_WINDOW_HEIGHT = 200f
        const val TASKBAR_HEIGHT = 48f
    }
}

/**
 * Defines which part of the window is being used to resize.
 */
enum class ResizeAnchor {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM
}
