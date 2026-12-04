package com.dev.linguafree.di

import android.content.Context
import androidx.room.Room
import com.dev.linguafree.data.local.db.AppDatabase
import com.dev.linguafree.data.local.db.SavedWordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "linguafree_offline_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideSavedWordDao(db: AppDatabase): SavedWordDao {
        return db.savedWordDao()
    }
}
