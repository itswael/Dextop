package com.dextop.ui.desktop

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dextop.domain.model.AppInfo
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowContentType
import com.dextop.domain.model.WindowState
import com.dextop.domain.usecase.GetInstalledAppsUseCase
import com.dextop.domain.usecase.LaunchAppUseCase
import com.dextop.domain.usecase.ManageWindowUseCase
import com.dextop.domain.usecase.ResizeAnchor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the desktop environment on external display.
 * Manages windows, app launching, and desktop state.
 */
@HiltViewModel
class DesktopViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val launchAppUseCase: LaunchAppUseCase,
    private val manageWindowUseCase: ManageWindowUseCase
) : ViewModel() {

    private val _desktopState = MutableStateFlow(DesktopState())
    val desktopState: StateFlow<DesktopState> = _desktopState.asStateFlow()

    val installedApps: StateFlow<List<AppInfo>> = getInstalledAppsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Launches an app in a new desktop window.
     */
    fun launchApp(appInfo: AppInfo, displayId: Int) {
        viewModelScope.launch {
            _desktopState.update { it.copy(isLoading = true) }

            val screenSize = _desktopState.value.screenSize
            val result = launchAppUseCase(
                packageName = appInfo.packageName,
                displayId = displayId,
                initialPosition = calculateNextWindowPosition(),
                initialSize = Size(
                    width = (screenSize.width * 0.6f).coerceAtMost(1200f),
                    height = (screenSize.height * 0.7f).coerceAtMost(800f)
                )
            )

            when (result) {
                is LaunchAppUseCase.LaunchResult.Success -> {
                    addWindow(result.window)
                }
                is LaunchAppUseCase.LaunchResult.Error -> {
                    // Handle error - could show a toast or dialog
                    _desktopState.update { it.copy(errorMessage = result.message) }
                }
            }

            _desktopState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Opens a browser window with the specified URL.
     * If a browser window already exists, it will be focused instead.
     */
    fun openBrowser(url: String = "https://www.google.com") {
        // Check if a browser window already exists
        val existingBrowser = _desktopState.value.windows.find { it.packageName == "com.dextop.browser" }
        
        if (existingBrowser != null) {
            // Focus the existing browser window
            focusWindow(existingBrowser.id)
        } else {
            // Create a new browser window
            val window = DesktopWindow(
                title = "Browser",
                packageName = "com.dextop.browser",
                position = calculateNextWindowPosition(),
                size = Size(1000f, 700f),
                isFocused = true,
                contentType = WindowContentType.WebView(url)
            )
            addWindow(window)
        }
    }

    /**
     * Adds a new window to the desktop.
     */
    fun addWindow(window: DesktopWindow) {
        _desktopState.update { state ->
            val updatedWindows = manageWindowUseCase.bringToFront(window, state.windows)
            state.copy(windows = updatedWindows + window.withZOrder((updatedWindows.maxOfOrNull { it.zOrder } ?: 0) + 1))
        }
    }

    /**
     * Removes a window from the desktop.
     */
    fun closeWindow(windowId: String) {
        _desktopState.update { state ->
            state.copy(windows = state.windows.filter { it.id != windowId })
        }
    }

    /**
     * Moves a window to a new position.
     */
    fun moveWindow(windowId: String, delta: Offset) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val movedWindow = manageWindowUseCase.moveWindow(window, delta, state.screenSize)
            state.copy(windows = state.windows.map { if (it.id == windowId) movedWindow else it })
        }
    }

    /**
     * Resizes a window.
     */
    fun resizeWindow(windowId: String, delta: Offset, anchor: ResizeAnchor) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val resizedWindow = manageWindowUseCase.resizeWindow(
                window = window,
                delta = delta,
                anchor = anchor,
                screenSize = state.screenSize
            )
            state.copy(windows = state.windows.map { if (it.id == windowId) resizedWindow else it })
        }
    }

    /**
     * Brings a window to the front and focuses it.
     */
    fun focusWindow(windowId: String) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val updatedWindows = manageWindowUseCase.bringToFront(window, state.windows)
            state.copy(windows = updatedWindows)
        }
    }

    /**
     * Minimizes a window.
     */
    fun minimizeWindow(windowId: String) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val minimized = manageWindowUseCase.minimizeWindow(window)
            state.copy(windows = state.windows.map { if (it.id == windowId) minimized else it })
        }
    }

    /**
     * Maximizes or restores a window.
     */
    fun toggleMaximizeWindow(windowId: String) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val toggled = manageWindowUseCase.toggleMaximize(window, state.screenSize)
            state.copy(windows = state.windows.map { if (it.id == windowId) toggled else it })
        }
    }

    /**
     * Restores a minimized window.
     */
    fun restoreWindow(windowId: String) {
        _desktopState.update { state ->
            val window = state.windows.find { it.id == windowId } ?: return@update state
            val restored = manageWindowUseCase.restoreWindow(window)
            val updatedWindows = manageWindowUseCase.bringToFront(restored, state.windows)
            state.copy(windows = updatedWindows)
        }
    }

    /**
     * Shows the app launcher.
     */
    fun showAppLauncher() {
        _desktopState.update { it.copy(isAppLauncherVisible = true) }
    }

    /**
     * Hides the app launcher.
     */
    fun hideAppLauncher() {
        _desktopState.update { it.copy(isAppLauncherVisible = false) }
    }

    /**
     * Updates the screen size (called when display changes).
     */
    fun updateScreenSize(size: Size) {
        _desktopState.update { it.copy(screenSize = size) }
    }

    /**
     * Calculates the position for the next window using cascade layout.
     */
    private fun calculateNextWindowPosition(): Offset {
        val windows = _desktopState.value.windows
        if (windows.isEmpty()) {
            return Offset(100f, 100f)
        }

        val cascade = windows.size * 30f
        return Offset(
            x = (100f + cascade).coerceAtMost(400f),
            y = (100f + cascade).coerceAtMost(300f)
        )
    }

    /**
     * Clears any error message.
     */
    fun clearError() {
        _desktopState.update { it.copy(errorMessage = null) }
    }

    /**
     * Updates cursor position from trackpad input.
     */
    fun updateCursorPosition(delta: Offset) {
        _desktopState.update { state ->
            val newX = (state.cursorPosition.x + delta.x).coerceIn(0f, state.screenSize.width)
            val newY = (state.cursorPosition.y + delta.y).coerceIn(0f, state.screenSize.height)
            state.copy(cursorPosition = Offset(newX, newY))
        }
    }

    /**
     * Handles cursor click at current position.
     */
    fun handleCursorClick() {
        android.util.Log.d("Dextop", "handleCursorClick called")
        val state = _desktopState.value
        val clickPos = state.cursorPosition
        val screenHeight = state.screenSize.height
        val screenWidth = state.screenSize.width

        android.util.Log.d("Dextop", "Click at x=${clickPos.x}, y=${clickPos.y}, screen=${screenWidth}x${screenHeight}")

        // If app launcher is visible, set click flag for it to handle
        if (state.isAppLauncherVisible) {
            android.util.Log.d("Dextop", "App launcher is visible, setting click requested")
            _desktopState.update { it.copy(clickRequested = true) }
            return
        }

        // Check if clicking in taskbar area (bottom 128 pixels on 1080p)
        val taskbarHeightPx = 128f // Approximate pixels for 48dp
        if (clickPos.y >= screenHeight - taskbarHeightPx) {
            android.util.Log.d("Dextop", "Click in taskbar area")
            _desktopState.update { it.copy(clickRequested = true) }
            return
        }

        // Check if clicking on a window - set click flag for windows to handle
        // Expand bounds slightly to include window chrome (title bar, borders)
        val chromeExpansion = 50f // Extra pixels for window controls
        val clickedWindow = state.visibleWindows
            .sortedByDescending { it.zOrder }
            .firstOrNull { window ->
                clickPos.x >= window.position.x - chromeExpansion &&
                clickPos.x <= window.position.x + window.size.width + chromeExpansion &&
                clickPos.y >= window.position.y - chromeExpansion &&
                clickPos.y <= window.position.y + window.size.height + chromeExpansion
            }

        if (clickedWindow != null) {
            android.util.Log.d("Dextop", "Click on window: ${clickedWindow.title}")
            _desktopState.update { it.copy(clickRequested = true) }
            // Also focus the window
            focusWindow(clickedWindow.id)
        }
    }
    
    /**
     * Handles clicks within the taskbar area.
     */
    private fun handleTaskbarClick(clickPos: Offset, screenWidth: Float) {
        android.util.Log.d("Dextop", "Taskbar click at x=${clickPos.x}, y=${clickPos.y}")
        
        // App launcher button is at left: 8dp padding + 40dp button = ~128 pixels
        if (clickPos.x <= 160f) {
            // Toggle app launcher
            android.util.Log.d("Dextop", "Opening app launcher, current state: ${_desktopState.value.isAppLauncherVisible}")
            _desktopState.update { state ->
                state.copy(isAppLauncherVisible = !state.isAppLauncherVisible)
            }
            android.util.Log.d("Dextop", "App launcher state updated to: ${_desktopState.value.isAppLauncherVisible}")
            return
        }
        
        // Check window icons in taskbar
        // They start after app launcher + 16dp spacing = ~170 pixels
        // Each icon is ~36dp height, variable width
        val state = _desktopState.value
        if (state.windows.isNotEmpty()) {
            val iconStartX = 180f
            val iconWidth = 120f // Approximate width per window icon
            val iconSpacing = 24f
            
            state.windows.forEachIndexed { index, window ->
                val iconX = iconStartX + (index * (iconWidth + iconSpacing))
                if (clickPos.x >= iconX && clickPos.x <= iconX + iconWidth) {
                    // Click on this window's icon
                    if (window.state == WindowState.MINIMIZED) {
                        restoreWindow(window.id)
                    } else {
                        focusWindow(window.id)
                    }
                    return
                }
            }
        }
    }
    
    /**
     * Clears the click request flag after it's been processed.
     */
    fun clearClickRequest() {
        _desktopState.update { it.copy(clickRequested = false) }
    }

    /**
     * Handles right-click menu.
     */
    fun handleCursorRightClick() {
        // Future: Implement context menu
    }
}

/**
 * State of the desktop environment.
 */
data class DesktopState(
    val windows: List<DesktopWindow> = emptyList(),
    val screenSize: Size = Size(1920f, 1080f),
    val isAppLauncherVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val cursorPosition: Offset = Offset(960f, 540f), // Center of screen
    val clickRequested: Boolean = false // Flag to trigger click handling
) {
    /**
     * Gets visible windows (not minimized).
     */
    val visibleWindows: List<DesktopWindow>
        get() = windows.filter { it.state != WindowState.MINIMIZED }

    /**
     * Gets minimized windows.
     */
    val minimizedWindows: List<DesktopWindow>
        get() = windows.filter { it.state == WindowState.MINIMIZED }

    /**
     * Gets the focused window.
     */
    val focusedWindow: DesktopWindow?
        get() = windows.find { it.isFocused }

    /**
     * Gets windows sorted by z-order.
     */
    val windowsByZOrder: List<DesktopWindow>
        get() = windows.sortedBy { it.zOrder }
}
