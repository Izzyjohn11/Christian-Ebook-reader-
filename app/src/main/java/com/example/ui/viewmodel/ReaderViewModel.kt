package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.entities.BookChapter
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.BookmarkEntity
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import com.example.data.repository.ReaderRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReaderTheme {
    PARCHMENT,
    SEPIA,
    NIGHT
}

class ReaderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReaderRepository(AppDatabase.getDatabase(application))

    val books: StateFlow<List<BookEntity>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteBooks: StateFlow<List<BookEntity>> = repository.favoriteBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHighlights: StateFlow<List<HighlightEntity>> = repository.allHighlights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMarginNotes: StateFlow<List<MarginNoteEntity>> = repository.allMarginNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently open eBook state
    private val _currentBook = MutableStateFlow<BookEntity?>(null)
    val currentBook: StateFlow<BookEntity?> = _currentBook.asStateFlow()

    private val _currentChapters = MutableStateFlow<List<BookChapter>>(emptyList())
    val currentChapters: StateFlow<List<BookChapter>> = _currentChapters.asStateFlow()

    private val _currentChapterIndex = MutableStateFlow(0)
    val currentChapterIndex: StateFlow<Int> = _currentChapterIndex.asStateFlow()

    // Library & Reader Local Search
    private val _bookSearchQuery = MutableStateFlow("")
    val bookSearchQuery: StateFlow<String> = _bookSearchQuery.asStateFlow()

    private val _bookSearchResults = MutableStateFlow<List<BookSearchResult>>(emptyList())
    val bookSearchResults: StateFlow<List<BookSearchResult>> = _bookSearchResults.asStateFlow()

    private val _isSearchingBooks = MutableStateFlow(false)
    val isSearchingBooks: StateFlow<Boolean> = _isSearchingBooks.asStateFlow()

    // Reader appearance customization
    private val _readerTheme = MutableStateFlow(ReaderTheme.PARCHMENT)
    val readerTheme: StateFlow<ReaderTheme> = _readerTheme.asStateFlow()

    private val _fontSizeSp = MutableStateFlow(18f)
    val fontSizeSp: StateFlow<Float> = _fontSizeSp.asStateFlow()

    private val _autoDetectScriptures = MutableStateFlow(true)
    val autoDetectScriptures: StateFlow<Boolean> = _autoDetectScriptures.asStateFlow()

    private val _isScanningPdfs = MutableStateFlow(false)
    val isScanningPdfs: StateFlow<Boolean> = _isScanningPdfs.asStateFlow()

    private val _scanMessage = MutableStateFlow<String?>(null)
    val scanMessage: StateFlow<String?> = _scanMessage.asStateFlow()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    init {
        viewModelScope.launch {
            repository.checkAndSeedDatabase(getApplication())
        }
    }

    fun scanPdfEbooks() {
        viewModelScope.launch {
            _isScanningPdfs.value = true
            _scanMessage.value = "Scanning device for eBooks (EPUB, PDF, TXT, MD, HTML, FB2)..."
            val count = repository.scanAndImportPdfEbooks(getApplication())
            _isScanningPdfs.value = false
            _scanMessage.value = "Scan complete! Found $count eBook file(s)."
        }
    }

    fun importPdfUri(uri: android.net.Uri) {
        viewModelScope.launch {
            _isScanningPdfs.value = true
            _scanMessage.value = "Importing selected eBook file..."
            val importedBook = repository.importPdfFromUri(getApplication(), uri)
            _isScanningPdfs.value = false
            if (importedBook != null) {
                _scanMessage.value = "Successfully imported '${importedBook.title}' (${importedBook.category})!"
                openBook(importedBook.id)
            } else {
                _scanMessage.value = "Failed to import eBook file."
            }
        }
    }

    fun clearScanMessage() {
        _scanMessage.value = null
    }

    fun openBook(bookId: String, targetChapter: Int? = null) {
        viewModelScope.launch {
            val book = repository.getBookById(bookId)
            if (book != null) {
                _currentBook.value = book
                val chapterList = parseChapters(book.contentJson)
                _currentChapters.value = chapterList
                val chapIdx = targetChapter ?: book.currentChapter
                _currentChapterIndex.value = chapIdx.coerceIn(0, (chapterList.size - 1).coerceAtLeast(0))
            }
        }
    }

    fun selectChapter(index: Int) {
        val maxIdx = _currentChapters.value.size - 1
        if (index in 0..maxIdx) {
            _currentChapterIndex.value = index
            val book = _currentBook.value
            if (book != null) {
                updateReadingProgress(book.id, index, 0f)
            }
        }
    }

    fun updateReadingProgress(bookId: String, chapterIndex: Int, scrollProgress: Float) {
        viewModelScope.launch {
            repository.updateReadingProgress(bookId, chapterIndex, scrollProgress)
            val current = _currentBook.value
            if (current?.id == bookId) {
                _currentBook.value = current.copy(
                    currentChapter = chapterIndex,
                    currentScrollProgress = scrollProgress,
                    lastReadTimestamp = System.currentTimeMillis()
                )
            }
        }
    }

    fun toggleFavorite(bookId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleBookFavorite(bookId, !currentStatus)
        }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        _readerTheme.value = theme
    }

    fun setFontSize(sizeSp: Float) {
        _fontSizeSp.value = sizeSp.coerceIn(12f, 30f)
    }

    fun toggleAutoDetectScriptures() {
        _autoDetectScriptures.value = !_autoDetectScriptures.value
    }

    fun addHighlight(
        sourceType: String,
        sourceId: String,
        chapterIndex: Int,
        paragraphIndex: Int,
        selectedText: String,
        colorHex: String
    ) {
        viewModelScope.launch {
            repository.saveHighlight(
                HighlightEntity(
                    sourceType = sourceType,
                    sourceId = sourceId,
                    chapterIndex = chapterIndex,
                    paragraphIndex = paragraphIndex,
                    selectedText = selectedText,
                    colorHex = colorHex
                )
            )
        }
    }

    fun deleteHighlight(id: Long) {
        viewModelScope.launch {
            repository.deleteHighlight(id)
        }
    }

    fun addMarginNote(
        sourceType: String,
        sourceId: String,
        title: String,
        passageSnippet: String,
        noteText: String,
        tag: String,
        chapterIndex: Int = 0,
        paragraphIndex: Int = -1
    ) {
        viewModelScope.launch {
            repository.saveMarginNote(
                MarginNoteEntity(
                    sourceType = sourceType,
                    sourceId = sourceId,
                    title = title,
                    passageSnippet = passageSnippet,
                    noteText = noteText,
                    tag = tag,
                    chapterIndex = chapterIndex,
                    paragraphIndex = paragraphIndex
                )
            )
        }
    }

    fun deleteMarginNote(id: Long) {
        viewModelScope.launch {
            repository.deleteMarginNote(id)
        }
    }

    fun toggleBookmark(
        sourceType: String,
        sourceId: String,
        title: String,
        subtitle: String,
        bookName: String = "",
        chapterIndex: Int = 0,
        verseNumber: Int = -1,
        paragraphIndex: Int = -1,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.toggleBookmark(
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
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun onSearchQueryChanged(query: String, targetBookId: String? = null) {
        _bookSearchQuery.value = query
        if (query.trim().length < 2) {
            _bookSearchResults.value = emptyList()
            _isSearchingBooks.value = false
            return
        }

        viewModelScope.launch {
            _isSearchingBooks.value = true
            val results = mutableListOf<BookSearchResult>()
            val queryLower = query.trim().lowercase()

            val targetBooks = if (targetBookId != null) {
                books.value.filter { it.id == targetBookId }
            } else {
                books.value
            }

            for (book in targetBooks) {
                if (results.size >= 80) break
                val chapters = parseChapters(book.contentJson)

                for ((chapIdx, chap) in chapters.withIndex()) {
                    if (results.size >= 80) break

                    for ((paraIdx, para) in chap.paragraphs.withIndex()) {
                        if (results.size >= 80) break

                        val paraLower = para.lowercase()
                        val matchIndex = paraLower.indexOf(queryLower)
                        if (matchIndex != -1) {
                            // Extract snippet
                            val start = (matchIndex - 35).coerceAtLeast(0)
                            val end = (matchIndex + queryLower.length + 45).coerceAtMost(para.length)
                            val prefix = if (start > 0) "..." else ""
                            val suffix = if (end < para.length) "..." else ""
                            val snippet = prefix + para.substring(start, end) + suffix

                            results.add(
                                BookSearchResult(
                                    bookId = book.id,
                                    bookTitle = book.title,
                                    bookAuthor = book.author,
                                    chapterIndex = chapIdx,
                                    chapterTitle = chap.title,
                                    paragraphIndex = paraIdx,
                                    snippet = snippet,
                                    matchKeyword = query.trim()
                                )
                            )
                        }
                    }
                }
            }

            _bookSearchResults.value = results
            _isSearchingBooks.value = false
        }
    }

    fun clearBookSearch() {
        _bookSearchQuery.value = ""
        _bookSearchResults.value = emptyList()
        _isSearchingBooks.value = false
    }

    private fun parseChapters(json: String): List<BookChapter> {
        return try {
            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

data class BookSearchResult(
    val bookId: String,
    val bookTitle: String,
    val bookAuthor: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val paragraphIndex: Int,
    val snippet: String,
    val matchKeyword: String
)

