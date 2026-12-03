package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class WallpaperMode {
    /** Keeps the phone's own live/system wallpaper visible through Slate. */
    DEVICE,

    /** Renders a built-in Slate procedural/gradient wallpaper inside Slate only. */
    IN_APP_PRESET,

    /** Renders a user-picked image inside Slate only (never alters device wallpaper). */
    IN_APP_IMAGE,
}

@Serializable
enum class InAppWallpaperPreset(
    val displayName: String,
    val startHex: Long,
    val middleHex: Long,
    val endHex: Long,
) {
    MIDNIGHT_MESH("Midnight Mesh", 0xFF0B1021, 0xFF1A2A4A, 0xFF090D16),
    TOKYO_DUSK("Tokyo Dusk", 0xFF1A1B26, 0xFF2E2249, 0xFF11131D),
    AURORA_GLASS("Aurora Glass", 0xFF082026, 0xFF0F4C5C, 0xFF141E30),
    CYBER_GRID("Cyber Grid", 0xFF140724, 0xFF2D104F, 0xFF071224),
    SUNSET_BLOOM("Sunset Bloom", 0xFF2B1226, 0xFF6B2737, 0xFF1B1528),
    FOREST_MIST("Forest Mist", 0xFF0F1E17, 0xFF1F3B2C, 0xFF0C1410),
    RETRO_TEAL("Retro Teal", 0xFF004040, 0xFF008080, 0xFF00262B),
    PURE_AMOLED("Pure AMOLED", 0xFF000000, 0xFF050505, 0xFF000000),
}

@Serializable
data class WallpaperConfig(
    val mode: WallpaperMode = WallpaperMode.DEVICE,
    val preset: InAppWallpaperPreset = InAppWallpaperPreset.MIDNIGHT_MESH,
    val customImagePath: String? = null,
    val blurDp: Float = 0f,
    val dimAlpha: Float = 0.15f,
)

@Serializable
data class SystemReadoutSnapshot(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val storageFreeGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val cpuCores: Int = 0,
    val networkLabel: String = "Offline",
)

@Serializable
data class WidgetSlot(
    val appWidgetId: Int,
    val packageName: String,
    val providerClass: String,
    val label: String,
    val spanX: Int = 4,
    val spanY: Int = 2,
)

@Serializable
data class SlateBackup(
    val version: Int = 1,
    val createdAt: Long = 0L,
    val themePreset: ThemePreset = ThemePreset.AMBIENT_AUTO,
    val themeMode: ThemeMode = ThemeMode.AMBIENT_AUTO,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val categoryRailPosition: CategoryRailPosition = CategoryRailPosition.LEFT,
    val gridColumns: Int = 5,
    val gridRows: Int = 6,
    val showDock: Boolean = true,
    val showSysReadout: Boolean = true,
    val dockAppKeys: List<String> = emptyList(),
    val favoriteAppKeys: List<String> = emptyList(),
    val wallpaperConfig: WallpaperConfig = WallpaperConfig(),
)
