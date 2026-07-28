package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_plans")
data class ReadingPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val durationDays: Int,
    val category: String, // "New Testament", "Wisdom & Poetry", "Foundations", "Devotional"
    val daysJson: String  // List<ReadingPlanDay> as JSON
)

data class ReadingPlanDay(
    val dayNumber: Int,
    val title: String,
    val scriptureReferences: List<String>, // e.g. ["John 1", "John 2", "Psalm 1"]
    val ebookReference: String? = null     // e.g. "practice_presence:0"
)
