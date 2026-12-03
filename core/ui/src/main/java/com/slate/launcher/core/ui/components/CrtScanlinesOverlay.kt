package com.slate.launcher.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * Lightweight, non-interactive CRT phosphor scanline overlay inspired by SysReadout Launcher.
 */
@Composable
fun CrtScanlinesOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val stepPx = 6f
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.Black.copy(alpha = 0.14f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2f,
            )
            y += stepPx
        }
    }
}
