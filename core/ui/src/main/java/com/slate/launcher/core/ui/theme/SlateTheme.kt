package com.slate.launcher.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.slate.launcher.core.model.ThemeMode
import com.slate.launcher.core.model.ThemePreset

val LocalAmbientTokens = compositionLocalOf { WallpaperPaletteExtractor.defaultTokens(isDarkSystem = true) }
val LocalSlateThemeMode = compositionLocalOf { ThemeMode.AMBIENT_AUTO }
val LocalSlateThemePreset = compositionLocalOf { ThemePreset.AMBIENT_AUTO }

private val SlateDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    secondary = Color(0xFFBBC7DB),
    surface = Color(0xCC121418),
    background = Color.Transparent,
)

private val SlateAmoledColorScheme = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    secondary = Color(0xFFBBC7DB),
    surface = Color(0xF0000000),
    background = Color(0xFF000000),
)

private val SlateLightColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF535F70),
    surface = Color(0xCCFDFCFF),
    background = Color.Transparent,
)

@Composable
fun SlateTheme(
    themeMode: ThemeMode = ThemeMode.AMBIENT_AUTO,
    themePreset: ThemePreset = ThemePreset.AMBIENT_AUTO,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when {
        themePreset != ThemePreset.AMBIENT_AUTO &&
            themePreset != ThemePreset.FROSTED_GLASS &&
            themePreset != ThemePreset.AMOLED_BLACK -> themePreset.isDark
        themeMode == ThemeMode.LIGHT -> false
        themeMode == ThemeMode.DARK || themeMode == ThemeMode.AMOLED_BLACK -> true
        else -> systemDark
    }

    var ambientTokens by remember(darkTheme, themePreset) {
        mutableStateOf(
            if (themePreset.usesDynamicWallpaper()) {
                WallpaperPaletteExtractor.defaultTokens(isDarkSystem = darkTheme)
            } else {
                themePreset.toAmbientTokens()
            },
        )
    }

    LaunchedEffect(themeMode, themePreset, darkTheme) {
        if (!themePreset.usesDynamicWallpaper()) {
            ambientTokens = themePreset.toAmbientTokens()
            return@LaunchedEffect
        }
        val extracted = WallpaperPaletteExtractor.extract(context, isDarkSystem = darkTheme)
        ambientTokens = when {
            themePreset == ThemePreset.AMOLED_BLACK || themeMode == ThemeMode.AMOLED_BLACK -> extracted.copy(
                surfaceGlass = Color(0xE6000000),
                surfaceElevated = Color(0xFF0A0A0A),
                borderHairline = Color(0x26FFFFFF),
                onSurface = Color(0xFFFFFFFF),
                onSurfaceMuted = Color(0xFFB0B8C4),
            )
            themePreset == ThemePreset.FROSTED_GLASS || themeMode == ThemeMode.FROSTED_GLASS -> extracted.copy(
                surfaceGlass = if (darkTheme) Color(0x78141A24) else Color(0x88F8FAFD),
            )
            else -> extracted
        }
    }

    val colorScheme = when {
        !themePreset.usesDynamicWallpaper() -> {
            if (themePreset.isDark) {
                darkColorScheme(
                    primary = ambientTokens.primary,
                    onPrimary = ambientTokens.onPrimary,
                    secondary = ambientTokens.secondary,
                    surface = ambientTokens.surfaceElevated,
                    onSurface = ambientTokens.onSurface,
                    onSurfaceVariant = ambientTokens.onSurfaceMuted,
                    background = Color.Transparent,
                )
            } else {
                lightColorScheme(
                    primary = ambientTokens.primary,
                    onPrimary = ambientTokens.onPrimary,
                    secondary = ambientTokens.secondary,
                    surface = ambientTokens.surfaceElevated,
                    onSurface = ambientTokens.onSurface,
                    onSurfaceVariant = ambientTokens.onSurfaceMuted,
                    background = Color.Transparent,
                )
            }
        }
        themePreset == ThemePreset.AMOLED_BLACK || themeMode == ThemeMode.AMOLED_BLACK -> SlateAmoledColorScheme
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SlateDarkColorScheme
        else -> SlateLightColorScheme
    }

    CompositionLocalProvider(
        LocalAmbientTokens provides ambientTokens,
        LocalSlateThemeMode provides themeMode,
        LocalSlateThemePreset provides themePreset,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SlateTypography,
            content = content,
        )
    }
}

private fun ThemePreset.usesDynamicWallpaper(): Boolean =
    this == ThemePreset.AMBIENT_AUTO || this == ThemePreset.FROSTED_GLASS || this == ThemePreset.AMOLED_BLACK

fun ThemePreset.toAmbientTokens(): AmbientPaletteTokens {
    val primary = Color(primaryHex)
    val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF0B101B) else Color(0xFFFFFFFF)
    return AmbientPaletteTokens(
        primary = primary,
        onPrimary = onPrimary,
        secondary = Color(secondaryHex),
        surfaceGlass = Color(surfaceHex),
        surfaceElevated = Color(surfaceElevatedHex),
        borderHairline = Color(borderHex),
        onSurface = Color(onSurfaceHex),
        onSurfaceMuted = Color(onSurfaceMutedHex),
        isWallpaperLight = !isDark,
    )
}
