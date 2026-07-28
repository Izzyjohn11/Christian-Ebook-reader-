package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceType: String, // "EBOOK" or "BIBLE"
    val sourceId: String,   // Book ID (e.g. "practice_presence") or Verse ID (e.g. "JHN_3_16")
    val chapterIndex: Int = 0,
    val paragraphIndex: Int = -1, // -1 if whole verse or chapter
    val selectedText: String,
    val colorHex: String = "#FFF59D", // Soft Yellow, Light Green, Sky Blue, Soft Pink, Amber
    val timestamp: Long = System.currentTimeMillis()
)
