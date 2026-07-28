package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteHighlightDao {
    // Highlights
    @Query("SELECT * FROM highlights ORDER BY timestamp DESC")
    fun getAllHighlights(): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE sourceType = :sourceType AND sourceId = :sourceId")
    fun getHighlightsForSource(sourceType: String, sourceId: String): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity): Long

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlight(id: Long)

    // Margin Notes
    @Query("SELECT * FROM margin_notes ORDER BY timestamp DESC")
    fun getAllMarginNotes(): Flow<List<MarginNoteEntity>>

    @Query("SELECT * FROM margin_notes WHERE sourceType = :sourceType AND sourceId = :sourceId")
    fun getMarginNotesForSource(sourceType: String, sourceId: String): Flow<List<MarginNoteEntity>>

    @Query("SELECT * FROM margin_notes WHERE tag = :tag ORDER BY timestamp DESC")
    fun getNotesByTag(tag: String): Flow<List<MarginNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarginNote(note: MarginNoteEntity): Long

    @Query("DELETE FROM margin_notes WHERE id = :id")
    suspend fun deleteMarginNote(id: Long)
}
