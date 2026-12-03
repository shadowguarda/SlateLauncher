package com.slate.launcher.core.ui.theme

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.model.WallpaperConfig
import com.slate.launcher.core.model.WallpaperMode
import com.slate.launcher.core.ui.components.slateRenderBlur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Renders Slate's in-app wallpaper layer without ever modifying the device's system wallpaper.
 * - [WallpaperMode.DEVICE]: completely transparent so the phone's live/system wallpaper shows through.
 * - [WallpaperMode.IN_APP_PRESET]: renders a smooth procedural gradient inside Slate only.
 * - [WallpaperMode.IN_APP_IMAGE]: renders a user-selected image inside Slate only.
 */
@Composable
fun SlateWallpaperLayer(
    config: WallpaperConfig,
    modifier: Modifier = Modifier,
) {
    when (config.mode) {
        WallpaperMode.DEVICE -> {
            // Keep transparent so the device wallpaper shines through untouched.
            if (config.dimAlpha > 0.01f) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.dimAlpha * 0.45f)),
                )
            }
        }

        WallpaperMode.IN_APP_PRESET -> {
            val start = Color(config.preset.startHex)
            val middle = Color(config.preset.middleHex)
            val end = Color(config.preset.endHex)
            Box(modifier = modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .slateRenderBlur(config.blurDp.dp),
                ) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(start, middle, end),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(middle.copy(alpha = 0.45f), Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.22f),
                            radius = size.minDimension * 0.7f,
                        ),
                    )
                }
                if (config.dimAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = config.dimAlpha)),
                    )
                }
            }
        }

        WallpaperMode.IN_APP_IMAGE -> {
            val bitmap by produceState<ImageBitmap?>(
                initialValue = null,
                config.customImagePath,
            ) {
                val path = config.customImagePath
                value = if (!path.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val file = File(path)
                            if (file.exists()) {
                                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                            } else {
                                null
                            }
                        }.getOrNull()
                    }
                } else {
                    null
                }
            }

            Box(modifier = modifier.fillMaxSize()) {
                val loaded = bitmap
                if (loaded != null) {
                    Image(
                        bitmap = loaded,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .slateRenderBlur(config.blurDp.dp),
                    )
                } else {
                    // Graceful fallback gradient if image file was deleted
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(config.preset.startHex),
                                        Color(config.preset.endHex),
                                    ),
                                ),
                            ),
                    )
                }
                if (config.dimAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = config.dimAlpha)),
                    )
                }
            }
        }
    }
}
