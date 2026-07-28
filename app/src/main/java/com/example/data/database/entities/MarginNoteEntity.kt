package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "margin_notes")
data class MarginNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceType: String, // "EBOOK" or "BIBLE"
    val sourceId: String,   // Book ID or Verse ID
    val title: String,      // e.g., "John 3:16" or "Chapter 1 Reflection"
    val passageSnippet: String, // Text being annotated
    val noteText: String,   // Margin / User note text
    val tag: String = "Reflection", // "Reflection", "Prayer", "Insight", "Memory Verse"
    val chapterIndex: Int = 0,
    val paragraphIndex: Int = -1,
    val timestamp: Long = System.currentTimeMillis()
)
