package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

/**
 * Represents a launchable application activity discovered via LauncherApps.
 */
@Serializable
data class AppItem(
    val packageName: String,
    val className: String,
    val userSerialNumber: Long = 0L,
    val isWorkProfile: Boolean = false,
    val label: String,
    val customLabel: String? = null,
    val category: AppCategory = AppCategory.UTILITIES,
    val customCategory: String? = null,
    val isHidden: Boolean = false,
    val isLocked: Boolean = false,
    val iconOverridePackage: String? = null,
    val iconOverrideResource: String? = null,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
    val installTime: Long = 0L,
    val lastUpdatedTime: Long = 0L,
) {
    /** Stable unique key across profiles and multi-activity packages. */
    val componentKey: String
        get() = "$packageName/$className#$userSerialNumber"

    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: label

    val effectiveCategoryName: String
        get() = customCategory?.takeIf { it.isNotBlank() } ?: category.displayName
}
