package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bible_verses")
data class BibleVerseEntity(
    @PrimaryKey val id: String, // e.g. "JHN_3_16" or "PSA_23_1"
    val bookName: String, // e.g. "John", "Psalms"
    val bookShort: String, // e.g. "JHN", "PSA"
    val testament: String, // "OT" or "NT"
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translation: String = "WEB" // World English Bible
)
