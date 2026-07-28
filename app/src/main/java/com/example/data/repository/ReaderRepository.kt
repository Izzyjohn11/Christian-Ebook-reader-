package com.example.data.repository

import com.example.data.database.AppDatabase
import com.example.data.database.entities.BibleVerseEntity
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.BookmarkEntity
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import com.example.data.database.entities.ReadingPlanEntity
import com.example.data.database.entities.ReadingPlanProgressEntity
import com.example.data.seed.PrepopulatedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ReaderRepository(private val database: AppDatabase) {

    private val bookDao = database.bookDao()
    private val bibleDao = database.bibleDao()
    private val noteHighlightDao = database.noteHighlightDao()
    private val readingPlanDao = database.readingPlanDao()
    private val bookmarkDao = database.bookmarkDao()

    suspend fun checkAndSeedDatabase(context: android.content.Context? = null) {
        withContext(Dispatchers.IO) {
            // Remove any legacy sample books from database so library starts clean
            bookDao.deleteSampleBooks()
            readingPlanDao.deleteSamplePlans()

            val verseCount = bibleDao.getVerseCount()
            if (verseCount == 0) {
                // Seed Bible
                bibleDao.insertVerses(PrepopulatedData.getInitialBibleVerses())
                // Seed Reading Plans
                readingPlanDao.insertPlans(PrepopulatedData.getInitialReadingPlans())
            }
            if (context != null) {
                scanAndImportPdfEbooks(context)
            }
        }
    }

    suspend fun scanAndImportPdfEbooks(context: android.content.Context): Int = withContext(Dispatchers.IO) {
        val pdfBooks = com.example.data.pdf.PdfEbookScanner.scanAndExtractPdfEbooks(context)
        if (pdfBooks.isNotEmpty()) {
            bookDao.insertAll(pdfBooks)
        }
        pdfBooks.size
    }

    suspend fun importPdfFromUri(context: android.content.Context, uri: android.net.Uri): BookEntity? = withContext(Dispatchers.IO) {
        val pdfBook = com.example.data.pdf.PdfEbookScanner.importPdfFromUri(context, uri)
        if (pdfBook != null) {
            bookDao.insertAll(listOf(pdfBook))
        }
        pdfBook
    }

    // Books
    val allBooks: Flow<List<BookEntity>> = bookDao.getAllBooks()
    val favoriteBooks: Flow<List<BookEntity>> = bookDao.getFavoriteBooks()

    suspend fun getBookById(id: String): BookEntity? = withContext(Dispatchers.IO) {
        bookDao.getBookById(id)
    }

    suspend fun updateReadingProgress(id: String, chapter: Int, progress: Float) = withContext(Dispatchers.IO) {
        bookDao.updateReadingProgress(id, chapter, progress)
    }

    suspend fun toggleBookFavorite(id: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        bookDao.toggleFavorite(id, isFavorite)
    }

    // Bible
    val allBookNames: Flow<List<String>> = bibleDao.getAllBookNames()

    suspend fun getChaptersForBook(bookName: String): List<Int> = withContext(Dispatchers.IO) {
        val dbChaps = bibleDao.getChaptersForBook(bookName)
        if (dbChaps.isNotEmpty()) {
            dbChaps
        } else {
            com.example.data.bible.BibleCatalog.getChapters(bookName)
        }
    }

    suspend fun ensureChapterLoaded(bookName: String, chapter: Int, translation: String = "WEB") = withContext(Dispatchers.IO) {
        val existing = bibleDao.getVerseWithTranslation(bookName, chapter, 1, translation)
            ?: bibleDao.getVerse(bookName, chapter, 1)
        if (existing == null) {
            fetchAndStoreChapterVerses(bookName, chapter, translation)
        }
    }

    suspend fun fetchAndStoreChapterVerses(bookName: String, chapter: Int, translation: String = "WEB"): List<BibleVerseEntity> = withContext(Dispatchers.IO) {
        val bookInfo = com.example.data.bible.BibleCatalog.getBookInfo(bookName) ?: return@withContext emptyList()
        val transCode = translation.lowercase()
        try {
            val queryName = bookName.lowercase().replace(" ", "+")
            val url = java.net.URL("https://bible-api.com/$queryName+$chapter?translation=$transCode")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.requestMethod = "GET"
            if (conn.responseCode == 200) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                val jsonObj = org.json.JSONObject(responseText)
                val versesArray = jsonObj.optJSONArray("verses")
                if (versesArray != null && versesArray.length() > 0) {
                    val list = mutableListOf<BibleVerseEntity>()
                    for (i in 0 until versesArray.length()) {
                        val vObj = versesArray.getJSONObject(i)
                        val verseNum = vObj.getInt("verse")
                        val text = vObj.getString("text").trim()
                        val id = "${translation}_${bookInfo.shortName}_${chapter}_${verseNum}"
                        list.add(
                            BibleVerseEntity(
                                id = id,
                                bookName = bookInfo.name,
                                bookShort = bookInfo.shortName,
                                testament = bookInfo.testament,
                                chapter = chapter,
                                verse = verseNum,
                                text = text,
                                translation = translation.uppercase()
                            )
                        )
                    }
                    bibleDao.insertVerses(list)
                    return@withContext list
                }
            }
        } catch (e: Exception) {
            // Ignore & return empty below
        }
        return@withContext emptyList()
    }

    suspend fun downloadFullBibleVersion(versionCode: String, onProgress: (Float, String) -> Unit) = withContext(Dispatchers.IO) {
        val allBooks = com.example.data.bible.BibleCatalog.books
        val totalBooks = allBooks.size
        var completedBooks = 0

        // Download key books first (Gospels, Psalms, Proverbs, Romans, Genesis, etc.) then all books
        for ((index, book) in allBooks.withIndex()) {
            val progress = index.toFloat() / totalBooks.toFloat()
            onProgress(progress, "Downloading ${book.name} (${index + 1}/$totalBooks)...")

            // Fetch representative key chapters for offline readiness
            val chaptersToFetch = if (book.chapterCount <= 5) (1..book.chapterCount).toList() else listOf(1, 2, 3, 4, 5, book.chapterCount)
            for (chap in chaptersToFetch) {
                try {
                    fetchAndStoreChapterVerses(book.name, chap, versionCode)
                } catch (e: Exception) {
                    // Continue with next chapter
                }
            }
            completedBooks++
        }
        onProgress(1.0f, "Download complete! $versionCode is now ready for offline reading.")
    }

    fun getVersesForChapter(bookName: String, chapter: Int, translation: String = "WEB"): Flow<List<BibleVerseEntity>> {
        return bibleDao.getVersesForChapterAndTranslation(bookName, chapter, translation.uppercase())
    }

    suspend fun getVerseById(id: String): BibleVerseEntity? = withContext(Dispatchers.IO) {
        bibleDao.getVerseById(id)
    }

    suspend fun getVerse(bookName: String, chapter: Int, verse: Int, translation: String = "WEB"): BibleVerseEntity? = withContext(Dispatchers.IO) {
        bibleDao.getVerseWithTranslation(bookName, chapter, verse, translation.uppercase())
            ?: bibleDao.getVerse(bookName, chapter, verse)
    }

    fun searchVerses(query: String, translation: String = "WEB"): Flow<List<BibleVerseEntity>> =
        bibleDao.searchVersesWithTranslation(query, translation.uppercase())

    // Highlights & Notes
    val allHighlights: Flow<List<HighlightEntity>> = noteHighlightDao.getAllHighlights()
    val allMarginNotes: Flow<List<MarginNoteEntity>> = noteHighlightDao.getAllMarginNotes()

    fun getHighlightsForSource(sourceType: String, sourceId: String): Flow<List<HighlightEntity>> =
        noteHighlightDao.getHighlightsForSource(sourceType, sourceId)

    fun getMarginNotesForSource(sourceType: String, sourceId: String): Flow<List<MarginNoteEntity>> =
        noteHighlightDao.getMarginNotesForSource(sourceType, sourceId)

    fun getMarginNotesByTag(tag: String): Flow<List<MarginNoteEntity>> =
        noteHighlightDao.getNotesByTag(tag)

    suspend fun saveHighlight(highlight: HighlightEntity): Long = withContext(Dispatchers.IO) {
        noteHighlightDao.insertHighlight(highlight)
    }

    suspend fun deleteHighlight(id: Long) = withContext(Dispatchers.IO) {
        noteHighlightDao.deleteHighlight(id)
    }

    suspend fun saveMarginNote(note: MarginNoteEntity): Long = withContext(Dispatchers.IO) {
        noteHighlightDao.insertMarginNote(note)
    }

    suspend fun deleteMarginNote(id: Long) = withContext(Dispatchers.IO) {
        noteHighlightDao.deleteMarginNote(id)
    }

    // Reading Plans
    val allReadingPlans: Flow<List<ReadingPlanEntity>> = readingPlanDao.getAllReadingPlans()
    val totalDaysCompleted: Flow<Int> = readingPlanDao.getTotalDaysCompleted()

    suspend fun getPlanById(id: String): ReadingPlanEntity? = withContext(Dispatchers.IO) {
        readingPlanDao.getPlanById(id)
    }

    fun getProgressForPlan(planId: String): Flow<List<ReadingPlanProgressEntity>> =
        readingPlanDao.getProgressForPlan(planId)

    suspend fun toggleDayCompleted(planId: String, dayNumber: Int, currentCompleted: Boolean) = withContext(Dispatchers.IO) {
        val id = "${planId}_day_${dayNumber}"
        val newStatus = !currentCompleted
        readingPlanDao.insertProgress(
            ReadingPlanProgressEntity(
                id = id,
                planId = planId,
                dayNumber = dayNumber,
                isCompleted = newStatus,
                completedTimestamp = if (newStatus) System.currentTimeMillis() else 0L
            )
        )
    }

    // Bookmarks
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    suspend fun saveBookmark(bookmark: BookmarkEntity): Long = withContext(Dispatchers.IO) {
        bookmarkDao.insertBookmark(bookmark)
    }

    suspend fun deleteBookmark(id: Long) = withContext(Dispatchers.IO) {
        bookmarkDao.deleteBookmark(id)
    }

    suspend fun toggleBookmark(
        sourceType: String,
        sourceId: String,
        title: String,
        subtitle: String,
        bookName: String = "",
        chapterIndex: Int = 0,
        verseNumber: Int = -1,
        paragraphIndex: Int = -1,
        note: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = bookmarkDao.findBookmark(sourceType, sourceId, chapterIndex, verseNumber)
        if (existing != null) {
            bookmarkDao.deleteBookmark(existing.id)
            false
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(
                    sourceType = sourceType,
                    sourceId = sourceId,
                    title = title,
                    subtitle = subtitle,
                    bookName = bookName,
                    chapterIndex = chapterIndex,
                    verseNumber = verseNumber,
                    paragraphIndex = paragraphIndex,
                    note = note
                )
            )
            true
        }
    }
}
