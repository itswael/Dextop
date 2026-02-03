package com.dextop.ui.desktop.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.dextop.ui.theme.DesktopBackground

/**
 * Desktop wallpaper background.
 * Currently displays a gradient, but could be extended to support images.
 */
@Composable
fun Wallpaper(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DesktopBackground,
                        DesktopBackground.copy(alpha = 0.8f),
                        Color(0xFF0F0F1E)
                    )
                )
            )
    )
}
