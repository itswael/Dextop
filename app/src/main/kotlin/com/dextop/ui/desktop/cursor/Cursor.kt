package com.dextop.ui.desktop.cursor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Desktop cursor composable.
 * Renders a standard pointer cursor at the given position.
 */
@Composable
fun Cursor(
    position: Offset,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(24.dp, 24.dp)
            .offset {
                IntOffset(
                    x = position.x.toInt(),
                    y = position.y.toInt()
                )
            }
    ) {
        drawCursor(
            color = Color.White,
            borderColor = Color.Black
        )
    }
}

/**
 * Draws the cursor shape.
 */
private fun DrawScope.drawCursor(
    color: Color,
    borderColor: Color
) {
    val path = Path().apply {
        // Standard arrow cursor shape
        moveTo(0f, 0f)
        lineTo(0f, 48f)
        lineTo(12f, 36f)
        lineTo(18f, 56f)
        lineTo(24f, 52f)
        lineTo(18f, 32f)
        lineTo(32f, 32f)
        close()
    }

    // Draw border
    drawPath(
        path = path,
        color = borderColor,
        style = Stroke(width = 2f)
    )

    // Draw fill
    drawPath(
        path = path,
        color = color
    )
}
