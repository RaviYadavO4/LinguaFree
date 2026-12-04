package com.dev.linguafree.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_words")
data class SavedWordEntity(
    @PrimaryKey
    val translatedWord: String,
    val originalWord: String,
    val langCode: String
)
