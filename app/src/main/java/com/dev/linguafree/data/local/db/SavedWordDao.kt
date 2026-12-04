package com.dev.linguafree.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedWordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<SavedWordEntity>)

    @Query("SELECT * FROM saved_words WHERE langCode = :langCode")
    fun getWordsByLanguage(langCode: String): Flow<List<SavedWordEntity>>
}
