package com.dextop.ui.desktop.window

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowContentType
import com.dextop.domain.usecase.ResizeAnchor
import com.dextop.ui.theme.WindowBorder
import com.dextop.ui.theme.WindowChrome
import kotlin.math.roundToInt

/**
 * Desktop window frame with title bar, borders, and resize handles.
 * Wraps window content and provides window chrome (title bar, buttons).
 */
@Composable
fun DesktopWindowFrame(
    window: DesktopWindow,
    isFocused: Boolean,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onClose: () -> Unit,
    onMove: (Offset) -> Unit,
    onResize: (Offset, ResizeAnchor) -> Unit,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    // Convert stored pixel dimensions into dp for Compose sizing
    val windowWidthDp = with(density) { window.size.width.toDp() }
    val windowHeightDp = with(density) { window.size.height.toDp() }

    Surface(
        modifier = modifier
            .offset {
                IntOffset(
                    window.position.x.roundToInt(),
                    window.position.y.roundToInt()
                )
            }
            .size(
                width = windowWidthDp,
                height = windowHeightDp
            )
            .shadow(
                elevation = if (isFocused) 16.dp else 4.dp,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) MaterialTheme.colorScheme.primary else WindowBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .pointerInput(Unit) {
                detectDragGestures { _, _ ->
                    if (!isFocused) {
                        onFocus()
                    }
                }
            },
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Title Bar
            WindowTitleBar(
                title = window.title,
                isFocused = isFocused,
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onMove = onMove,
                onClose = onClose,
                onMinimize = onMinimize,
                onMaximize = onMaximize,
                onFocus = onFocus,
                onClickProcessed = onClickProcessed
            )

            // Window Content
            WindowContent(
                window = window,
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onClickProcessed = onClickProcessed,
                modifier = Modifier.weight(1f)
            )
        }

        // Resize Handles (only when focused)
        if (isFocused) {
            ResizeHandles(onResize = onResize)
        }
    }
}

/**
 * Window title bar with drag handle and control buttons.
 */
@Composable
private fun WindowTitleBar(
    title: String,
    isFocused: Boolean,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onMove: (Offset) -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onFocus: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onFocus() },
                    onDrag = { _, dragAmount ->
                        onMove(dragAmount)
                    }
                )
            },
        color = if (isFocused) WindowChrome else WindowChrome.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Window Title
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            // Control Buttons
            WindowControlButtons(
                cursorPosition = cursorPosition,
                clickRequested = clickRequested,
                onMinimize = onMinimize,
                onMaximize = onMaximize,
                onClose = onClose,
                onClickProcessed = onClickProcessed
            )
        }
    }
}

/**
 * Window control buttons (minimize, maximize, close).
 */
@Composable
private fun WindowControlButtons(
    cursorPosition: Offset,
    clickRequested: Boolean,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onClose: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var minimizeBounds by remember { mutableStateOf(Rect.Zero) }
    var maximizeBounds by remember { mutableStateOf(Rect.Zero) }
    var closeBounds by remember { mutableStateOf(Rect.Zero) }
    
    val isMinimizeHovered = minimizeBounds.contains(cursorPosition)
    val isMaximizeHovered = maximizeBounds.contains(cursorPosition)
    val isCloseHovered = closeBounds.contains(cursorPosition)
    
    // Handle clicks
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            android.util.Log.d("Dextop", "WindowControlButtons: clickRequested=true, cursor at (${cursorPosition.x}, ${cursorPosition.y})")
            android.util.Log.d("Dextop", "WindowControlButtons: close bounds=$closeBounds, hovered=$isCloseHovered")
            android.util.Log.d("Dextop", "WindowControlButtons: maximize bounds=$maximizeBounds, hovered=$isMaximizeHovered")
            android.util.Log.d("Dextop", "WindowControlButtons: minimize bounds=$minimizeBounds, hovered=$isMinimizeHovered")
            when {
                isCloseHovered -> {
                    android.util.Log.d("Dextop", "WindowControlButtons: Executing CLOSE")
                    onClose()
                    onClickProcessed()
                }
                isMaximizeHovered -> {
                    android.util.Log.d("Dextop", "WindowControlButtons: Executing MAXIMIZE")
                    onMaximize()
                    onClickProcessed()
                }
                isMinimizeHovered -> {
                    android.util.Log.d("Dextop", "WindowControlButtons: Executing MINIMIZE")
                    onMinimize()
                    onClickProcessed()
                }
                else -> {
                    android.util.Log.d("Dextop", "WindowControlButtons: No button hovered, processing click anyway")
                    onClickProcessed()
                }
            }
        }
    }
    
    Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
    ) {
        // Minimize
        Box(
            modifier = Modifier
                .size(24.dp)
                .onGloballyPositioned { coordinates ->
                    minimizeBounds = coordinates.boundsInWindow()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Minimize,
                contentDescription = "Minimize",
                tint = if (isMinimizeHovered) Color.White else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
        }

        // Maximize/Restore
        Box(
            modifier = Modifier
                .size(24.dp)
                .onGloballyPositioned { coordinates ->
                    maximizeBounds = coordinates.boundsInWindow()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CropSquare,
                contentDescription = "Maximize",
                tint = if (isMaximizeHovered) Color.White else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
        }

        // Close
        Box(
            modifier = Modifier
                .size(24.dp)
                .onGloballyPositioned { coordinates ->
                    closeBounds = coordinates.boundsInWindow()
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isCloseHovered) Color.Red else Color.Red.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Window content area.
 * Renders different content types (Activity, WebView, Custom).
 */
@Composable
private fun WindowContent(
    window: DesktopWindow,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        when (val contentType = window.contentType) {
            is WindowContentType.Activity -> {
                // Note: Android doesn't allow regular apps to embed other apps
                // This would require system-level permissions or custom ROM
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = window.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "App is running in Android multi-window mode",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = "Check your device screen or swipe from edge to see it",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Note: Android prevents apps from embedding other apps' content for security.\\nTry the Browser button for embedded content that works!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            is WindowContentType.WebView -> {
                // WebView is fully functional and embeddable
                WebViewWindow(
                    url = contentType.url,
                    cursorPosition = cursorPosition,
                    clickRequested = clickRequested,
                    onClickProcessed = onClickProcessed,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is WindowContentType.Custom -> {
                // Custom content
                Text(
                    text = "Custom content",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

/**
 * Resize handles at corners and edges.
 */
@Composable
private fun ResizeHandles(
    onResize: (Offset, ResizeAnchor) -> Unit,
    modifier: Modifier = Modifier
) {
    // Smaller, more subtle handles
    val handleSize = 8.dp
    val handleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Top-left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-handleSize / 2), y = (-handleSize / 2))
                .size(handleSize)
                .background(handleColor, CircleShape)
                .pointerInput(ResizeAnchor.TOP_LEFT) {
                    detectDragGestures { _, dragAmount ->
                        onResize(dragAmount, ResizeAnchor.TOP_LEFT)
                    }
                }
        )

        // Top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (handleSize / 2), y = (-handleSize / 2))
                .size(handleSize)
                .background(handleColor, CircleShape)
                .pointerInput(ResizeAnchor.TOP_RIGHT) {
                    detectDragGestures { _, dragAmount ->
                        onResize(dragAmount, ResizeAnchor.TOP_RIGHT)
                    }
                }
        )

        // Bottom-left
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-handleSize / 2), y = (handleSize / 2))
                .size(handleSize)
                .background(handleColor, CircleShape)
                .pointerInput(ResizeAnchor.BOTTOM_LEFT) {
                    detectDragGestures { _, dragAmount ->
                        onResize(dragAmount, ResizeAnchor.BOTTOM_LEFT)
                    }
                }
        )

        // Bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (handleSize / 2), y = (handleSize / 2))
                .size(handleSize)
                .background(handleColor, CircleShape)
                .pointerInput(ResizeAnchor.BOTTOM_RIGHT) {
                    detectDragGestures { _, dragAmount ->
                        onResize(dragAmount, ResizeAnchor.BOTTOM_RIGHT)
                    }
                }
        )
    }
}

/**
 * Individual resize handle.
 */
@Composable
private fun ResizeHandle(
    anchor: ResizeAnchor,
    onResize: (Offset, ResizeAnchor) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pointerInput(anchor) {
                detectDragGestures { _, dragAmount ->
                    onResize(dragAmount, anchor)
                }
            }
    )
}
