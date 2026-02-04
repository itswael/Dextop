package com.dextop.ui.desktop.window

import android.os.SystemClock
import android.view.MotionEvent
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * WebView window with browser controls.
 * Fully functional embedded web browser.
 */
@Composable
fun WebViewWindow(
    url: String,
    cursorPosition: Offset = Offset.Zero,
    clickRequested: Boolean = false,
    onClickProcessed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var webView: WebView? by remember { mutableStateOf(null) }
    var currentUrl by remember { mutableStateOf(url) }
    var isLoading by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var webViewBounds by remember { mutableStateOf(Rect.Zero) }

    Column(modifier = modifier) {
        // Browser controls
        BrowserControls(
            url = currentUrl,
            isLoading = isLoading,
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            cursorPosition = cursorPosition,
            clickRequested = clickRequested,
            onUrlSubmit = { newUrl ->
                val urlToLoad = if (newUrl.startsWith("http://") || newUrl.startsWith("https://")) {
                    newUrl
                } else {
                    "https://\$newUrl"
                }
                webView?.loadUrl(urlToLoad)
            },
            onBack = { webView?.goBack() },
            onForward = { webView?.goForward() },
            onRefresh = { webView?.reload() },
            onHome = { webView?.loadUrl("https://www.google.com") },
            onClickProcessed = onClickProcessed
        )

        // Loading progress
        if (isLoading) {
            LinearProgressIndicator(
                progress = loadProgress / 100f,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // WebView
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        setSupportZoom(true)
                    }

                    // Make WebView focusable and clickable
                    isFocusable = true
                    isFocusableInTouchMode = true
                    isClickable = true

                    webViewClient = WebViewClient()
                    
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            isLoading = newProgress < 100
                        }
                    }

                    loadUrl(url)
                    webView = this
                }
            },
            update = { view ->
                canGoBack = view.canGoBack()
                canGoForward = view.canGoForward()
                currentUrl = view.url ?: url
            },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .onGloballyPositioned { coordinates ->
                    webViewBounds = coordinates.boundsInWindow()
                }
        )

        // Synthesize touch events into the WebView using the cursor position
        LaunchedEffect(clickRequested) {
            if (clickRequested && webViewBounds.contains(cursorPosition)) {
                val localX = cursorPosition.x - webViewBounds.left
                val localY = cursorPosition.y - webViewBounds.top
                val now = SystemClock.uptimeMillis()

                val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, localX, localY, 0)
                val up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, localX, localY, 0)

                webView?.requestFocus()
                webView?.dispatchTouchEvent(down)
                webView?.dispatchTouchEvent(up)

                down.recycle()
                up.recycle()

                onClickProcessed()
            }
        }
    }
}

/**
 * Browser controls bar with navigation and URL input.
 */
@Composable
private fun BrowserControls(
    url: String,
    isLoading: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onUrlSubmit: (String) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onRefresh: () -> Unit,
    onHome: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember(url) { mutableStateOf(url) }
    var backBounds by remember { mutableStateOf(Rect.Zero) }
    var forwardBounds by remember { mutableStateOf(Rect.Zero) }
    var refreshBounds by remember { mutableStateOf(Rect.Zero) }
    var homeBounds by remember { mutableStateOf(Rect.Zero) }

    val isBackHovered = backBounds.contains(cursorPosition)
    val isForwardHovered = forwardBounds.contains(cursorPosition)
    val isRefreshHovered = refreshBounds.contains(cursorPosition)
    val isHomeHovered = homeBounds.contains(cursorPosition)

    // Handle button clicks
    LaunchedEffect(clickRequested) {
        if (clickRequested) {
            android.util.Log.d("Dextop", "BrowserControls: clickRequested=true, cursor at (${cursorPosition.x}, ${cursorPosition.y})")
            android.util.Log.d("Dextop", "BrowserControls: back bounds=$backBounds, hovered=$isBackHovered, enabled=$canGoBack")
            android.util.Log.d("Dextop", "BrowserControls: forward bounds=$forwardBounds, hovered=$isForwardHovered, enabled=$canGoForward")
            android.util.Log.d("Dextop", "BrowserControls: refresh bounds=$refreshBounds, hovered=$isRefreshHovered")
            android.util.Log.d("Dextop", "BrowserControls: home bounds=$homeBounds, hovered=$isHomeHovered")
            when {
                isBackHovered && canGoBack -> {
                    android.util.Log.d("Dextop", "BrowserControls: Executing BACK")
                    onBack()
                }
                isForwardHovered && canGoForward -> {
                    android.util.Log.d("Dextop", "BrowserControls: Executing FORWARD")
                    onForward()
                }
                isRefreshHovered -> {
                    android.util.Log.d("Dextop", "BrowserControls: Executing REFRESH")
                    onRefresh()
                }
                isHomeHovered -> {
                    android.util.Log.d("Dextop", "BrowserControls: Executing HOME")
                    onHome()
                }
                else -> {
                    android.util.Log.d("Dextop", "BrowserControls: No button hovered")
                }
            }
            onClickProcessed()
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .onGloballyPositioned { coordinates ->
                        backBounds = coordinates.boundsInWindow()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = when {
                        !canGoBack -> Color.Gray
                        isBackHovered -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            // Forward button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .onGloballyPositioned { coordinates ->
                        forwardBounds = coordinates.boundsInWindow()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Forward",
                    tint = when {
                        !canGoForward -> Color.Gray
                        isForwardHovered -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            // Refresh button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .onGloballyPositioned { coordinates ->
                        refreshBounds = coordinates.boundsInWindow()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = if (isRefreshHovered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Home button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .onGloballyPositioned { coordinates ->
                        homeBounds = coordinates.boundsInWindow()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = if (isHomeHovered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            // URL bar
            OutlinedTextField(
                value = urlInput,
                onValueChange = { newValue -> urlInput = newValue },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                placeholder = { Text("Enter URL or search") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                trailingIcon = {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(
                    onGo = {
                        onUrlSubmit(urlInput)
                    }
                )
            )
        }
    }
}
