package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.database.entities.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM ebooks ORDER BY lastReadTimestamp DESC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM ebooks WHERE id = :id")
    suspend fun getBookById(id: String): BookEntity?

    @Query("SELECT * FROM ebooks WHERE isFavorite = 1")
    fun getFavoriteBooks(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

    @Query("UPDATE ebooks SET currentChapter = :chapter, currentScrollProgress = :progress, lastReadTimestamp = :timestamp WHERE id = :id")
    suspend fun updateReadingProgress(id: String, chapter: Int, progress: Float, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE ebooks SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM ebooks WHERE id IN ('practice_presence', 'pilgrims_progress', 'abide_in_christ', 'morning_evening')")
    suspend fun deleteSampleBooks()

    @Query("DELETE FROM ebooks")
    suspend fun deleteAllBooks()
}
