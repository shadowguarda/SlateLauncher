package com.slate.launcher.core.ui.theme

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class AmbientPaletteTokens(
    val primary: Color = Color(0xFF9ECAFF),
    val onPrimary: Color = Color(0xFF003258),
    val secondary: Color = Color(0xFFBBC7DB),
    val surfaceGlass: Color = Color(0x99141820),
    val surfaceElevated: Color = Color(0xCC1E2430),
    val borderHairline: Color = Color(0x33FFFFFF),
    val onSurface: Color = Color(0xFFF2F5FA),
    val onSurfaceMuted: Color = Color(0xB3D0D7E2),
    val isWallpaperLight: Boolean = false,
)

/**
 * Extracts contrast-safe ambient color tokens from the active system wallpaper.
 * Uses WallpaperManager.getWallpaperColors (API 27+, no storage permission needed)
 * and falls back to Palette extraction when the wallpaper drawable is accessible.
 */
object WallpaperPaletteExtractor {

    suspend fun extract(context: Context, isDarkSystem: Boolean): AmbientPaletteTokens =
        withContext(Dispatchers.IO) {
            runCatching {
                val wm = WallpaperManager.getInstance(context)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    val colors = runCatching {
                        wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                    }.getOrNull()
                    if (colors != null) {
                        return@runCatching tokensFromWallpaperColors(colors, isDarkSystem)
                    }
                }

                val drawable = runCatching { wm.drawable }.getOrNull()
                if (drawable != null) {
                    val bitmap = drawableToScaledBitmap(drawable, maxSize = 96)
                    val palette = Palette.from(bitmap).generate()
                    bitmap.recycle()
                    return@runCatching tokensFromPalette(palette, isDarkSystem)
                }

                defaultTokens(isDarkSystem)
            }.getOrDefault(defaultTokens(isDarkSystem))
        }

    private fun tokensFromWallpaperColors(
        colors: WallpaperColors,
        isDarkSystem: Boolean,
    ): AmbientPaletteTokens {
        val primary = Color(colors.primaryColor.toArgb())
        val secondary = colors.secondaryColor?.let { Color(it.toArgb()) } ?: primary.copy(alpha = 0.85f)
        val supportsDarkText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        } else {
            false
        }
        return buildTokens(primary, secondary, isWallpaperLight = supportsDarkText, isDarkSystem = isDarkSystem)
    }

    private fun tokensFromPalette(
        palette: Palette,
        isDarkSystem: Boolean,
    ): AmbientPaletteTokens {
        val primaryInt = palette.getVibrantColor(
            palette.getDominantColor(0xFF5B8DEF.toInt()),
        )
        val secondaryInt = palette.getMutedColor(0xFF9AA5B8.toInt())
        val primary = Color(primaryInt)
        val secondary = Color(secondaryInt)
        val isLight = primary.luminance() > 0.6f
        return buildTokens(primary, secondary, isWallpaperLight = isLight, isDarkSystem = isDarkSystem)
    }

    private fun buildTokens(
        primary: Color,
        secondary: Color,
        isWallpaperLight: Boolean,
        isDarkSystem: Boolean,
    ): AmbientPaletteTokens {
        val useLightSurface = !isDarkSystem && isWallpaperLight
        val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF0B1220) else Color(0xFFFFFFFF)

        return if (useLightSurface) {
            AmbientPaletteTokens(
                primary = primary,
                onPrimary = onPrimary,
                secondary = secondary,
                surfaceGlass = Color(0xB8F6F8FC),
                surfaceElevated = Color(0xE6FFFFFF),
                borderHairline = Color(0x260F172A),
                onSurface = Color(0xFF0F172A),
                onSurfaceMuted = Color(0xFF475569),
                isWallpaperLight = true,
            )
        } else {
            AmbientPaletteTokens(
                primary = primary,
                onPrimary = onPrimary,
                secondary = secondary,
                surfaceGlass = Color(0x9912161F),
                surfaceElevated = Color(0xCC1B2230),
                borderHairline = Color(0x2EFFFFFF),
                onSurface = Color(0xFFF4F7FB),
                onSurfaceMuted = Color(0xFFC2CBD9),
                isWallpaperLight = isWallpaperLight,
            )
        }
    }

    fun defaultTokens(isDarkSystem: Boolean): AmbientPaletteTokens {
        return buildTokens(
            primary = Color(0xFF8AB4F8),
            secondary = Color(0xFFA8C7FA),
            isWallpaperLight = !isDarkSystem,
            isDarkSystem = isDarkSystem,
        )
    }

    private fun drawableToScaledBitmap(drawable: Drawable, maxSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            val ratio = minOf(maxSize.toFloat() / src.width, maxSize.toFloat() / src.height, 1f)
            return Bitmap.createScaledBitmap(
                src,
                (src.width * ratio).toInt().coerceAtLeast(1),
                (src.height * ratio).toInt().coerceAtLeast(1),
                true,
            )
        }
        val width = drawable.intrinsicWidth.coerceIn(1, maxSize)
        val height = drawable.intrinsicHeight.coerceIn(1, maxSize)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
