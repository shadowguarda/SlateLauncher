package com.slate.launcher.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.slate.launcher.core.model.CategoryRailPosition
import com.slate.launcher.core.model.CoverFolder
import com.slate.launcher.core.model.GestureAction
import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.model.InAppWallpaperPreset
import com.slate.launcher.core.model.ThemeMode
import com.slate.launcher.core.model.ThemePreset
import com.slate.launcher.core.model.WallpaperConfig
import com.slate.launcher.core.model.WallpaperMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.slateDataStore: DataStore<Preferences> by preferencesDataStore(name = "slate_prefs")

data class LauncherSettings(
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
    val themeMode: ThemeMode = ThemeMode.AMBIENT_AUTO,
    val themePreset: ThemePreset = ThemePreset.AMBIENT_AUTO,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val categoryRailPosition: CategoryRailPosition = CategoryRailPosition.LEFT,
    val showDock: Boolean = true,
    val showSysReadout: Boolean = true,
    val showQuickBall: Boolean = false,
    val crtScanlinesEnabled: Boolean = false,
    val autoLaunchSingleSearchMatch: Boolean = false,
    val gridColumns: Int = 5,
    val gridRows: Int = 6,
    val themedIconsEnabled: Boolean = true,
    val activeIconPackPackage: String? = null,
    val showNotificationBadges: Boolean = true,
    val showInlineNotifications: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val wallpaperConfig: WallpaperConfig = WallpaperConfig(),
    val dockAppKeys: List<String> = emptyList(),
    val favoriteAppKeys: List<String> = emptyList(),
    val coverFolders: List<CoverFolder> = emptyList(),
    val gestureSwipeUp: GestureAction = GestureAction.OPEN_DRAWER,
    val gestureSwipeDown: GestureAction = GestureAction.OPEN_SEARCH,
    val gestureDoubleTap: GestureAction = GestureAction.LOCK_SCREEN,
    val gestureSwipeLeft: GestureAction = GestureAction.OPEN_WIDGET_SHEET,
    val gestureSwipeRight: GestureAction = GestureAction.NONE,
)

@Singleton
class SlatePreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val HOME_LAYOUT_MODE = stringPreferencesKey("home_layout_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val CATEGORY_RAIL_POSITION = stringPreferencesKey("category_rail_position")
        val SHOW_DOCK = booleanPreferencesKey("show_dock")
        val SHOW_SYS_READOUT = booleanPreferencesKey("show_sys_readout")
        val SHOW_QUICK_BALL = booleanPreferencesKey("show_quick_ball")
        val CRT_SCANLINES = booleanPreferencesKey("crt_scanlines")
        val AUTO_LAUNCH_SINGLE = booleanPreferencesKey("auto_launch_single")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val THEMED_ICONS = booleanPreferencesKey("themed_icons")
        val ACTIVE_ICON_PACK = stringPreferencesKey("active_icon_pack")
        val SHOW_BADGES = booleanPreferencesKey("show_badges")
        val SHOW_INLINE_NOTIFS = booleanPreferencesKey("show_inline_notifs")
        val HAPTICS = booleanPreferencesKey("haptics")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val WALLPAPER_IMAGE_PATH = stringPreferencesKey("wallpaper_image_path")
        val WALLPAPER_BLUR = floatPreferencesKey("wallpaper_blur")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val DOCK_KEYS = stringPreferencesKey("dock_keys")
        val FAVORITE_KEYS = stringPreferencesKey("favorite_keys")
        val COVER_FOLDERS = stringPreferencesKey("cover_folders")
        val GESTURE_SWIPE_UP = stringPreferencesKey("gesture_swipe_up")
        val GESTURE_SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val GESTURE_DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val GESTURE_SWIPE_LEFT = stringPreferencesKey("gesture_swipe_left")
        val GESTURE_SWIPE_RIGHT = stringPreferencesKey("gesture_swipe_right")
    }

    val settings: Flow<LauncherSettings> = context.slateDataStore.data.map { prefs ->
        LauncherSettings(
            homeLayoutMode = enumOrDefault(prefs[Keys.HOME_LAYOUT_MODE], HomeLayoutMode.GRID),
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.AMBIENT_AUTO),
            themePreset = enumOrDefault(prefs[Keys.THEME_PRESET], ThemePreset.AMBIENT_AUTO),
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShape.SQUIRCLE),
            categoryRailPosition = enumOrDefault(prefs[Keys.CATEGORY_RAIL_POSITION], CategoryRailPosition.LEFT),
            showDock = prefs[Keys.SHOW_DOCK] ?: true,
            showSysReadout = prefs[Keys.SHOW_SYS_READOUT] ?: true,
            showQuickBall = prefs[Keys.SHOW_QUICK_BALL] ?: false,
            crtScanlinesEnabled = prefs[Keys.CRT_SCANLINES] ?: false,
            autoLaunchSingleSearchMatch = prefs[Keys.AUTO_LAUNCH_SINGLE] ?: false,
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 5,
            gridRows = prefs[Keys.GRID_ROWS] ?: 6,
            themedIconsEnabled = prefs[Keys.THEMED_ICONS] ?: true,
            activeIconPackPackage = prefs[Keys.ACTIVE_ICON_PACK],
            showNotificationBadges = prefs[Keys.SHOW_BADGES] ?: true,
            showInlineNotifications = prefs[Keys.SHOW_INLINE_NOTIFS] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
            wallpaperConfig = WallpaperConfig(
                mode = enumOrDefault(prefs[Keys.WALLPAPER_MODE], WallpaperMode.DEVICE),
                preset = enumOrDefault(prefs[Keys.WALLPAPER_PRESET], InAppWallpaperPreset.MIDNIGHT_MESH),
                customImagePath = prefs[Keys.WALLPAPER_IMAGE_PATH],
                blurDp = prefs[Keys.WALLPAPER_BLUR] ?: 0f,
                dimAlpha = prefs[Keys.WALLPAPER_DIM] ?: 0.15f,
            ),
            dockAppKeys = decodeList(prefs[Keys.DOCK_KEYS]),
            favoriteAppKeys = decodeList(prefs[Keys.FAVORITE_KEYS]),
            coverFolders = decodeCoverFolders(prefs[Keys.COVER_FOLDERS]),
            gestureSwipeUp = enumOrDefault(prefs[Keys.GESTURE_SWIPE_UP], GestureAction.OPEN_DRAWER),
            gestureSwipeDown = enumOrDefault(prefs[Keys.GESTURE_SWIPE_DOWN], GestureAction.OPEN_SEARCH),
            gestureDoubleTap = enumOrDefault(prefs[Keys.GESTURE_DOUBLE_TAP], GestureAction.LOCK_SCREEN),
            gestureSwipeLeft = enumOrDefault(prefs[Keys.GESTURE_SWIPE_LEFT], GestureAction.OPEN_WIDGET_SHEET),
            gestureSwipeRight = enumOrDefault(prefs[Keys.GESTURE_SWIPE_RIGHT], GestureAction.NONE),
        )
    }

    suspend fun setHomeLayoutMode(mode: HomeLayoutMode) {
        context.slateDataStore.edit { it[Keys.HOME_LAYOUT_MODE] = mode.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.slateDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setThemePreset(preset: ThemePreset) {
        context.slateDataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    suspend fun setIconShape(shape: IconShape) {
        context.slateDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setCategoryRailPosition(position: CategoryRailPosition) {
        context.slateDataStore.edit { it[Keys.CATEGORY_RAIL_POSITION] = position.name }
    }

    suspend fun setShowDock(show: Boolean) {
        context.slateDataStore.edit { it[Keys.SHOW_DOCK] = show }
    }

    suspend fun setShowSysReadout(show: Boolean) {
        context.slateDataStore.edit { it[Keys.SHOW_SYS_READOUT] = show }
    }

    suspend fun setShowQuickBall(show: Boolean) {
        context.slateDataStore.edit { it[Keys.SHOW_QUICK_BALL] = show }
    }

    suspend fun setCrtScanlinesEnabled(enabled: Boolean) {
        context.slateDataStore.edit { it[Keys.CRT_SCANLINES] = enabled }
    }

    suspend fun setAutoLaunchSingleSearchMatch(enabled: Boolean) {
        context.slateDataStore.edit { it[Keys.AUTO_LAUNCH_SINGLE] = enabled }
    }

    suspend fun setGridSize(columns: Int, rows: Int) {
        context.slateDataStore.edit {
            it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 7)
            it[Keys.GRID_ROWS] = rows.coerceIn(4, 8)
        }
    }

    suspend fun setThemedIconsEnabled(enabled: Boolean) {
        context.slateDataStore.edit { it[Keys.THEMED_ICONS] = enabled }
    }

    suspend fun setActiveIconPack(packageName: String?) {
        context.slateDataStore.edit {
            if (packageName.isNullOrBlank()) it.remove(Keys.ACTIVE_ICON_PACK)
            else it[Keys.ACTIVE_ICON_PACK] = packageName
        }
    }

    suspend fun setWallpaperConfig(config: WallpaperConfig) {
        context.slateDataStore.edit {
            it[Keys.WALLPAPER_MODE] = config.mode.name
            it[Keys.WALLPAPER_PRESET] = config.preset.name
            val imagePath = config.customImagePath
            if (imagePath.isNullOrBlank()) {
                it.remove(Keys.WALLPAPER_IMAGE_PATH)
            } else {
                it[Keys.WALLPAPER_IMAGE_PATH] = imagePath
            }
            it[Keys.WALLPAPER_BLUR] = config.blurDp.coerceIn(0f, 25f)
            it[Keys.WALLPAPER_DIM] = config.dimAlpha.coerceIn(0f, 0.75f)
        }
    }

    suspend fun setDockAppKeys(keys: List<String>) {
        context.slateDataStore.edit { it[Keys.DOCK_KEYS] = keys.distinct().take(6).joinToString("|") }
    }

    suspend fun setFavoriteAppKeys(keys: List<String>) {
        context.slateDataStore.edit { it[Keys.FAVORITE_KEYS] = keys.distinct().take(12).joinToString("|") }
    }

    suspend fun setCoverFolders(folders: List<CoverFolder>) {
        context.slateDataStore.edit {
            it[Keys.COVER_FOLDERS] = Json.encodeToString(folders)
        }
    }

    suspend fun setGestureAction(
        swipeUp: GestureAction? = null,
        swipeDown: GestureAction? = null,
        doubleTap: GestureAction? = null,
        swipeLeft: GestureAction? = null,
        swipeRight: GestureAction? = null,
    ) {
        context.slateDataStore.edit { prefs ->
            swipeUp?.let { prefs[Keys.GESTURE_SWIPE_UP] = it.name }
            swipeDown?.let { prefs[Keys.GESTURE_SWIPE_DOWN] = it.name }
            doubleTap?.let { prefs[Keys.GESTURE_DOUBLE_TAP] = it.name }
            swipeLeft?.let { prefs[Keys.GESTURE_SWIPE_LEFT] = it.name }
            swipeRight?.let { prefs[Keys.GESTURE_SWIPE_RIGHT] = it.name }
        }
    }

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }

    private fun decodeCoverFolders(raw: String?): List<CoverFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { Json.decodeFromString<List<CoverFolder>>(raw) }.getOrDefault(emptyList())
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
