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
import androidx.compose.ui.platform.LocalContext
import com.slate.launcher.core.model.ThemeMode

val LocalAmbientTokens = compositionLocalOf { WallpaperPaletteExtractor.defaultTokens(isDarkSystem = true) }
val LocalSlateThemeMode = compositionLocalOf { ThemeMode.AMBIENT_AUTO }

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
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED_BLACK -> true
        ThemeMode.AMBIENT_AUTO, ThemeMode.FROSTED_GLASS -> systemDark
    }

    var ambientTokens by remember(darkTheme) {
        mutableStateOf(WallpaperPaletteExtractor.defaultTokens(isDarkSystem = darkTheme))
    }

    LaunchedEffect(themeMode, darkTheme) {
        val extracted = WallpaperPaletteExtractor.extract(context, isDarkSystem = darkTheme)
        ambientTokens = when (themeMode) {
            ThemeMode.AMOLED_BLACK -> extracted.copy(
                surfaceGlass = Color(0xE6000000),
                surfaceElevated = Color(0xFF0A0A0A),
                borderHairline = Color(0x26FFFFFF),
                onSurface = Color(0xFFFFFFFF),
                onSurfaceMuted = Color(0xFFB0B8C4),
            )
            ThemeMode.FROSTED_GLASS -> extracted.copy(
                surfaceGlass = if (darkTheme) Color(0x78141A24) else Color(0x88F8FAFD),
            )
            else -> extracted
        }
    }

    val colorScheme = when {
        themeMode == ThemeMode.AMOLED_BLACK -> SlateAmoledColorScheme
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SlateDarkColorScheme
        else -> SlateLightColorScheme
    }

    CompositionLocalProvider(
        LocalAmbientTokens provides ambientTokens,
        LocalSlateThemeMode provides themeMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SlateTypography,
            content = content,
        )
    }
}
