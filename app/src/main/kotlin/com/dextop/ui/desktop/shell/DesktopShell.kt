package com.dextop.ui.desktop.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dextop.domain.model.AppInfo
import com.dextop.domain.usecase.ResizeAnchor
import com.dextop.ui.desktop.DesktopState
import com.dextop.ui.desktop.cursor.Cursor
import com.dextop.ui.desktop.launcher.AppLauncher
import com.dextop.ui.desktop.window.WindowContainer
import androidx.compose.ui.geometry.Offset

/**
 * Main desktop shell composable.
 * Layered structure: Wallpaper → WindowContainer → Taskbar → AppLauncher → Cursor
 */
@Composable
fun DesktopShell(
    state: DesktopState,
    installedApps: List<AppInfo>,
    onLaunchApp: (AppInfo, Int) -> Unit,
    onCloseWindow: (String) -> Unit,
    onMoveWindow: (String, Offset) -> Unit,
    onResizeWindow: (String, Offset, ResizeAnchor) -> Unit,
    onFocusWindow: (String) -> Unit,
    onMinimizeWindow: (String) -> Unit,
    onMaximizeWindow: (String) -> Unit,
    onRestoreWindow: (String) -> Unit,
    onShowAppLauncher: () -> Unit,
    onHideAppLauncher: () -> Unit,
    onBrowserClick: () -> Unit,
    onClearClickRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Layer 1: Wallpaper
        Wallpaper()

        // Layer 2: Window Container (for app window frames)
        WindowContainer(
            windows = state.visibleWindows,
            focusedWindowId = state.focusedWindow?.id,
            cursorPosition = state.cursorPosition,
            clickRequested = state.clickRequested,
            onCloseWindow = onCloseWindow,
            onMoveWindow = onMoveWindow,
            onResizeWindow = onResizeWindow,
            onFocusWindow = onFocusWindow,
            onMinimizeWindow = onMinimizeWindow,
            onMaximizeWindow = onMaximizeWindow,
            onClickProcessed = onClearClickRequest,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 48.dp) // Reserve space for taskbar
        )

        // Layer 3: Taskbar (always on top)
        Taskbar(
            windows = state.windows,
            cursorPosition = state.cursorPosition,
            clickRequested = state.clickRequested,
            onAppLauncherClick = onShowAppLauncher,
            onBrowserClick = onBrowserClick,
            onWindowClick = { windowId ->
                val window = state.windows.find { it.id == windowId }
                if (window != null) {
                    if (window.state == com.dextop.domain.model.WindowState.MINIMIZED) {
                        onRestoreWindow(windowId)
                    } else {
                        onFocusWindow(windowId)
                    }
                }
            },
            onClickProcessed = onClearClickRequest,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Layer 4: App Launcher Dialog (when visible)
        if (state.isAppLauncherVisible) {
            android.util.Log.d("Dextop", "Rendering AppLauncher dialog")
            AppLauncher(
                apps = installedApps,
                cursorPosition = state.cursorPosition,
                clickRequested = state.clickRequested,
                onAppClick = { app ->
                    android.util.Log.d("Dextop", "App clicked: ${app.appName}")
                    onLaunchApp(app, 0) // Display ID will be set by the presentation
                    onHideAppLauncher()
                },
                onDismiss = {
                    android.util.Log.d("Dextop", "AppLauncher dismissed")
                    onHideAppLauncher()
                },
                onClickProcessed = onClearClickRequest,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            android.util.Log.d("Dextop", "App launcher not visible")
        }

        // Layer 5: Cursor (always on top)
        Cursor(
            position = state.cursorPosition,
            modifier = Modifier
        )
    }
}
