package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ebooks")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val description: String,
    val coverStyle: String = "BURGUNDY", // BURGUNDY, NAVY, FOREST, GOLD, BROWN
    val category: String = "Classic Devotional",
    val chaptersCount: Int,
    val contentJson: String, // List<BookChapter> as JSON string or structured text
    val currentChapter: Int = 0,
    val currentScrollProgress: Float = 0f,
    val isFavorite: Boolean = false,
    val lastReadTimestamp: Long = System.currentTimeMillis()
)

data class BookChapter(
    val chapterIndex: Int,
    val title: String,
    val paragraphs: List<String>
)
