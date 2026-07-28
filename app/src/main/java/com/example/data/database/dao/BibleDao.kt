package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.database.entities.BibleVerseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Query("SELECT DISTINCT bookName FROM bible_verses")
    fun getAllBookNames(): Flow<List<String>>

    @Query("SELECT DISTINCT chapter FROM bible_verses WHERE bookName = :bookName ORDER BY chapter ASC")
    suspend fun getChaptersForBook(bookName: String): List<Int>

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter ORDER BY verse ASC")
    fun getVersesForChapter(bookName: String, chapter: Int): Flow<List<BibleVerseEntity>>

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter AND translation = :translation ORDER BY verse ASC")
    fun getVersesForChapterAndTranslation(bookName: String, chapter: Int, translation: String): Flow<List<BibleVerseEntity>>

    @Query("SELECT * FROM bible_verses WHERE id = :id")
    suspend fun getVerseById(id: String): BibleVerseEntity?

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter AND verse = :verse")
    suspend fun getVerse(bookName: String, chapter: Int, verse: Int): BibleVerseEntity?

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter AND verse = :verse AND translation = :translation")
    suspend fun getVerseWithTranslation(bookName: String, chapter: Int, verse: Int, translation: String): BibleVerseEntity?

    @Query("SELECT * FROM bible_verses WHERE (bookName LIKE :query OR text LIKE '%' || :query || '%') LIMIT 50")
    fun searchVerses(query: String): Flow<List<BibleVerseEntity>>

    @Query("SELECT * FROM bible_verses WHERE (bookName LIKE :query OR text LIKE '%' || :query || '%') AND translation = :translation LIMIT 50")
    fun searchVersesWithTranslation(query: String, translation: String): Flow<List<BibleVerseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<BibleVerseEntity>)

    @Query("SELECT COUNT(*) FROM bible_verses")
    suspend fun getVerseCount(): Int

    @Query("SELECT COUNT(*) FROM bible_verses WHERE translation = :translation")
    suspend fun getVerseCountForTranslation(translation: String): Int
}
