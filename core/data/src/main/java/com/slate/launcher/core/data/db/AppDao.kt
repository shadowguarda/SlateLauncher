package com.slate.launcher.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM apps ORDER BY COALESCE(NULLIF(customLabel, ''), label) COLLATE NOCASE ASC")
    fun observeAllApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps")
    suspend fun getAllAppsSnapshot(): List<AppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<AppEntity>)

    @Query("DELETE FROM apps WHERE componentKey IN (:keys)")
    suspend fun deleteByKeys(keys: List<String>)

    @Query("UPDATE apps SET launchCount = launchCount + 1, lastLaunchedAt = :timestamp WHERE componentKey = :componentKey")
    suspend fun recordLaunch(componentKey: String, timestamp: Long)

    @Query("UPDATE apps SET isHidden = :hidden WHERE componentKey = :componentKey")
    suspend fun setHidden(componentKey: String, hidden: Boolean)

    @Query("UPDATE apps SET isLocked = :locked WHERE componentKey = :componentKey")
    suspend fun setLocked(componentKey: String, locked: Boolean)

    @Query("UPDATE apps SET customLabel = :customLabel WHERE componentKey = :componentKey")
    suspend fun setCustomLabel(componentKey: String, customLabel: String?)

    @Query("UPDATE apps SET customCategory = :customCategory WHERE componentKey = :componentKey")
    suspend fun setCustomCategory(componentKey: String, customCategory: String?)

    @Transaction
    suspend fun syncDiscoveredApps(discovered: List<AppEntity>) {
        val existingByKey = getAllAppsSnapshot().associateBy { it.componentKey }
        val merged = discovered.map { fresh ->
            val old = existingByKey[fresh.componentKey]
            if (old != null) {
                fresh.copy(
                    customLabel = old.customLabel,
                    customCategory = old.customCategory,
                    isHidden = old.isHidden,
                    isLocked = old.isLocked,
                    iconOverridePackage = old.iconOverridePackage,
                    iconOverrideResource = old.iconOverrideResource,
                    launchCount = old.launchCount,
                    lastLaunchedAt = old.lastLaunchedAt,
                )
            } else {
                fresh
            }
        }
        val discoveredKeys = discovered.mapTo(HashSet()) { it.componentKey }
        val removedKeys = existingByKey.keys.filterNot { it in discoveredKeys }
        if (removedKeys.isNotEmpty()) {
            deleteByKeys(removedKeys)
        }
        if (merged.isNotEmpty()) {
            upsertAll(merged)
        }
    }
}
