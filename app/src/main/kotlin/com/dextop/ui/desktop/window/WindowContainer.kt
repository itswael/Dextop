package com.dextop.ui.desktop.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.usecase.ResizeAnchor

/**
 * Container for all desktop windows.
 * Renders windows in z-order and handles window interactions.
 */
@Composable
fun WindowContainer(
    windows: List<DesktopWindow>,
    focusedWindowId: String?,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onCloseWindow: (String) -> Unit,
    onMoveWindow: (String, Offset) -> Unit,
    onResizeWindow: (String, Offset, ResizeAnchor) -> Unit,
    onFocusWindow: (String) -> Unit,
    onMinimizeWindow: (String) -> Unit,
    onMaximizeWindow: (String) -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Sort windows by z-order (lowest first, so highest renders on top)
        windows.sortedBy { it.zOrder }.forEach { window ->
            DesktopWindowFrame(
                window = window,
                isFocused = window.id == focusedWindowId,
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onClose = { 
                    onCloseWindow(window.id)
                    onClickProcessed()
                },
                onMove = { delta -> onMoveWindow(window.id, delta) },
                onResize = { delta, anchor -> onResizeWindow(window.id, delta, anchor) },
                onFocus = { onFocusWindow(window.id) },
                onMinimize = { 
                    onMinimizeWindow(window.id)
                    onClickProcessed()
                },
                onMaximize = { 
                    onMaximizeWindow(window.id)
                    onClickProcessed()
                }
            )
        }
    }
}
