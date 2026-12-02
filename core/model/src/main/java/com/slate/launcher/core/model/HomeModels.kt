package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class HomeLayoutMode {
    GRID,
    SMART_ARCH,
    FOCUS_LIST,
}

@Serializable
enum class IconShape {
    SQUIRCLE,
    CIRCLE,
    TEARDROP,
    ROUNDED_SQUARE,
    SYSTEM_DEFAULT,
}

@Serializable
enum class ThemeMode {
    AMBIENT_AUTO,
    FROSTED_GLASS,
    AMOLED_BLACK,
    LIGHT,
    DARK,
}

@Serializable
enum class CategoryRailPosition {
    LEFT,
    RIGHT,
    BOTTOM,
}

@Serializable
enum class GestureTrigger {
    DOUBLE_TAP,
    SWIPE_UP,
    SWIPE_DOWN,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    PINCH_IN,
    TWO_FINGER_SWIPE_UP,
}

@Serializable
enum class GestureAction {
    NONE,
    OPEN_DRAWER,
    OPEN_SEARCH,
    OPEN_WIDGET_SHEET,
    EXPAND_NOTIFICATIONS,
    LOCK_SCREEN,
    OPEN_SETTINGS,
    OPEN_HIDDEN_SPACE,
}

@Serializable
data class GridPosition(
    val page: Int = 0,
    val column: Float,
    val row: Float,
    val spanX: Int = 1,
    val spanY: Int = 1,
)

@Serializable
data class CoverFolder(
    val id: String,
    val title: String,
    val primaryAppKey: String,
    val appKeys: List<String>,
    val position: GridPosition,
)

@Serializable
data class NotificationBadge(
    val packageName: String,
    val count: Int,
    val latestTitle: String? = null,
    val latestText: String? = null,
    val timestamp: Long = 0L,
)

@Serializable
data class AppShortcutItem(
    val id: String,
    val packageName: String,
    val userSerialNumber: Long,
    val shortLabel: String,
    val longLabel: String,
)
