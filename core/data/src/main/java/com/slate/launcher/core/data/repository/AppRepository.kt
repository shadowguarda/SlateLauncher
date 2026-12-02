package com.slate.launcher.core.data.repository

import android.graphics.Rect
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.AppShortcutItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AppRepository {
    /** Visible (non-hidden) apps sorted by display label. */
    val visibleApps: StateFlow<List<AppItem>>

    /** All installed apps including hidden apps (for Hidden Space & management). */
    val allApps: StateFlow<List<AppItem>>

    /** Triggers a full rescan of installed activities across all user profiles. */
    suspend fun refreshApps()

    /** Launches the target activity via LauncherApps with optional source bounds for transition. */
    suspend fun launchApp(app: AppItem, sourceBounds: Rect? = null): Boolean

    /** Queries dynamic & pinned shortcuts for an app via LauncherApps.getShortcuts. */
    suspend fun getAppShortcuts(app: AppItem): List<AppShortcutItem>

    /** Launches a specific shortcut via LauncherApps.startShortcut. */
    suspend fun launchShortcut(shortcut: AppShortcutItem, sourceBounds: Rect? = null): Boolean

    suspend fun setAppHidden(componentKey: String, hidden: Boolean)
    suspend fun setAppLocked(componentKey: String, locked: Boolean)
    suspend fun setCustomLabel(componentKey: String, label: String?)
    suspend fun setCustomCategory(componentKey: String, categoryName: String?)
    fun observeCategoryNames(): Flow<List<String>>
}
