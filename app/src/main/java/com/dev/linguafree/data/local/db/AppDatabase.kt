package com.dev.linguafree.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SavedWordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedWordDao(): SavedWordDao
}
