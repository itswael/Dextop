package com.dextop.ui

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.dextop.ui.desktop.DesktopPresentation
import com.dextop.ui.desktop.DesktopViewModel
import com.dextop.ui.phone.PhoneScreen
import com.dextop.ui.phone.PhoneViewModel
import com.dextop.ui.theme.DextopTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity that manages both phone and external display UIs.
 * Monitors for external display connection and launches desktop mode.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val phoneViewModel: PhoneViewModel by viewModels()
    private val desktopViewModel: DesktopViewModel by viewModels()

    private var desktopPresentation: DesktopPresentation? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DextopApp(
                phoneViewModel = phoneViewModel,
                desktopViewModel = desktopViewModel,
                onPresentationRequired = { display ->
                    // Create and show desktop presentation
                    desktopPresentation?.dismiss()
                    desktopPresentation = DesktopPresentation(
                        outerContext = this,
                        display = display,
                        viewModel = desktopViewModel
                    ).apply {
                        show()
                        // Update screen size in view model
                        desktopViewModel.updateScreenSize(getDisplaySize())
                    }
                },
                onPresentationDismiss = {
                    // Dismiss desktop presentation
                    desktopPresentation?.dismiss()
                    desktopPresentation = null
                }
            )
        }
    }

    override fun onDestroy() {
        desktopPresentation?.dismiss()
        desktopPresentation = null
        super.onDestroy()
    }
}

/**
 * Main composable that manages presentation lifecycle.
 */
@Composable
private fun DextopApp(
    phoneViewModel: PhoneViewModel,
    desktopViewModel: DesktopViewModel,
    onPresentationRequired: (android.view.Display) -> Unit,
    onPresentationDismiss: () -> Unit
) {
    val context = LocalContext.current
    val externalDisplay by phoneViewModel.externalDisplay.collectAsState()

    // Handle presentation lifecycle based on display connection
    LaunchedEffect(externalDisplay) {
        if (externalDisplay != null) {
            // External display connected - show desktop presentation
            val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = displayManager?.getDisplay(externalDisplay!!.displayId)
            if (display != null) {
                onPresentationRequired(display)
            }
        } else {
            // External display disconnected - dismiss presentation
            onPresentationDismiss()
        }
    }

    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            onPresentationDismiss()
        }
    }

    // Show phone UI
    DextopTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            PhoneScreen(
                externalDisplay = externalDisplay,
                onTrackpadDrag = { delta ->
                    desktopViewModel.updateCursorPosition(delta)
                },
                onTrackpadClick = {
                    Toast.makeText(context, "Click detected!", Toast.LENGTH_SHORT).show()
                    desktopViewModel.handleCursorClick()
                },
                onTrackpadRightClick = {
                    desktopViewModel.handleCursorRightClick()
                }
            )
        }
    }
}
