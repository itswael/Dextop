package com.dextop.ui.desktop

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.dextop.ui.desktop.shell.DesktopShell
import com.dextop.ui.theme.DextopTheme

/**
 * Presentation class for rendering the desktop environment on an external display.
 * Extends Android's Presentation API to create a secondary window.
 */
class DesktopPresentation(
    outerContext: Context,
    display: Display,
    private val viewModel: DesktopViewModel
) : Presentation(outerContext, display), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    
    // Store the display ID for launching apps
    private val displayId: Int = display.displayId

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure window for full-screen desktop mode
        window?.let { window ->
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }

        savedStateRegistryController.performRestore(savedInstanceState)

        // Create the Compose view
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(this@DesktopPresentation)
            setViewTreeViewModelStoreOwner(this@DesktopPresentation)
            setViewTreeSavedStateRegistryOwner(this@DesktopPresentation)
            setContent {
                DesktopContent(viewModel, displayId)
            }
        }

        setContentView(composeView)

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onStart() {
        super.onStart()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }

    override fun onStop() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onStop()
    }

    override fun dismiss() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.dismiss()
    }

    /**
     * Gets the display size.
     */
    fun getDisplaySize(): androidx.compose.ui.geometry.Size {
        val metrics = android.util.DisplayMetrics()
        window?.windowManager?.defaultDisplay?.getRealMetrics(metrics)
        return androidx.compose.ui.geometry.Size(
            width = metrics.widthPixels.toFloat(),
            height = metrics.heightPixels.toFloat()
        )
    }
}

/**
 * Composable content for the desktop display.
 */
@Composable
private fun DesktopContent(viewModel: DesktopViewModel, displayId: Int) {
    val desktopState by viewModel.desktopState.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    DextopTheme(isDesktopMode = true) {
        DesktopShell(
            state = desktopState,
            installedApps = installedApps,
            onLaunchApp = { app, _ ->
                // Use the presentation's display ID
                viewModel.launchApp(app, displayId)
            },
            onCloseWindow = viewModel::closeWindow,
            onMoveWindow = viewModel::moveWindow,
            onResizeWindow = viewModel::resizeWindow,
            onFocusWindow = viewModel::focusWindow,
            onMinimizeWindow = viewModel::minimizeWindow,
            onMaximizeWindow = viewModel::toggleMaximizeWindow,
            onRestoreWindow = viewModel::restoreWindow,
            onShowAppLauncher = viewModel::showAppLauncher,
            onHideAppLauncher = viewModel::hideAppLauncher,
            onBrowserClick = { viewModel.openBrowser("https://www.google.com") },
            onClearClickRequest = viewModel::clearClickRequest
        )
    }
}
