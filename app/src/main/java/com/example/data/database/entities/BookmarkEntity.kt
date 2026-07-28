package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceType: String,    // "EBOOK" or "BIBLE"
    val sourceId: String,      // Book ID (for EBOOK) or Verse ID/Reference (for BIBLE)
    val title: String,         // e.g., "The Pilgrim's Progress - Chapter 2" or "John 3:16"
    val subtitle: String,      // Snippet or verse preview text
    val bookName: String = "", // e.g., "John" or "The Pilgrim's Progress"
    val chapterIndex: Int = 0, // Chapter index (0-based) for EBOOK, Chapter number (1-based) for BIBLE
    val verseNumber: Int = -1, // Verse number for BIBLE, -1 for EBOOK
    val paragraphIndex: Int = -1, // Paragraph index for EBOOK
    val note: String = "",     // Optional user note for bookmark
    val timestamp: Long = System.currentTimeMillis()
)
