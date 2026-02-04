package com.dextop.ui.desktop.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowState
import com.dextop.ui.theme.TaskbarBackground
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Desktop taskbar component.
 * Displays app launcher, running apps, and system tray.
 */
@Composable
fun Taskbar(
    windows: List<DesktopWindow>,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onAppLauncherClick: () -> Unit,
    onWindowClick: (String) -> Unit,
    onBrowserClick: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        color = TaskbarBackground,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Launcher Button
            AppLauncherButton(
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onClick = onAppLauncherClick,
                onClickProcessed = onClickProcessed
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Browser Button
            BrowserButton(
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onClick = onBrowserClick,
                onClickProcessed = onClickProcessed
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Running Apps
            RunningApps(
                windows = windows,
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onWindowClick = onWindowClick,
                onClickProcessed = onClickProcessed,
                modifier = Modifier.weight(1f)
            )

            // System Tray
            SystemTray()
        }
    }
}

/**
 * App launcher button (start menu equivalent).
 */
@Composable
private fun AppLauncherButton(
    cursorPosition: Offset,
    clickRequested: Boolean,
    onClick: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var buttonBounds by remember { mutableStateOf(Rect.Zero) }
    val isHovered = buttonBounds.contains(cursorPosition)
    
    // Handle click detection
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            if (isHovered) {
                android.util.Log.d("Dextop", "App launcher button clicked")
                onClick()
            }
            onClickProcessed()
        }
    }
    
    Box(
        modifier = modifier
            .size(40.dp)
            .onGloballyPositioned { coordinates ->
                buttonBounds = coordinates.boundsInWindow()
            }
            .clip(CircleShape)
            .background(
                if (isHovered) 
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                else 
                    MaterialTheme.colorScheme.primary
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Apps,
            contentDescription = "App Launcher",
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Displays icons for running apps.
 */
@Composable
private fun RunningApps(
    windows: List<DesktopWindow>,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onWindowClick: (String) -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        windows.forEach { window ->
            WindowTaskbarItem(
                window = window,
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onClick = { onWindowClick(window.id) },
                onClickProcessed = onClickProcessed
            )
        }
    }
}

/**
 * Individual window item in the taskbar.
 */
@Composable
private fun WindowTaskbarItem(
    window: DesktopWindow,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onClick: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var itemBounds by remember { mutableStateOf(Rect.Zero) }
    val isHovered = itemBounds.contains(cursorPosition)
    
    // Handle click detection
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            if (isHovered) {
                android.util.Log.d("Dextop", "Taskbar window item clicked: ${window.title}")
                onClick()
            }
            onClickProcessed()
        }
    }
    
    val isMinimized = window.state == WindowState.MINIMIZED
    val isFocused = window.isFocused && !isMinimized

    Surface(
        modifier = modifier
            .height(36.dp)
            .onGloballyPositioned { coordinates ->
                itemBounds = coordinates.boundsInWindow()
            }
            .clip(RoundedCornerShape(6.dp)),
        color = when {
            isHovered -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            isFocused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else -> Color.White.copy(alpha = 0.1f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // App indicator dot
            Icon(
                imageVector = Icons.Default.Circle,
                contentDescription = null,
                modifier = Modifier.size(8.dp),
                tint = when {
                    isFocused -> MaterialTheme.colorScheme.primary
                    isMinimized -> Color.Gray
                    else -> Color.White
                }
            )

            // App name
            Text(
                text = window.title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = 1,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

/**
 * System tray with clock, battery, network icons.
 */
@Composable
private fun SystemTray(
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            delay(1000) // Update every second
        }
    }

    Row(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Network indicator
        Icon(
            imageVector = Icons.Default.Wifi,
            contentDescription = "Network",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )

        // Battery indicator
        Icon(
            imageVector = Icons.Default.BatteryFull,
            contentDescription = "Battery",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )

        // Clock
        Text(
            text = currentTime,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Browser button to open web browser window.
 */
@Composable
private fun BrowserButton(
    cursorPosition: Offset,
    clickRequested: Boolean,
    onClick: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var buttonBounds by remember { mutableStateOf(Rect.Zero) }
    val isHovered = buttonBounds.contains(cursorPosition)
    
    // Handle click detection
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            if (isHovered) {
                android.util.Log.d("Dextop", "Browser button clicked")
                onClick()
            }
            onClickProcessed()
        }
    }
    
    Box(
        modifier = modifier
            .size(40.dp)
            .onGloballyPositioned { coordinates ->
                buttonBounds = coordinates.boundsInWindow()
            }
            .clip(CircleShape)
            .background(
                if (isHovered) 
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                else 
                    MaterialTheme.colorScheme.secondary
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "Browser",
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}
