package com.slate.launcher

import android.graphics.Rect
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.data.prefs.SlatePreferences
import com.slate.launcher.core.data.repository.AppRepository
import com.slate.launcher.core.data.repository.BackupRepository
import com.slate.launcher.core.data.repository.SystemReadoutRepository
import com.slate.launcher.core.data.repository.WallpaperRepository
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.AppShortcutItem
import com.slate.launcher.core.model.CategoryRailPosition
import com.slate.launcher.core.model.CoverFolder
import com.slate.launcher.core.model.GestureAction
import com.slate.launcher.core.model.GridPosition
import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.model.NotificationBadge
import com.slate.launcher.core.model.SystemReadoutSnapshot
import com.slate.launcher.core.model.ThemePreset
import com.slate.launcher.core.model.WallpaperConfig
import com.slate.launcher.core.model.WallpaperMode
import com.slate.launcher.feature.widgets.SlateWidgetController
import com.slate.launcher.services.SlateNotificationListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SlateRootViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val preferences: SlatePreferences,
    private val wallpaperRepository: WallpaperRepository,
    private val backupRepository: BackupRepository,
    systemReadoutRepository: SystemReadoutRepository,
    val widgetController: SlateWidgetController,
) : ViewModel() {

    val visibleApps: StateFlow<List<AppItem>> = appRepository.visibleApps

    val hiddenApps: StateFlow<List<AppItem>> = appRepository.allApps
        .map { list -> list.filter { it.isHidden } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val settings: StateFlow<LauncherSettings> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val systemReadout: StateFlow<SystemReadoutSnapshot> = systemReadoutRepository.observeReadout()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), systemReadoutRepository.captureSnapshot())

    val badges: StateFlow<Map<String, NotificationBadge>> = SlateNotificationListener.badges

    val boundWidgetIds: StateFlow<List<Int>> = widgetController.boundWidgetIds

    fun launchApp(app: AppItem, sourceBounds: Rect? = null) {
        viewModelScope.launch { appRepository.launchApp(app, sourceBounds) }
    }

    suspend fun loadShortcuts(app: AppItem): List<AppShortcutItem> = appRepository.getAppShortcuts(app)

    fun launchShortcut(shortcut: AppShortcutItem) {
        viewModelScope.launch { appRepository.launchShortcut(shortcut) }
    }

    fun selectThemePreset(preset: ThemePreset) {
        viewModelScope.launch { preferences.setThemePreset(preset) }
    }

    fun updateWallpaperConfig(config: WallpaperConfig) {
        viewModelScope.launch { preferences.setWallpaperConfig(config) }
    }

    fun setInAppWallpaperFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = wallpaperRepository.saveInAppWallpaperFromUri(uri) ?: return@launch
            val current = settings.value.wallpaperConfig
            preferences.setWallpaperConfig(
                current.copy(
                    mode = WallpaperMode.IN_APP_IMAGE,
                    customImagePath = savedPath,
                ),
            )
        }
    }

    fun setLayoutMode(mode: HomeLayoutMode) {
        viewModelScope.launch { preferences.setHomeLayoutMode(mode) }
    }

    fun setIconShape(shape: IconShape) {
        viewModelScope.launch { preferences.setIconShape(shape) }
    }

    fun setRailPosition(position: CategoryRailPosition) {
        viewModelScope.launch { preferences.setCategoryRailPosition(position) }
    }

    fun setShowDock(show: Boolean) {
        viewModelScope.launch { preferences.setShowDock(show) }
    }

    fun setShowSysReadout(show: Boolean) {
        viewModelScope.launch { preferences.setShowSysReadout(show) }
    }

    fun setShowQuickBall(show: Boolean) {
        viewModelScope.launch { preferences.setShowQuickBall(show) }
    }

    fun setCrtScanlinesEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setCrtScanlinesEnabled(enabled) }
    }

    fun setThemedIcons(enabled: Boolean) {
        viewModelScope.launch { preferences.setThemedIconsEnabled(enabled) }
    }

    fun setAutoLaunchSingleSearchMatch(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoLaunchSingleSearchMatch(enabled) }
    }

    fun setActiveIconPack(packageName: String?) {
        viewModelScope.launch { preferences.setActiveIconPack(packageName) }
    }

    fun setGesture(slot: String, action: GestureAction) {
        viewModelScope.launch {
            when (slot) {
                "up" -> preferences.setGestureAction(swipeUp = action)
                "down" -> preferences.setGestureAction(swipeDown = action)
                "double" -> preferences.setGestureAction(doubleTap = action)
                "left" -> preferences.setGestureAction(swipeLeft = action)
                "right" -> preferences.setGestureAction(swipeRight = action)
            }
        }
    }

    fun pinToFavorites(app: AppItem) {
        viewModelScope.launch {
            val next = (settings.value.favoriteAppKeys + app.componentKey).distinct()
            preferences.setFavoriteAppKeys(next)
        }
    }

    fun pinToDock(app: AppItem) {
        viewModelScope.launch {
            val next = (settings.value.dockAppKeys + app.componentKey).distinct()
            preferences.setDockAppKeys(next)
        }
    }

    fun addToCoverFolder(app: AppItem) {
        viewModelScope.launch {
            val existing = settings.value.coverFolders
            val quick = existing.firstOrNull { it.id == "quick_folder" }
            val updated = if (quick != null) {
                existing.map { folder ->
                    if (folder.id == "quick_folder") {
                        folder.copy(appKeys = (folder.appKeys + app.componentKey).distinct())
                    } else {
                        folder
                    }
                }
            } else {
                existing + CoverFolder(
                    id = "quick_folder",
                    title = "Quick Folder",
                    primaryAppKey = app.componentKey,
                    appKeys = listOf(app.componentKey),
                    position = GridPosition(column = 0f, row = 0f),
                )
            }
            preferences.setCoverFolders(updated)
        }
    }

    fun setAppHidden(app: AppItem, hidden: Boolean) {
        viewModelScope.launch { appRepository.setAppHidden(app.componentKey, hidden) }
    }

    fun renameApp(app: AppItem, customLabel: String?) {
        viewModelScope.launch { appRepository.setCustomLabel(app.componentKey, customLabel) }
    }

    fun changeAppCategory(app: AppItem, categoryName: String?) {
        viewModelScope.launch { appRepository.setCustomCategory(app.componentKey, categoryName) }
    }

    suspend fun exportBackupJson(): String = backupRepository.exportBackupJson()

    fun importBackupJson(raw: String) {
        viewModelScope.launch { backupRepository.importBackupJson(raw) }
    }
}
