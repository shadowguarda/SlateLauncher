package com.slate.launcher.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.slate.launcher.core.model.AppCategory
import com.slate.launcher.core.model.AppItem

@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val componentKey: String,
    val packageName: String,
    val className: String,
    val userSerialNumber: Long,
    val isWorkProfile: Boolean,
    val label: String,
    val customLabel: String?,
    val category: String,
    val customCategory: String?,
    val isHidden: Boolean,
    val isLocked: Boolean,
    val iconOverridePackage: String?,
    val iconOverrideResource: String?,
    val launchCount: Int,
    val lastLaunchedAt: Long,
    val installTime: Long,
    val lastUpdatedTime: Long,
) {
    fun toDomain(): AppItem = AppItem(
        packageName = packageName,
        className = className,
        userSerialNumber = userSerialNumber,
        isWorkProfile = isWorkProfile,
        label = label,
        customLabel = customLabel,
        category = runCatching { AppCategory.valueOf(category) }.getOrDefault(AppCategory.UTILITIES),
        customCategory = customCategory,
        isHidden = isHidden,
        isLocked = isLocked,
        iconOverridePackage = iconOverridePackage,
        iconOverrideResource = iconOverrideResource,
        launchCount = launchCount,
        lastLaunchedAt = lastLaunchedAt,
        installTime = installTime,
        lastUpdatedTime = lastUpdatedTime,
    )

    companion object {
        fun fromDomain(item: AppItem): AppEntity = AppEntity(
            componentKey = item.componentKey,
            packageName = item.packageName,
            className = item.className,
            userSerialNumber = item.userSerialNumber,
            isWorkProfile = item.isWorkProfile,
            label = item.label,
            customLabel = item.customLabel,
            category = item.category.name,
            customCategory = item.customCategory,
            isHidden = item.isHidden,
            isLocked = item.isLocked,
            iconOverridePackage = item.iconOverridePackage,
            iconOverrideResource = item.iconOverrideResource,
            launchCount = item.launchCount,
            lastLaunchedAt = item.lastLaunchedAt,
            installTime = item.installTime,
            lastUpdatedTime = item.lastUpdatedTime,
        )
    }
}
