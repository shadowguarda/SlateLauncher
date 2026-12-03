package com.slate.launcher.core.data.repository

import com.slate.launcher.core.data.prefs.SlatePreferences
import com.slate.launcher.core.model.SlateBackup
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val preferences: SlatePreferences,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportBackupJson(): String {
        val s = preferences.settings.first()
        val backup = SlateBackup(
            version = 1,
            createdAt = System.currentTimeMillis(),
            themePreset = s.themePreset,
            themeMode = s.themeMode,
            homeLayoutMode = s.homeLayoutMode,
            iconShape = s.iconShape,
            categoryRailPosition = s.categoryRailPosition,
            gridColumns = s.gridColumns,
            gridRows = s.gridRows,
            showDock = s.showDock,
            showSysReadout = s.showSysReadout,
            dockAppKeys = s.dockAppKeys,
            favoriteAppKeys = s.favoriteAppKeys,
            wallpaperConfig = s.wallpaperConfig,
        )
        return json.encodeToString(backup)
    }

    suspend fun importBackupJson(raw: String): Result<SlateBackup> = runCatching {
        val backup = json.decodeFromString<SlateBackup>(raw)
        preferences.setThemePreset(backup.themePreset)
        preferences.setThemeMode(backup.themeMode)
        preferences.setHomeLayoutMode(backup.homeLayoutMode)
        preferences.setIconShape(backup.iconShape)
        preferences.setCategoryRailPosition(backup.categoryRailPosition)
        preferences.setGridSize(backup.gridColumns, backup.gridRows)
        preferences.setShowDock(backup.showDock)
        preferences.setShowSysReadout(backup.showSysReadout)
        preferences.setDockAppKeys(backup.dockAppKeys)
        preferences.setFavoriteAppKeys(backup.favoriteAppKeys)
        preferences.setWallpaperConfig(backup.wallpaperConfig)
        backup
    }
}
