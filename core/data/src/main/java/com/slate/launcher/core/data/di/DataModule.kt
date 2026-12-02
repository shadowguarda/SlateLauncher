package com.slate.launcher.core.data.di

import android.content.Context
import androidx.room.Room
import com.slate.launcher.core.data.db.AppDao
import com.slate.launcher.core.data.db.SlateDatabase
import com.slate.launcher.core.data.repository.AppRepository
import com.slate.launcher.core.data.repository.AppRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    companion object {
        @Provides
        @Singleton
        fun provideSlateDatabase(@ApplicationContext context: Context): SlateDatabase {
            return Room.databaseBuilder(
                context,
                SlateDatabase::class.java,
                "slate_launcher.db",
            ).build()
        }

        @Provides
        fun provideAppDao(database: SlateDatabase): AppDao = database.appDao()
    }
}
