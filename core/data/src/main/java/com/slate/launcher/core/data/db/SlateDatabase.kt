package com.slate.launcher.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AppEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SlateDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
