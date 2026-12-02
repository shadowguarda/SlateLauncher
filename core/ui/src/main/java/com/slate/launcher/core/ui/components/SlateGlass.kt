package com.slate.launcher.core.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.ui.theme.LocalAmbientTokens

/**
 * Applies a hardware-accelerated RenderEffect blur on Android 12+ (API 31+).
 * Falls back cleanly to a no-op on API 26-30.
 */
fun Modifier.slateRenderBlur(radiusDp: Dp): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || radiusDp <= 0.dp) {
        return this
    }
    return graphicsLayer {
        val radiusPx = radiusDp.toPx()
        if (radiusPx > 0f) {
            renderEffect = RenderEffect.createBlurEffect(
                radiusPx,
                radiusPx,
                Shader.TileMode.CLAMP,
            ).asComposeRenderEffect()
        }
    }
}

@Composable
fun SlateGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = LocalAmbientTokens.current.surfaceGlass,
    borderColor: Color = LocalAmbientTokens.current.borderHairline,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        tonalElevation = 0.dp,
    ) {
        Box(content = content)
    }
}

@Composable
fun SlateGlassPill(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalAmbientTokens.current.surfaceElevated,
    borderColor: Color = LocalAmbientTokens.current.borderHairline,
    content: @Composable BoxScope.() -> Unit,
) {
    SlateGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        containerColor = containerColor,
        borderColor = borderColor,
        content = content,
    )
}
