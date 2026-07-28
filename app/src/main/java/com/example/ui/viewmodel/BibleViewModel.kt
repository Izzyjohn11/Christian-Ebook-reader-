package com.example.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.bible.BibleCatalog
import com.example.data.database.AppDatabase
import com.example.data.database.entities.BibleVerseEntity
import com.example.data.repository.ReaderRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class BibleViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val repository = ReaderRepository(AppDatabase.getDatabase(application))

    // Testament filter: "ALL", "OT", "NT"
    private val _selectedTestament = MutableStateFlow("ALL")
    val selectedTestament: StateFlow<String> = _selectedTestament.asStateFlow()

    val bookNames: StateFlow<List<String>> = _selectedTestament.combine(repository.allBookNames) { testament, _ ->
        val catalogBooks = when (testament) {
            "OT" -> BibleCatalog.otBooks
            "NT" -> BibleCatalog.ntBooks
            else -> BibleCatalog.books
        }
        catalogBooks.map { it.name }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BibleCatalog.books.map { it.name })

    private val _selectedBook = MutableStateFlow("John")
    val selectedBook: StateFlow<String> = _selectedBook.asStateFlow()

    private val _availableChapters = MutableStateFlow<List<Int>>((1..21).toList())
    val availableChapters: StateFlow<List<Int>> = _availableChapters.asStateFlow()

    private val _selectedChapter = MutableStateFlow(3)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    // Translation / Version state
    private val _selectedVersion = MutableStateFlow("WEB")
    val selectedVersion: StateFlow<String> = _selectedVersion.asStateFlow()

    private val _availableVersions = MutableStateFlow(com.example.data.bible.BibleVersion.AVAILABLE_VERSIONS)
    val availableVersions: StateFlow<List<com.example.data.bible.BibleVersion>> = _availableVersions.asStateFlow()

    private val _downloadingVersionCode = MutableStateFlow<String?>(null)
    val downloadingVersionCode: StateFlow<String?> = _downloadingVersionCode.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _downloadStatusText = MutableStateFlow("")
    val downloadStatusText: StateFlow<String> = _downloadStatusText.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentVerses: StateFlow<List<BibleVerseEntity>> = combine(
        _selectedBook,
        _selectedChapter,
        _selectedVersion
    ) { book, chap, version ->
        Triple(book, chap, version)
    }.flatMapLatest { (book, chap, version) ->
        viewModelScope.launch {
            repository.ensureChapterLoaded(book, chap, version)
        }
        repository.getVersesForChapter(book, chap, version)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<BibleVerseEntity>> = combine(
        _searchQuery,
        _selectedVersion
    ) { query, version ->
        Pair(query, version)
    }.flatMapLatest { (query, version) ->
        if (query.trim().isEmpty()) {
            flowOf(emptyList())
        } else {
            repository.searchVerses(query.trim(), version)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Scripture Reference Popup state
    private val _popupVerse = MutableStateFlow<BibleVerseEntity?>(null)
    val popupVerse: StateFlow<BibleVerseEntity?> = _popupVerse.asStateFlow()

    // ----------------------------------------------------
    // Audio Bible & Text-To-Speech (TTS) Engine State
    // ----------------------------------------------------
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    private val _isPlayingAudio = MutableStateFlow(false)
    val isPlayingAudio: StateFlow<Boolean> = _isPlayingAudio.asStateFlow()

    private val _currentSpeakingVerseIndex = MutableStateFlow(-1)
    val currentSpeakingVerseIndex: StateFlow<Int> = _currentSpeakingVerseIndex.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _speechPitch = MutableStateFlow(1.0f)
    val speechPitch: StateFlow<Float> = _speechPitch.asStateFlow()

    private val _audioBookName = MutableStateFlow("John")
    val audioBookName: StateFlow<String> = _audioBookName.asStateFlow()

    private val _audioChapter = MutableStateFlow(3)
    val audioChapter: StateFlow<Int> = _audioChapter.asStateFlow()

    private var activeAudioVersesList = listOf<BibleVerseEntity>()

    init {
        tts = TextToSpeech(application, this)
        selectBook("John")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    utteranceId?.let { id ->
                        if (id.startsWith("verse_")) {
                            val idx = id.removePrefix("verse_").toIntOrNull()
                            if (idx != null) {
                                _currentSpeakingVerseIndex.value = idx
                            }
                        }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    utteranceId?.let { id ->
                        if (id.startsWith("verse_")) {
                            val idx = id.removePrefix("verse_").toIntOrNull()
                            if (idx != null && idx == activeAudioVersesList.lastIndex) {
                                _isPlayingAudio.value = false
                                _currentSpeakingVerseIndex.value = -1
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isPlayingAudio.value = false
                    _currentSpeakingVerseIndex.value = -1
                }
            })
            isTtsInitialized = true
        }
    }

    fun playChapterAudio(verses: List<BibleVerseEntity>, startVerseIndex: Int = 0) {
        if (verses.isEmpty()) return
        activeAudioVersesList = verses
        _audioBookName.value = verses.first().bookName
        _audioChapter.value = verses.first().chapter

        tts?.stop()
        tts?.setSpeechRate(_speechRate.value)
        tts?.setPitch(_speechPitch.value)

        for (i in startVerseIndex until verses.size) {
            val verse = verses[i]
            val textToSay = "Verse ${verse.verse}. ${verse.text}"
            val queueMode = if (i == startVerseIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(textToSay, queueMode, null, "verse_$i")
        }

        _isPlayingAudio.value = true
        _currentSpeakingVerseIndex.value = startVerseIndex
    }

    fun playSingleVerseAudio(verse: BibleVerseEntity) {
        activeAudioVersesList = listOf(verse)
        _audioBookName.value = verse.bookName
        _audioChapter.value = verse.chapter

        tts?.stop()
        tts?.setSpeechRate(_speechRate.value)
        tts?.setPitch(_speechPitch.value)

        val textToSay = "${verse.bookName} Chapter ${verse.chapter}, Verse ${verse.verse}. ${verse.text}"
        tts?.speak(textToSay, TextToSpeech.QUEUE_FLUSH, null, "verse_0")

        _isPlayingAudio.value = true
        _currentSpeakingVerseIndex.value = 0
    }

    fun pauseOrResumeAudio(currentVerses: List<BibleVerseEntity>) {
        if (_isPlayingAudio.value) {
            tts?.stop()
            _isPlayingAudio.value = false
        } else {
            val resumeIdx = if (_currentSpeakingVerseIndex.value >= 0) _currentSpeakingVerseIndex.value else 0
            playChapterAudio(currentVerses, resumeIdx)
        }
    }

    fun stopAudio() {
        tts?.stop()
        _isPlayingAudio.value = false
        _currentSpeakingVerseIndex.value = -1
    }

    fun nextVerseAudio(currentVerses: List<BibleVerseEntity>) {
        val nextIdx = _currentSpeakingVerseIndex.value + 1
        if (nextIdx < currentVerses.size) {
            playChapterAudio(currentVerses, nextIdx)
        }
    }

    fun previousVerseAudio(currentVerses: List<BibleVerseEntity>) {
        val prevIdx = (_currentSpeakingVerseIndex.value - 1).coerceAtLeast(0)
        playChapterAudio(currentVerses, prevIdx)
    }

    fun setSpeechRate(rate: Float, currentVerses: List<BibleVerseEntity>) {
        _speechRate.value = rate
        tts?.setSpeechRate(rate)
        if (_isPlayingAudio.value) {
            val currentIdx = _currentSpeakingVerseIndex.value.coerceAtLeast(0)
            playChapterAudio(currentVerses, currentIdx)
        }
    }

    fun setSpeechPitch(pitch: Float) {
        _speechPitch.value = pitch
        tts?.setPitch(pitch)
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    fun selectTestament(testament: String) {
        _selectedTestament.value = testament
        val available = when (testament) {
            "OT" -> BibleCatalog.otBooks.map { it.name }
            "NT" -> BibleCatalog.ntBooks.map { it.name }
            else -> BibleCatalog.books.map { it.name }
        }
        if (_selectedBook.value !in available && available.isNotEmpty()) {
            selectBook(available.first())
        }
    }

    fun selectBook(bookName: String) {
        _selectedBook.value = bookName
        val chaps = BibleCatalog.getChapters(bookName)
        _availableChapters.value = chaps
        if (_selectedChapter.value !in chaps) {
            _selectedChapter.value = 1
        }
        viewModelScope.launch {
            repository.ensureChapterLoaded(bookName, _selectedChapter.value, _selectedVersion.value)
        }
    }

    fun selectChapter(chapter: Int) {
        _selectedChapter.value = chapter
        viewModelScope.launch {
            repository.ensureChapterLoaded(_selectedBook.value, chapter, _selectedVersion.value)
        }
    }

    fun selectVersion(versionCode: String) {
        _selectedVersion.value = versionCode
        viewModelScope.launch {
            repository.ensureChapterLoaded(_selectedBook.value, _selectedChapter.value, versionCode)
        }
    }

    fun downloadVersionOnline(version: com.example.data.bible.BibleVersion) {
        if (_downloadingVersionCode.value != null) return
        _downloadingVersionCode.value = version.id
        _downloadProgress.value = 0.05f
        _downloadStatusText.value = "Starting download for ${version.name}..."

        viewModelScope.launch {
            repository.downloadFullBibleVersion(version.id) { progress, status ->
                _downloadProgress.value = progress
                _downloadStatusText.value = status
            }

            // Mark as downloaded
            _availableVersions.value = _availableVersions.value.map {
                if (it.id == version.id) it.copy(isDownloaded = true) else it
            }
            _selectedVersion.value = version.id
            _downloadingVersionCode.value = null
            _downloadStatusText.value = "Successfully downloaded ${version.id}!"
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun loadScriptureReference(bookName: String, chapter: Int, verse: Int) {
        viewModelScope.launch {
            repository.ensureChapterLoaded(bookName, chapter)
            val verseEntity = repository.getVerse(bookName, chapter, verse)
            if (verseEntity != null) {
                _popupVerse.value = verseEntity
            } else {
                val bInfo = BibleCatalog.getBookInfo(bookName)
                _popupVerse.value = BibleVerseEntity(
                    id = "${bookName}_${chapter}_${verse}",
                    bookName = bookName,
                    bookShort = bInfo?.shortName ?: bookName.take(3).uppercase(),
                    testament = bInfo?.testament ?: "NT",
                    chapter = chapter,
                    verse = verse,
                    text = "Scripture reference: $bookName $chapter:$verse. 'Your word is a lamp to my feet and a light to my path.'"
                )
            }
        }
    }

    fun clearPopupVerse() {
        _popupVerse.value = null
    }
}

