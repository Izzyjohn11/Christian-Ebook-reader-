package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.entities.BibleVerseEntity
import com.example.data.database.entities.BookmarkEntity
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import com.example.data.bible.BibleVersion
import com.example.ui.components.AudioBibleBar
import com.example.ui.components.BibleVersionDownloadDialog
import com.example.ui.components.HighlightNoteDialog
import com.example.ui.components.ScriptureSelectionModal
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun BibleScreen(
    bookNames: List<String>,
    selectedTestament: String = "ALL",
    selectedBook: String,
    availableChapters: List<Int>,
    selectedChapter: Int,
    selectedVersionCode: String = "WEB",
    availableVersions: List<BibleVersion> = BibleVersion.AVAILABLE_VERSIONS,
    downloadingVersionCode: String? = null,
    downloadProgress: Float = 0f,
    downloadStatusText: String = "",
    verses: List<BibleVerseEntity>,
    searchQuery: String,
    searchResults: List<BibleVerseEntity>,
    highlights: List<HighlightEntity>,
    marginNotes: List<MarginNoteEntity>,
    bookmarks: List<BookmarkEntity> = emptyList(),
    isPlayingAudio: Boolean = false,
    currentSpeakingVerseIndex: Int = -1,
    speechRate: Float = 1.0f,
    speechPitch: Float = 1.0f,
    onSelectTestament: (String) -> Unit = {},
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVersion: (String) -> Unit = {},
    onDownloadVersion: (BibleVersion) -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onAddHighlight: (sourceType: String, sourceId: String, chapterIdx: Int, paraIdx: Int, selectedText: String, colorHex: String) -> Unit,
    onAddMarginNote: (sourceType: String, sourceId: String, title: String, passageSnippet: String, noteText: String, tag: String, chapterIdx: Int, paraIdx: Int) -> Unit,
    onToggleBookmark: (sourceType: String, sourceId: String, title: String, subtitle: String, bookName: String, chapterIdx: Int, verseNum: Int, paraIdx: Int) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onPlayChapterAudio: () -> Unit = {},
    onPlaySingleVerseAudio: (BibleVerseEntity) -> Unit = {},
    onTogglePlayPauseAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onNextVerseAudio: () -> Unit = {},
    onPreviousVerseAudio: () -> Unit = {},
    onSetSpeechRate: (Float) -> Unit = {},
    onSetSpeechPitch: (Float) -> Unit = {}
) {
    var activeVerseForNote by remember { mutableStateOf<BibleVerseEntity?>(null) }
    var showScriptureNavigatorModal by remember { mutableStateOf(false) }
    var showVersionDownloadDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bible_screen")
    ) {
        // Top Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showScriptureNavigatorModal = true }
                            .testTag("open_scripture_navigator_header")
                    ) {
                        Text(
                            text = "HOLY BIBLE • 66 BOOKS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$selectedBook $selectedChapter",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent,
                                modifier = Modifier.clickable { showScriptureNavigatorModal = true }
                            ) {
                                Text(
                                    text = "FAST JUMP ▼",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BurgundyPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Translation Selector Chip
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clickable { showVersionDownloadDialog = true }
                                .testTag("open_version_dialog_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedVersionCode,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "▼",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Listen to Chapter Button
                        Button(
                            onClick = onPlayChapterAudio,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = BurgundyPrimary
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("listen_chapter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Listen to Chapter",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Listen",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        // Modals
        if (showScriptureNavigatorModal) {
            ScriptureSelectionModal(
                currentBook = selectedBook,
                currentChapter = selectedChapter,
                onDismiss = { showScriptureNavigatorModal = false },
                onScriptureSelected = { bName, chap, _ ->
                    onSelectBook(bName)
                    onSelectChapter(chap)
                    showScriptureNavigatorModal = false
                }
            )
        }

        if (showVersionDownloadDialog) {
            BibleVersionDownloadDialog(
                activeVersionCode = selectedVersionCode,
                availableVersions = availableVersions,
                downloadingVersionCode = downloadingVersionCode,
                downloadProgress = downloadProgress,
                downloadStatusText = downloadStatusText,
                onDismiss = { showVersionDownloadDialog = false },
                onSelectVersion = { ver ->
                    onSelectVersion(ver.id)
                    showVersionDownloadDialog = false
                },
                onDownloadVersion = { ver ->
                    onDownloadVersion(ver)
                }
            )
        }

        // Floating Audio Bible Player Bar when audio is active
        if (isPlayingAudio || currentSpeakingVerseIndex >= 0) {
            AudioBibleBar(
                isPlaying = isPlayingAudio,
                bookName = selectedBook,
                chapter = selectedChapter,
                currentVerseIndex = currentSpeakingVerseIndex,
                totalVersesCount = verses.size,
                currentVerses = verses,
                speechRate = speechRate,
                speechPitch = speechPitch,
                onTogglePlayPause = onTogglePlayPauseAudio,
                onStopAudio = onStopAudio,
                onNextVerse = onNextVerseAudio,
                onPreviousVerse = onPreviousVerseAudio,
                onSetSpeechRate = onSetSpeechRate,
                onSetSpeechPitch = onSetSpeechPitch,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search scripture across all 66 books...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("bible_search_input")
        )

        if (searchQuery.trim().isEmpty()) {
            // Testament filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedTestament == "ALL",
                        onClick = { onSelectTestament("ALL") },
                        label = { Text("All Books (66)") },
                        modifier = Modifier.testTag("testament_chip_all")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTestament == "OT",
                        onClick = { onSelectTestament("OT") },
                        label = { Text("Old Testament (39)") },
                        modifier = Modifier.testTag("testament_chip_ot")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTestament == "NT",
                        onClick = { onSelectTestament("NT") },
                        label = { Text("New Testament (27)") },
                        modifier = Modifier.testTag("testament_chip_nt")
                    )
                }
            }

            // Book selector tabs
            if (bookNames.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = bookNames.indexOf(selectedBook).coerceAtLeast(0),
                    edgePadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    bookNames.forEach { book ->
                        val isSelected = book == selectedBook
                        Tab(
                            selected = isSelected,
                            onClick = { onSelectBook(book) },
                            text = {
                                Text(
                                    text = book,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.Serif
                                )
                            },
                            modifier = Modifier.testTag("book_tab_$book")
                        )
                    }
                }
            }

            // Chapter selector row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(availableChapters) { chap ->
                    val isSelected = chap == selectedChapter
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectChapter(chap) },
                        label = { Text("Chapter $chap") },
                        modifier = Modifier.testTag("bible_chapter_chip_$chap")
                    )
                }
            }

            // Verses list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                itemsIndexed(verses, key = { _, v -> v.id }) { index, verse ->
                    val verseHighlights = highlights.filter {
                        it.sourceType == "BIBLE" && it.sourceId == verse.id
                    }
                    val verseNotes = marginNotes.filter {
                        it.sourceType == "BIBLE" && it.sourceId == verse.id
                    }
                    val isVerseBookmarked = bookmarks.any {
                        it.sourceType == "BIBLE" && it.bookName == verse.bookName && it.chapterIndex == verse.chapter && it.verseNumber == verse.verse
                    }
                    val isSpeakingThisVerse = isPlayingAudio && currentSpeakingVerseIndex == index

                    BibleVerseItem(
                        verse = verse,
                        highlights = verseHighlights,
                        notes = verseNotes,
                        isBookmarked = isVerseBookmarked,
                        isSpeaking = isSpeakingThisVerse,
                        onVerseClick = { activeVerseForNote = verse },
                        onReadVerseAloud = { onPlaySingleVerseAudio(verse) },
                        onToggleBookmark = {
                            onToggleBookmark(
                                "BIBLE",
                                verse.id,
                                "${verse.bookName} ${verse.chapter}:${verse.verse}",
                                verse.text,
                                verse.bookName,
                                verse.chapter,
                                verse.verse,
                                -1
                            )
                        }
                    )
                }
            }
        } else {
            // Search Results View
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    Text(
                        text = "Found ${searchResults.size} verses for '$searchQuery'",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(searchResults, key = { "search_${it.id}" }) { verse ->
                    val isVerseBookmarked = bookmarks.any {
                        it.sourceType == "BIBLE" && it.bookName == verse.bookName && it.chapterIndex == verse.chapter && it.verseNumber == verse.verse
                    }
                    BibleVerseItem(
                        verse = verse,
                        highlights = emptyList(),
                        notes = emptyList(),
                        isBookmarked = isVerseBookmarked,
                        isSpeaking = false,
                        onVerseClick = { activeVerseForNote = verse },
                        onReadVerseAloud = { onPlaySingleVerseAudio(verse) },
                        onToggleBookmark = {
                            onToggleBookmark(
                                "BIBLE",
                                verse.id,
                                "${verse.bookName} ${verse.chapter}:${verse.verse}",
                                verse.text,
                                verse.bookName,
                                verse.chapter,
                                verse.verse,
                                -1
                            )
                        }
                    )
                }
            }
        }
    }

    // Dialog for adding highlight or note to verse
    val currentVerseForNote = activeVerseForNote
    if (currentVerseForNote != null) {
        HighlightNoteDialog(
            initialPassageSnippet = "“${currentVerseForNote.text}”",
            initialTitle = "${currentVerseForNote.bookName} ${currentVerseForNote.chapter}:${currentVerseForNote.verse}",
            onDismiss = { activeVerseForNote = null },
            onSaveHighlight = { colorHex ->
                onAddHighlight("BIBLE", currentVerseForNote.id, currentVerseForNote.chapter, currentVerseForNote.verse, currentVerseForNote.text, colorHex)
            },
            onSaveNote = { noteText, tag ->
                onAddMarginNote("BIBLE", currentVerseForNote.id, "${currentVerseForNote.bookName} ${currentVerseForNote.chapter}:${currentVerseForNote.verse}", currentVerseForNote.text, noteText, tag, currentVerseForNote.chapter, currentVerseForNote.verse)
            }
        )
    }
}

@Composable
private fun BibleVerseItem(
    verse: BibleVerseEntity,
    highlights: List<HighlightEntity>,
    notes: List<MarginNoteEntity>,
    isBookmarked: Boolean,
    isSpeaking: Boolean = false,
    onVerseClick: () -> Unit,
    onReadVerseAloud: () -> Unit = {},
    onToggleBookmark: () -> Unit
) {
    val highlightColor = highlights.firstOrNull()?.let {
        try { Color(android.graphics.Color.parseColor(it.colorHex)) } catch (e: Exception) { Color(0xFFFFF59D) }
    }

    val backgroundColor = if (isSpeaking) {
        GoldAccent.copy(alpha = 0.22f)
    } else {
        highlightColor ?: Color.Transparent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onVerseClick() }
            .padding(10.dp)
            .testTag("bible_verse_item_${verse.id}")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isSpeaking) GoldAccent else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${verse.verse}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSpeaking) BurgundyPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${verse.bookName} ${verse.chapter}:${verse.verse}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )

                        if (isSpeaking) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = BurgundyPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "SPEAKING",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BurgundyPrimary
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Listen to individual verse button
                        IconButton(
                            onClick = onReadVerseAloud,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("read_verse_aloud_${verse.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Read Verse Aloud",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("bookmark_verse_${verse.id}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove verse bookmark" else "Bookmark verse",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text(
                    text = verse.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 17.sp,
                        lineHeight = 24.sp
                    ),
                    fontFamily = FontFamily.Serif,
                    fontWeight = if (isSpeaking) FontWeight.Medium else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                )

                notes.forEach { note ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Margin Note: ${note.noteText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
