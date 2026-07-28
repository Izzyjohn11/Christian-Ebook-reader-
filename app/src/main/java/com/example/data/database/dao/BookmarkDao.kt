package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.database.entities.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE sourceType = :sourceType ORDER BY timestamp DESC")
    fun getBookmarksBySourceType(sourceType: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE sourceType = :sourceType AND sourceId = :sourceId AND chapterIndex = :chapterIndex AND verseNumber = :verseNumber LIMIT 1")
    suspend fun findBookmark(sourceType: String, sourceId: String, chapterIndex: Int, verseNumber: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    @Query("DELETE FROM bookmarks WHERE sourceType = :sourceType AND sourceId = :sourceId AND chapterIndex = :chapterIndex AND verseNumber = :verseNumber")
    suspend fun deleteBookmarkByLocation(sourceType: String, sourceId: String, chapterIndex: Int, verseNumber: Int)
}
