package com.slate.launcher.core.data.repository

import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.model.InAppWallpaperPreset
import com.slate.launcher.core.model.SlateBackup
import com.slate.launcher.core.model.ThemePreset
import com.slate.launcher.core.model.WallpaperConfig
import com.slate.launcher.core.model.WallpaperMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupRepositoryTest {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun `serializes and deserializes SlateBackup cleanly`() {
        val original = SlateBackup(
            version = 1,
            createdAt = 1700000000000L,
            themePreset = ThemePreset.TOKYO_NIGHT,
            homeLayoutMode = HomeLayoutMode.SMART_ARCH,
            iconShape = IconShape.TEARDROP,
            gridColumns = 5,
            gridRows = 6,
            showDock = true,
            showSysReadout = true,
            dockAppKeys = listOf("com.whatsapp/com.whatsapp.Main#0"),
            favoriteAppKeys = listOf("org.mozilla.firefox/org.mozilla.firefox.App#0"),
            wallpaperConfig = WallpaperConfig(
                mode = WallpaperMode.IN_APP_PRESET,
                preset = InAppWallpaperPreset.AURORA_GLASS,
                blurDp = 8f,
                dimAlpha = 0.25f,
            ),
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<SlateBackup>(encoded)

        assertEquals(original, decoded)
    }
}
