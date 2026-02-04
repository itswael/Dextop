package com.dextop.ui.desktop.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.dextop.domain.model.AppInfo

/**
 * App launcher dialog displaying all installed apps.
 * Provides search functionality and grid layout.
 */
@Composable
fun AppLauncher(
    apps: List<AppInfo>,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var launcherBounds by remember { mutableStateOf(Rect.Zero) }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) {
            apps
        } else {
            apps.filter { app ->
                app.appName.contains(searchQuery, ignoreCase = true) ||
                        app.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    // Handle clicks outside the launcher to dismiss
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            if (!launcherBounds.contains(cursorPosition)) {
                android.util.Log.d("Dextop", "Click outside launcher, dismissing")
                onDismiss()
            }
            onClickProcessed()
        }
    }

    // Use Box instead of Dialog to avoid activity restart
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = modifier
                .size(width = 700.dp, height = 600.dp)
                .onGloballyPositioned { coordinates ->
                    launcherBounds = coordinates.boundsInWindow()
                },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header
                AppLauncherHeader(
                    cursorPosition = cursorPosition,
                    clickRequested = clickRequested,
                    onDismiss = {
                        onDismiss()
                        onClickProcessed()
                    }
                )

                // Search Bar
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )

                // App Grid
                AppGrid(
                    apps = filteredApps,
                    cursorPosition = cursorPosition,
                    clickRequested = clickRequested,
                    onAppClick = onAppClick,
                    onClickProcessed = onClickProcessed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * App launcher header with title and close button.
 */
@Composable
private fun AppLauncherHeader(
    cursorPosition: Offset,
    clickRequested: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var closeButtonBounds by remember { mutableStateOf(Rect.Zero) }
    val isCloseHovered = closeButtonBounds.contains(cursorPosition)
    
    // Handle close button click
    androidx.compose.runtime.LaunchedEffect(clickRequested) {
        if (clickRequested) {
            if (isCloseHovered) {
                android.util.Log.d("Dextop", "Close button clicked")
                onDismiss()
            }
        }
    }
    
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Applications",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .onGloballyPositioned { coordinates ->
                    closeButtonBounds = coordinates.boundsInWindow()
                }
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = if (isCloseHovered)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(48.dp)
                    .padding(12.dp)
            )
        }
    }
}

/**
 * Search bar for filtering apps.
 */
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search apps...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

/**
 * Grid of app icons and names.
 */
@Composable
private fun AppGrid(
    apps: List<AppInfo>,
    cursorPosition: Offset,
    clickRequested: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onClickProcessed: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                Text(
                    text = "No apps found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 100.dp),
            modifier = modifier,
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppGridItem(
                    app = app,
                    clickRequested = clickRequested,
                    cursorPosition = cursorPosition,
                    onClick = { onAppClick(app) },
                    onClickProcessed = onClickProcessed
                )
            }
        }
    }
}

/**
 * Individual app item in the grid.
 */
@Composable
private fun AppGridItem(
    app: AppInfo,
    clickRequested: Boolean,
    cursorPosition: Offset,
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
                android.util.Log.d("Dextop", "App grid item clicked: ${app.appName}")
                onClick()
            }
            onClickProcessed()
        }
    }
    
    Card(
        modifier = modifier
            .size(width = 100.dp, height = 110.dp)
            .onGloballyPositioned { coordinates ->
                itemBounds = coordinates.boundsInWindow()
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHovered)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon
            if (app.icon != null) {
                val bitmap = remember(app.icon) {
                    app.icon.toBitmap(96, 96)
                }
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // App Name
            Text(
                text = app.appName,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
