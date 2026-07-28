package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_plan_progress")
data class ReadingPlanProgressEntity(
    @PrimaryKey val id: String, // e.g. "plan_nt_90_day_1"
    val planId: String,
    val dayNumber: Int,
    val isCompleted: Boolean = false,
    val completedTimestamp: Long = 0L
)
