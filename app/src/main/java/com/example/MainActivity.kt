package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ScripturePopupSheet
import com.example.ui.screens.AuthProfileScreen
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.BookReaderScreen
import com.example.ui.screens.GroupReadingScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotesHighlightsScreen
import com.example.ui.screens.ReadingPlanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.BibleViewModel
import com.example.ui.viewmodel.GroupReadingViewModel
import com.example.ui.viewmodel.ReaderViewModel
import com.example.ui.viewmodel.ReadingPlanViewModel

class MainActivity : ComponentActivity() {

    private val readerViewModel: ReaderViewModel by viewModels()
    private val bibleViewModel: BibleViewModel by viewModels()
    private val readingPlanViewModel: ReadingPlanViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val groupReadingViewModel: GroupReadingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIncomingIntent(intent)

        setContent {
            MyApplicationTheme {
                MainAppContent(
                    readerViewModel = readerViewModel,
                    bibleViewModel = bibleViewModel,
                    readingPlanViewModel = readingPlanViewModel,
                    authViewModel = authViewModel,
                    groupReadingViewModel = groupReadingViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val action = intent.action
        val data: android.net.Uri? = intent.data ?: intent.getParcelableExtra(android.content.Intent.EXTRA_STREAM)
        if ((action == android.content.Intent.ACTION_VIEW || action == android.content.Intent.ACTION_SEND) && data != null) {
            readerViewModel.importPdfUri(data)
        }
    }
}

@Composable
fun MainAppContent(
    readerViewModel: ReaderViewModel,
    bibleViewModel: BibleViewModel,
    readingPlanViewModel: ReadingPlanViewModel,
    authViewModel: AuthViewModel,
    groupReadingViewModel: GroupReadingViewModel
) {
    var currentTab by remember { mutableStateOf("library") }

    val books by readerViewModel.books.collectAsStateWithLifecycle()
    val isScanningPdfs by readerViewModel.isScanningPdfs.collectAsStateWithLifecycle()
    val scanMessage by readerViewModel.scanMessage.collectAsStateWithLifecycle()
    val bookSearchQuery by readerViewModel.bookSearchQuery.collectAsStateWithLifecycle()
    val bookSearchResults by readerViewModel.bookSearchResults.collectAsStateWithLifecycle()
    val isSearchingBooks by readerViewModel.isSearchingBooks.collectAsStateWithLifecycle()
    val currentBook by readerViewModel.currentBook.collectAsStateWithLifecycle()
    val currentChapters by readerViewModel.currentChapters.collectAsStateWithLifecycle()
    val currentChapterIndex by readerViewModel.currentChapterIndex.collectAsStateWithLifecycle()
    val readerTheme by readerViewModel.readerTheme.collectAsStateWithLifecycle()
    val fontSizeSp by readerViewModel.fontSizeSp.collectAsStateWithLifecycle()
    val autoDetectScriptures by readerViewModel.autoDetectScriptures.collectAsStateWithLifecycle()
    val allHighlights by readerViewModel.allHighlights.collectAsStateWithLifecycle()
    val allMarginNotes by readerViewModel.allMarginNotes.collectAsStateWithLifecycle()
    val allBookmarks by readerViewModel.allBookmarks.collectAsStateWithLifecycle()

    val bookNames by bibleViewModel.bookNames.collectAsStateWithLifecycle()
    val selectedTestament by bibleViewModel.selectedTestament.collectAsStateWithLifecycle()
    val selectedBook by bibleViewModel.selectedBook.collectAsStateWithLifecycle()
    val availableChapters by bibleViewModel.availableChapters.collectAsStateWithLifecycle()
    val selectedChapter by bibleViewModel.selectedChapter.collectAsStateWithLifecycle()
    val selectedVersion by bibleViewModel.selectedVersion.collectAsStateWithLifecycle()
    val availableVersions by bibleViewModel.availableVersions.collectAsStateWithLifecycle()
    val downloadingVersionCode by bibleViewModel.downloadingVersionCode.collectAsStateWithLifecycle()
    val downloadProgress by bibleViewModel.downloadProgress.collectAsStateWithLifecycle()
    val downloadStatusText by bibleViewModel.downloadStatusText.collectAsStateWithLifecycle()
    val currentVerses by bibleViewModel.currentVerses.collectAsStateWithLifecycle()
    val searchQuery by bibleViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by bibleViewModel.searchResults.collectAsStateWithLifecycle()
    val popupVerse by bibleViewModel.popupVerse.collectAsStateWithLifecycle()
    val isPlayingAudio by bibleViewModel.isPlayingAudio.collectAsStateWithLifecycle()
    val currentSpeakingVerseIndex by bibleViewModel.currentSpeakingVerseIndex.collectAsStateWithLifecycle()
    val speechRate by bibleViewModel.speechRate.collectAsStateWithLifecycle()
    val speechPitch by bibleViewModel.speechPitch.collectAsStateWithLifecycle()

    val plans by readingPlanViewModel.plans.collectAsStateWithLifecycle()
    val selectedPlan by readingPlanViewModel.selectedPlan.collectAsStateWithLifecycle()
    val planDays by readingPlanViewModel.planDays.collectAsStateWithLifecycle()
    val planProgress by readingPlanViewModel.currentPlanProgress.collectAsStateWithLifecycle()
    val totalDaysCompleted by readingPlanViewModel.totalDaysCompleted.collectAsStateWithLifecycle()
    val isReminderEnabled by readingPlanViewModel.isReminderEnabled.collectAsStateWithLifecycle()
    val reminderTimeStr by readingPlanViewModel.reminderTimeStr.collectAsStateWithLifecycle()

    // Auth & Profile State
    val activeUser by authViewModel.activeUser.collectAsStateWithLifecycle()
    val authFormMode by authViewModel.authFormMode.collectAsStateWithLifecycle()
    val emailInput by authViewModel.emailInput.collectAsStateWithLifecycle()
    val passwordInput by authViewModel.passwordInput.collectAsStateWithLifecycle()
    val confirmPasswordInput by authViewModel.confirmPasswordInput.collectAsStateWithLifecycle()
    val displayNameInput by authViewModel.displayNameInput.collectAsStateWithLifecycle()
    val bioInput by authViewModel.bioInput.collectAsStateWithLifecycle()
    val avatarStyleInput by authViewModel.avatarStyleInput.collectAsStateWithLifecycle()
    val verificationCodeInput by authViewModel.verificationCodeInput.collectAsStateWithLifecycle()
    val authErrorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()
    val authSuccessMessage by authViewModel.successMessage.collectAsStateWithLifecycle()
    val authIsLoading by authViewModel.isLoading.collectAsStateWithLifecycle()

    // Group Reading State
    val allGroupRooms by groupReadingViewModel.allRooms.collectAsStateWithLifecycle()
    val activeRoom by groupReadingViewModel.activeRoom.collectAsStateWithLifecycle()
    val activeRoomMessages by groupReadingViewModel.activeRoomMessages.collectAsStateWithLifecycle()
    val chatInputText by groupReadingViewModel.chatInputText.collectAsStateWithLifecycle()
    val sharedPassageQuote by groupReadingViewModel.sharedPassageQuote.collectAsStateWithLifecycle()
    val joinCodeInput by groupReadingViewModel.joinCodeInput.collectAsStateWithLifecycle()
    val newRoomTitle by groupReadingViewModel.newRoomTitle.collectAsStateWithLifecycle()
    val newRoomDesc by groupReadingViewModel.newRoomDesc.collectAsStateWithLifecycle()
    val newRoomBookId by groupReadingViewModel.newRoomBookId.collectAsStateWithLifecycle()
    val isHostReadingAloud by groupReadingViewModel.isHostReadingAloud.collectAsStateWithLifecycle()
    val groupErrorMessage by groupReadingViewModel.errorMessage.collectAsStateWithLifecycle()
    val groupSuccessMessage by groupReadingViewModel.successMessage.collectAsStateWithLifecycle()

    // Determine whether to show bottom bar (hide if in active eBook reader view)
    val showBottomBar = currentTab != "reader"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(modifier = Modifier.testTag("main_bottom_navigation")) {
                    NavigationBarItem(
                        selected = currentTab == "library",
                        onClick = { currentTab = "library" },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                        label = { Text("Library", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_library")
                    )

                    NavigationBarItem(
                        selected = currentTab == "groups",
                        onClick = { currentTab = "groups" },
                        icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                        label = { Text("Groups", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_groups")
                    )

                    NavigationBarItem(
                        selected = currentTab == "bible",
                        onClick = { currentTab = "bible" },
                        icon = { Icon(Icons.Default.Book, contentDescription = null) },
                        label = { Text("Bible", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_bible")
                    )

                    NavigationBarItem(
                        selected = currentTab == "plan",
                        onClick = { currentTab = "plan" },
                        icon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                        label = { Text("Daily Plan", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_plan")
                    )

                    NavigationBarItem(
                        selected = currentTab == "profile",
                        onClick = { currentTab = "profile" },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                        label = { Text("Profile", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_profile")
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        ScaffoldContent(
            currentTab = currentTab,
            books = books,
            isScanningPdfs = isScanningPdfs,
            scanMessage = scanMessage,
            bookSearchQuery = bookSearchQuery,
            bookSearchResults = bookSearchResults,
            isSearchingBooks = isSearchingBooks,
            currentBook = currentBook,
            currentChapters = currentChapters,
            currentChapterIndex = currentChapterIndex,
            readerTheme = readerTheme,
            fontSizeSp = fontSizeSp,
            autoDetectScriptures = autoDetectScriptures,
            allHighlights = allHighlights,
            allMarginNotes = allMarginNotes,
            allBookmarks = allBookmarks,
            bookNames = bookNames,
            selectedTestament = selectedTestament,
            selectedBook = selectedBook,
            availableChapters = availableChapters,
            selectedChapter = selectedChapter,
            selectedVersion = selectedVersion,
            availableVersions = availableVersions,
            downloadingVersionCode = downloadingVersionCode,
            downloadProgress = downloadProgress,
            downloadStatusText = downloadStatusText,
            currentVerses = currentVerses,
            searchQuery = searchQuery,
            searchResults = searchResults,
            isPlayingAudio = isPlayingAudio,
            currentSpeakingVerseIndex = currentSpeakingVerseIndex,
            speechRate = speechRate,
            speechPitch = speechPitch,
            plans = plans,
            selectedPlan = selectedPlan,
            planDays = planDays,
            planProgress = planProgress,
            totalDaysCompleted = totalDaysCompleted,
            isReminderEnabled = isReminderEnabled,
            reminderTimeStr = reminderTimeStr,
            activeUser = activeUser,
            authFormMode = authFormMode,
            emailInput = emailInput,
            passwordInput = passwordInput,
            confirmPasswordInput = confirmPasswordInput,
            displayNameInput = displayNameInput,
            bioInput = bioInput,
            avatarStyleInput = avatarStyleInput,
            verificationCodeInput = verificationCodeInput,
            authErrorMessage = authErrorMessage,
            authSuccessMessage = authSuccessMessage,
            authIsLoading = authIsLoading,
            allGroupRooms = allGroupRooms,
            activeRoom = activeRoom,
            activeRoomMessages = activeRoomMessages,
            chatInputText = chatInputText,
            sharedPassageQuote = sharedPassageQuote,
            joinCodeInput = joinCodeInput,
            newRoomTitle = newRoomTitle,
            newRoomDesc = newRoomDesc,
            newRoomBookId = newRoomBookId,
            isHostReadingAloud = isHostReadingAloud,
            groupErrorMessage = groupErrorMessage,
            groupSuccessMessage = groupSuccessMessage,
            authViewModel = authViewModel,
            groupReadingViewModel = groupReadingViewModel,
            onSelectTab = { tab -> currentTab = tab },
            modifier = Modifier.padding(innerPadding),
            onScanPdfEbooks = {
                readerViewModel.scanPdfEbooks()
            },
            onImportPdfUri = { uri ->
                readerViewModel.importPdfUri(uri)
            },
            onClearScanMessage = {
                readerViewModel.clearScanMessage()
            },
            onSearchBookQueryChanged = { query, targetBookId ->
                readerViewModel.onSearchQueryChanged(query, targetBookId)
            },
            onClearBookSearch = {
                readerViewModel.clearBookSearch()
            },
            onOpenBook = { bookId ->
                readerViewModel.openBook(bookId)
                currentTab = "reader"
            },
            onOpenBookAtChapter = { bookId, chapIdx ->
                readerViewModel.openBook(bookId, chapIdx)
                currentTab = "reader"
            },
            onToggleFavorite = { bookId, status ->
                readerViewModel.toggleFavorite(bookId, status)
            },
            onSelectChapter = { index ->
                readerViewModel.selectChapter(index)
            },
            onUpdateReadingProgress = { bookId, chapIdx, progress ->
                readerViewModel.updateReadingProgress(bookId, chapIdx, progress)
            },
            onBackToLibrary = {
                currentTab = "library"
            },
            onThemeSelected = { theme ->
                readerViewModel.setReaderTheme(theme)
            },
            onFontSizeChanged = { size ->
                readerViewModel.setFontSize(size)
            },
            onToggleAutoDetectScriptures = {
                readerViewModel.toggleAutoDetectScriptures()
            },
            onAddHighlight = { srcType, srcId, chapIdx, paraIdx, text, color ->
                readerViewModel.addHighlight(srcType, srcId, chapIdx, paraIdx, text, color)
            },
            onAddMarginNote = { srcType, srcId, title, snippet, noteText, tag, chapIdx, paraIdx ->
                readerViewModel.addMarginNote(srcType, srcId, title, snippet, noteText, tag, chapIdx, paraIdx)
            },
            onToggleBookmark = { srcType, srcId, title, sub, bName, chapIdx, verseNum, paraIdx ->
                readerViewModel.toggleBookmark(srcType, srcId, title, sub, bName, chapIdx, verseNum, paraIdx)
            },
            onDeleteHighlight = { id ->
                readerViewModel.deleteHighlight(id)
            },
            onDeleteMarginNote = { id ->
                readerViewModel.deleteMarginNote(id)
            },
            onDeleteBookmark = { id ->
                readerViewModel.deleteBookmark(id)
            },
            onSelectTestament = { testament ->
                bibleViewModel.selectTestament(testament)
            },
            onSelectBook = { bookName ->
                bibleViewModel.selectBook(bookName)
            },
            onSelectBibleChapter = { chap ->
                bibleViewModel.selectChapter(chap)
            },
            onSelectVersion = { version ->
                bibleViewModel.selectVersion(version)
            },
            onDownloadVersion = { version ->
                bibleViewModel.downloadVersionOnline(version)
            },
            onSearchQueryChange = { query ->
                bibleViewModel.setSearchQuery(query)
            },
            onLoadScripturePopup = { bName, chap, verse ->
                bibleViewModel.loadScriptureReference(bName, chap, verse)
            },
            onPlayChapterAudio = {
                bibleViewModel.playChapterAudio(currentVerses)
            },
            onPlaySingleVerseAudio = { verse ->
                bibleViewModel.playSingleVerseAudio(verse)
            },
            onTogglePlayPauseAudio = {
                bibleViewModel.pauseOrResumeAudio(currentVerses)
            },
            onStopAudio = {
                bibleViewModel.stopAudio()
            },
            onNextVerseAudio = {
                bibleViewModel.nextVerseAudio(currentVerses)
            },
            onPreviousVerseAudio = {
                bibleViewModel.previousVerseAudio(currentVerses)
            },
            onSetSpeechRate = { rate ->
                bibleViewModel.setSpeechRate(rate, currentVerses)
            },
            onSetSpeechPitch = { pitch ->
                bibleViewModel.setSpeechPitch(pitch)
            },
            onSelectPlan = { planId ->
                readingPlanViewModel.selectPlan(planId)
            },
            onToggleDayCompleted = { dayNum, isDone ->
                readingPlanViewModel.toggleDayCompleted(dayNum, isDone)
            },
            onToggleReminder = { enabled ->
                readingPlanViewModel.setReminderEnabled(enabled)
            },
            onTriggerTestNotification = {
                readingPlanViewModel.triggerTestNotification()
            },
            onOpenBibleRef = { scRef ->
                val parts = scRef.split(" ")
                val bName = parts.getOrNull(0) ?: "John"
                val chapStr = parts.getOrNull(1)?.split(":")?.getOrNull(0) ?: "1"
                val chap = chapStr.toIntOrNull() ?: 1
                bibleViewModel.selectBook(bName)
                bibleViewModel.selectChapter(chap)
                currentTab = "bible"
            }
        )

        // Global Auto-Connected Scripture Reference Sheet Popup
        ScripturePopupSheet(
            verse = popupVerse,
            onDismiss = { bibleViewModel.clearPopupVerse() },
            onJumpToBible = { bName, chap ->
                bibleViewModel.selectBook(bName)
                bibleViewModel.selectChapter(chap)
                currentTab = "bible"
            },
            onAddNote = { snippet, title ->
                readerViewModel.addMarginNote(
                    sourceType = "BIBLE",
                    sourceId = popupVerse?.id ?: "verse",
                    title = title,
                    passageSnippet = snippet,
                    noteText = "",
                    tag = "Reflection"
                )
            }
        )
    }
}

@Composable
private fun ScaffoldContent(
    currentTab: String,
    books: List<com.example.data.database.entities.BookEntity>,
    isScanningPdfs: Boolean = false,
    scanMessage: String? = null,
    bookSearchQuery: String = "",
    bookSearchResults: List<com.example.ui.viewmodel.BookSearchResult> = emptyList(),
    isSearchingBooks: Boolean = false,
    currentBook: com.example.data.database.entities.BookEntity?,
    currentChapters: List<com.example.data.database.entities.BookChapter>,
    currentChapterIndex: Int,
    readerTheme: com.example.ui.viewmodel.ReaderTheme,
    fontSizeSp: Float,
    autoDetectScriptures: Boolean,
    allHighlights: List<com.example.data.database.entities.HighlightEntity>,
    allMarginNotes: List<com.example.data.database.entities.MarginNoteEntity>,
    allBookmarks: List<com.example.data.database.entities.BookmarkEntity> = emptyList(),
    bookNames: List<String>,
    selectedTestament: String = "ALL",
    selectedBook: String,
    availableChapters: List<Int>,
    selectedChapter: Int,
    selectedVersion: String = "WEB",
    availableVersions: List<com.example.data.bible.BibleVersion> = com.example.data.bible.BibleVersion.AVAILABLE_VERSIONS,
    downloadingVersionCode: String? = null,
    downloadProgress: Float = 0f,
    downloadStatusText: String = "",
    currentVerses: List<com.example.data.database.entities.BibleVerseEntity>,
    searchQuery: String,
    searchResults: List<com.example.data.database.entities.BibleVerseEntity>,
    isPlayingAudio: Boolean = false,
    currentSpeakingVerseIndex: Int = -1,
    speechRate: Float = 1.0f,
    speechPitch: Float = 1.0f,
    plans: List<com.example.data.database.entities.ReadingPlanEntity>,
    selectedPlan: com.example.data.database.entities.ReadingPlanEntity?,
    planDays: List<com.example.data.database.entities.ReadingPlanDay>,
    planProgress: List<com.example.data.database.entities.ReadingPlanProgressEntity>,
    totalDaysCompleted: Int,
    isReminderEnabled: Boolean,
    reminderTimeStr: String,
    activeUser: com.example.data.database.entities.UserEntity? = null,
    authFormMode: com.example.ui.viewmodel.AuthFormMode = com.example.ui.viewmodel.AuthFormMode.SIGN_IN,
    emailInput: String = "",
    passwordInput: String = "",
    confirmPasswordInput: String = "",
    displayNameInput: String = "",
    bioInput: String = "",
    avatarStyleInput: String = "BURGUNDY",
    verificationCodeInput: String = "",
    authErrorMessage: String? = null,
    authSuccessMessage: String? = null,
    authIsLoading: Boolean = false,
    allGroupRooms: List<com.example.data.database.entities.GroupReadingRoomEntity> = emptyList(),
    activeRoom: com.example.data.database.entities.GroupReadingRoomEntity? = null,
    activeRoomMessages: List<com.example.data.database.entities.GroupChatMessageEntity> = emptyList(),
    chatInputText: String = "",
    sharedPassageQuote: String? = null,
    joinCodeInput: String = "",
    newRoomTitle: String = "",
    newRoomDesc: String = "",
    newRoomBookId: String = "",
    isHostReadingAloud: Boolean = false,
    groupErrorMessage: String? = null,
    groupSuccessMessage: String? = null,
    authViewModel: AuthViewModel,
    groupReadingViewModel: GroupReadingViewModel,
    onSelectTab: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    onScanPdfEbooks: () -> Unit = {},
    onImportPdfUri: (android.net.Uri) -> Unit = {},
    onClearScanMessage: () -> Unit = {},
    onSearchBookQueryChanged: (String, String?) -> Unit = { _, _ -> },
    onClearBookSearch: () -> Unit = {},
    onOpenBook: (String) -> Unit,
    onOpenBookAtChapter: (String, Int) -> Unit = { id, _ -> onOpenBook(id) },
    onToggleFavorite: (String, Boolean) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onUpdateReadingProgress: (String, Int, Float) -> Unit = { _, _, _ -> },
    onBackToLibrary: () -> Unit,
    onThemeSelected: (com.example.ui.viewmodel.ReaderTheme) -> Unit,
    onFontSizeChanged: (Float) -> Unit,
    onToggleAutoDetectScriptures: () -> Unit,
    onAddHighlight: (String, String, Int, Int, String, String) -> Unit,
    onAddMarginNote: (String, String, String, String, String, String, Int, Int) -> Unit,
    onToggleBookmark: (String, String, String, String, String, Int, Int, Int) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteHighlight: (Long) -> Unit,
    onDeleteMarginNote: (Long) -> Unit,
    onDeleteBookmark: (Long) -> Unit = {},
    onSelectTestament: (String) -> Unit = {},
    onSelectBook: (String) -> Unit,
    onSelectBibleChapter: (Int) -> Unit,
    onSelectVersion: (String) -> Unit = {},
    onDownloadVersion: (com.example.data.bible.BibleVersion) -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onLoadScripturePopup: (String, Int, Int) -> Unit,
    onPlayChapterAudio: () -> Unit = {},
    onPlaySingleVerseAudio: (com.example.data.database.entities.BibleVerseEntity) -> Unit = {},
    onTogglePlayPauseAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onNextVerseAudio: () -> Unit = {},
    onPreviousVerseAudio: () -> Unit = {},
    onSetSpeechRate: (Float) -> Unit = {},
    onSetSpeechPitch: (Float) -> Unit = {},
    onSelectPlan: (String) -> Unit,
    onToggleDayCompleted: (Int, Boolean) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onTriggerTestNotification: () -> Unit,
    onOpenBibleRef: (String) -> Unit
) {
    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        when (currentTab) {
            "library" -> LibraryScreen(
                books = books,
                isScanningPdfs = isScanningPdfs,
                scanMessage = scanMessage,
                bookSearchQuery = bookSearchQuery,
                bookSearchResults = bookSearchResults,
                isSearchingBooks = isSearchingBooks,
                onSearchQueryChanged = onSearchBookQueryChanged,
                onClearBookSearch = onClearBookSearch,
                onOpenBook = onOpenBook,
                onOpenBookAtChapter = onOpenBookAtChapter,
                onToggleFavorite = onToggleFavorite,
                onScanPdfEbooks = onScanPdfEbooks,
                onImportPdfUri = onImportPdfUri,
                onClearScanMessage = onClearScanMessage
            )

            "reader" -> BookReaderScreen(
                book = currentBook,
                chapters = currentChapters,
                currentChapterIndex = currentChapterIndex,
                highlights = allHighlights,
                marginNotes = allMarginNotes,
                bookmarks = allBookmarks,
                readerTheme = readerTheme,
                fontSizeSp = fontSizeSp,
                autoDetectScriptures = autoDetectScriptures,
                bookSearchQuery = bookSearchQuery,
                bookSearchResults = bookSearchResults,
                isSearchingBooks = isSearchingBooks,
                onSearchQueryChanged = onSearchBookQueryChanged,
                onClearBookSearch = onClearBookSearch,
                onSelectChapter = onSelectChapter,
                onBackToLibrary = onBackToLibrary,
                onThemeSelected = onThemeSelected,
                onFontSizeChanged = onFontSizeChanged,
                onToggleAutoDetectScriptures = onToggleAutoDetectScriptures,
                onAddHighlight = onAddHighlight,
                onAddMarginNote = onAddMarginNote,
                onToggleBookmark = onToggleBookmark,
                onLoadScripturePopup = onLoadScripturePopup,
                onUpdateReadingProgress = onUpdateReadingProgress
            )

            "bible" -> BibleScreen(
                bookNames = bookNames,
                selectedTestament = selectedTestament,
                selectedBook = selectedBook,
                availableChapters = availableChapters,
                selectedChapter = selectedChapter,
                selectedVersionCode = selectedVersion,
                availableVersions = availableVersions,
                downloadingVersionCode = downloadingVersionCode,
                downloadProgress = downloadProgress,
                downloadStatusText = downloadStatusText,
                verses = currentVerses,
                searchQuery = searchQuery,
                searchResults = searchResults,
                highlights = allHighlights,
                marginNotes = allMarginNotes,
                bookmarks = allBookmarks,
                isPlayingAudio = isPlayingAudio,
                currentSpeakingVerseIndex = currentSpeakingVerseIndex,
                speechRate = speechRate,
                speechPitch = speechPitch,
                onSelectTestament = onSelectTestament,
                onSelectBook = onSelectBook,
                onSelectChapter = onSelectBibleChapter,
                onSelectVersion = onSelectVersion,
                onDownloadVersion = onDownloadVersion,
                onSearchQueryChange = onSearchQueryChange,
                onAddHighlight = onAddHighlight,
                onAddMarginNote = onAddMarginNote,
                onToggleBookmark = onToggleBookmark,
                onPlayChapterAudio = onPlayChapterAudio,
                onPlaySingleVerseAudio = onPlaySingleVerseAudio,
                onTogglePlayPauseAudio = onTogglePlayPauseAudio,
                onStopAudio = onStopAudio,
                onNextVerseAudio = onNextVerseAudio,
                onPreviousVerseAudio = onPreviousVerseAudio,
                onSetSpeechRate = onSetSpeechRate,
                onSetSpeechPitch = onSetSpeechPitch
            )

            "plan" -> ReadingPlanScreen(
                plans = plans,
                selectedPlan = selectedPlan,
                planDays = planDays,
                planProgress = planProgress,
                totalDaysCompleted = totalDaysCompleted,
                isReminderEnabled = isReminderEnabled,
                reminderTimeStr = reminderTimeStr,
                onSelectPlan = onSelectPlan,
                onToggleDayCompleted = onToggleDayCompleted,
                onToggleReminder = onToggleReminder,
                onTriggerTestNotification = onTriggerTestNotification,
                onOpenEbookRef = { ebookId, chapIdx ->
                    onOpenBook(ebookId)
                    onSelectChapter(chapIdx)
                },
                onOpenBibleRef = onOpenBibleRef
            )

            "notes" -> NotesHighlightsScreen(
                highlights = allHighlights,
                marginNotes = allMarginNotes,
                bookmarks = allBookmarks,
                onDeleteHighlight = onDeleteHighlight,
                onDeleteMarginNote = onDeleteMarginNote,
                onDeleteBookmark = onDeleteBookmark,
                onOpenEbookBookmark = { ebookId, chapIdx ->
                    onOpenBook(ebookId)
                    onSelectChapter(chapIdx)
                },
                onOpenBibleBookmark = { bName, chap ->
                    onSelectBook(bName)
                    onSelectBibleChapter(chap)
                }
            )

            "groups" -> GroupReadingScreen(
                currentUser = activeUser,
                allRooms = allGroupRooms,
                activeRoom = activeRoom,
                chatMessages = activeRoomMessages,
                books = books,
                chatInputText = chatInputText,
                sharedQuote = sharedPassageQuote,
                joinCodeInput = joinCodeInput,
                newRoomTitle = newRoomTitle,
                newRoomDesc = newRoomDesc,
                newRoomBookId = newRoomBookId,
                isHostReadingAloud = isHostReadingAloud,
                errorMessage = groupErrorMessage,
                successMessage = groupSuccessMessage,
                onChatInputChanged = { text -> groupReadingViewModel.chatInputText.value = text },
                onJoinCodeChanged = { code -> groupReadingViewModel.joinCodeInput.value = code },
                onNewRoomTitleChanged = { t -> groupReadingViewModel.newRoomTitle.value = t },
                onNewRoomDescChanged = { d -> groupReadingViewModel.newRoomDesc.value = d },
                onNewRoomBookSelected = { id, title ->
                    groupReadingViewModel.newRoomBookId.value = id
                    groupReadingViewModel.newRoomBookTitle.value = title
                },
                onEnterRoom = { id -> groupReadingViewModel.enterRoom(id) },
                onLeaveRoom = { groupReadingViewModel.leaveRoom() },
                onSendChatMessage = { groupReadingViewModel.sendChatMessage(activeUser) },
                onCreateRoom = { groupReadingViewModel.createRoom(activeUser) },
                onJoinRoomByCode = { groupReadingViewModel.joinRoomByCode() },
                onSyncHostChapterPosition = { chapIdx -> groupReadingViewModel.syncHostChapterPosition(chapIdx) },
                onToggleHostReadingAloud = { groupReadingViewModel.toggleHostReadingAloud() },
                onClearSharedQuote = { groupReadingViewModel.clearSharedPassageQuote() },
                onClearMessages = { groupReadingViewModel.clearMessages() },
                onOpenBookReader = { bId, chapIdx ->
                    onOpenBook(bId)
                    onSelectChapter(chapIdx)
                    onSelectTab("reader")
                }
            )

            "profile" -> AuthProfileScreen(
                activeUser = activeUser,
                authFormMode = authFormMode,
                emailInput = emailInput,
                passwordInput = passwordInput,
                confirmPasswordInput = confirmPasswordInput,
                displayNameInput = displayNameInput,
                bioInput = bioInput,
                avatarStyleInput = avatarStyleInput,
                verificationCodeInput = verificationCodeInput,
                errorMessage = authErrorMessage,
                successMessage = authSuccessMessage,
                isLoading = authIsLoading,
                onEmailChanged = { e -> authViewModel.emailInput.value = e },
                onPasswordChanged = { p -> authViewModel.passwordInput.value = p },
                onConfirmPasswordChanged = { cp -> authViewModel.confirmPasswordInput.value = cp },
                onDisplayNameChanged = { n -> authViewModel.displayNameInput.value = n },
                onBioChanged = { b -> authViewModel.bioInput.value = b },
                onAvatarStyleChanged = { s -> authViewModel.avatarStyleInput.value = s },
                onVerificationCodeChanged = { c -> authViewModel.verificationCodeInput.value = c },
                onSetFormMode = { mode -> authViewModel.setAuthFormMode(mode) },
                onSignUp = { authViewModel.signUp() },
                onSignIn = { authViewModel.signIn() },
                onVerifyEmailCode = { authViewModel.verifyEmailCode() },
                onResendCode = { authViewModel.resendVerificationCode() },
                onSaveProfile = { authViewModel.saveProfileChanges() },
                onPrepareEditProfile = { u -> authViewModel.prepareEditProfile(u) },
                onSignOut = { authViewModel.signOut() },
                onClearMessages = { authViewModel.clearMessages() },
                onOpenGroupReadingTab = { onSelectTab("groups") }
            )

            "settings" -> SettingsScreen(
                readerTheme = readerTheme,
                fontSizeSp = fontSizeSp,
                autoDetectScriptures = autoDetectScriptures,
                isReminderEnabled = isReminderEnabled,
                reminderTimeStr = reminderTimeStr,
                onThemeSelected = onThemeSelected,
                onFontSizeChanged = onFontSizeChanged,
                onToggleAutoDetectScriptures = onToggleAutoDetectScriptures,
                onToggleReminder = onToggleReminder,
                onTriggerTestNotification = onTriggerTestNotification
            )
        }
    }
}
