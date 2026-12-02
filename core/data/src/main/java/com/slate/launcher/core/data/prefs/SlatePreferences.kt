package com.slate.launcher.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.slate.launcher.core.model.CategoryRailPosition
import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.slateDataStore: DataStore<Preferences> by preferencesDataStore(name = "slate_prefs")

data class LauncherSettings(
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
    val themeMode: ThemeMode = ThemeMode.AMBIENT_AUTO,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val categoryRailPosition: CategoryRailPosition = CategoryRailPosition.LEFT,
    val showDock: Boolean = true,
    val gridColumns: Int = 5,
    val gridRows: Int = 6,
    val themedIconsEnabled: Boolean = true,
    val activeIconPackPackage: String? = null,
    val showNotificationBadges: Boolean = true,
    val showInlineNotifications: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
)

@Singleton
class SlatePreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val HOME_LAYOUT_MODE = stringPreferencesKey("home_layout_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val CATEGORY_RAIL_POSITION = stringPreferencesKey("category_rail_position")
        val SHOW_DOCK = booleanPreferencesKey("show_dock")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val THEMED_ICONS = booleanPreferencesKey("themed_icons")
        val ACTIVE_ICON_PACK = stringPreferencesKey("active_icon_pack")
        val SHOW_BADGES = booleanPreferencesKey("show_badges")
        val SHOW_INLINE_NOTIFS = booleanPreferencesKey("show_inline_notifs")
        val HAPTICS = booleanPreferencesKey("haptics")
    }

    val settings: Flow<LauncherSettings> = context.slateDataStore.data.map { prefs ->
        LauncherSettings(
            homeLayoutMode = enumOrDefault(prefs[Keys.HOME_LAYOUT_MODE], HomeLayoutMode.GRID),
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.AMBIENT_AUTO),
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShape.SQUIRCLE),
            categoryRailPosition = enumOrDefault(prefs[Keys.CATEGORY_RAIL_POSITION], CategoryRailPosition.LEFT),
            showDock = prefs[Keys.SHOW_DOCK] ?: true,
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 5,
            gridRows = prefs[Keys.GRID_ROWS] ?: 6,
            themedIconsEnabled = prefs[Keys.THEMED_ICONS] ?: true,
            activeIconPackPackage = prefs[Keys.ACTIVE_ICON_PACK],
            showNotificationBadges = prefs[Keys.SHOW_BADGES] ?: true,
            showInlineNotifications = prefs[Keys.SHOW_INLINE_NOTIFS] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
        )
    }

    suspend fun setHomeLayoutMode(mode: HomeLayoutMode) {
        context.slateDataStore.edit { it[Keys.HOME_LAYOUT_MODE] = mode.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.slateDataStore.edit { it[Keys.THEME_MODE] = mode.name }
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
            if (packageName.isNullOrBlank()) {
                it.remove(Keys.ACTIVE_ICON_PACK)
            } else {
                it[Keys.ACTIVE_ICON_PACK] = packageName
            }
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
