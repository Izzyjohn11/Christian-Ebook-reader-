package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.entities.BookChapter
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.BookmarkEntity
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import com.example.data.parser.ScriptureDetector
import com.example.data.parser.ScriptureMatch
import com.example.ui.components.HighlightNoteDialog
import com.example.ui.components.ReaderToolbar
import com.example.ui.components.ScripturePopupSheet
import com.example.ui.theme.NightReaderBg
import com.example.ui.theme.NightReaderText
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaText
import com.example.ui.viewmodel.ReaderTheme

import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.example.ui.viewmodel.BookSearchResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookReaderScreen(
    book: BookEntity?,
    chapters: List<BookChapter>,
    currentChapterIndex: Int,
    highlights: List<HighlightEntity>,
    marginNotes: List<MarginNoteEntity>,
    bookmarks: List<BookmarkEntity> = emptyList(),
    readerTheme: ReaderTheme,
    fontSizeSp: Float,
    autoDetectScriptures: Boolean,
    bookSearchQuery: String = "",
    bookSearchResults: List<BookSearchResult> = emptyList(),
    isSearchingBooks: Boolean = false,
    onSearchQueryChanged: (query: String, targetBookId: String?) -> Unit = { _, _ -> },
    onClearBookSearch: () -> Unit = {},
    onSelectChapter: (Int) -> Unit,
    onBackToLibrary: () -> Unit,
    onThemeSelected: (ReaderTheme) -> Unit,
    onFontSizeChanged: (Float) -> Unit,
    onToggleAutoDetectScriptures: () -> Unit,
    onAddHighlight: (sourceType: String, sourceId: String, chapterIdx: Int, paraIdx: Int, selectedText: String, colorHex: String) -> Unit,
    onAddMarginNote: (sourceType: String, sourceId: String, title: String, passageSnippet: String, noteText: String, tag: String, chapterIdx: Int, paraIdx: Int) -> Unit,
    onToggleBookmark: (sourceType: String, sourceId: String, title: String, subtitle: String, bookName: String, chapterIdx: Int, verseNum: Int, paraIdx: Int) -> Unit,
    onLoadScripturePopup: (bookName: String, chapter: Int, verse: Int) -> Unit,
    onUpdateReadingProgress: (bookId: String, chapterIndex: Int, progress: Float) -> Unit = { _, _, _ -> }
) {
    if (book == null || chapters.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading eBook chapter...")
        }
        return
    }

    val currentChapter = chapters.getOrNull(currentChapterIndex) ?: chapters.first()

    // Check if current chapter is bookmarked
    val isCurrentChapterBookmarked = bookmarks.any {
        it.sourceType == "EBOOK" && it.sourceId == book.id && it.chapterIndex == currentChapterIndex
    }

    // Screen colors based on reader theme
    val (backgroundColor, textColor, containerColor) = when (readerTheme) {
        ReaderTheme.PARCHMENT -> Triple(ParchmentLight, Color(0xFF2C1D11), Color(0xFFFFFDF9))
        ReaderTheme.SEPIA -> Triple(SepiaBackground, SepiaText, Color(0xFFEADCB9))
        ReaderTheme.NIGHT -> Triple(NightReaderBg, NightReaderText, Color(0xFF1E1E1E))
    }

    var showToolbar by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchScopeThisBookOnly by remember { mutableStateOf(true) }
    var activeNoteDialogParagraphIndex by remember { mutableStateOf<Int?>(null) }
    var activeParagraphText by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    var isInitialScrollRestored by remember(book.id, currentChapterIndex) { mutableStateOf(false) }

    // Automatically restore saved reading scroll position upon opening chapter
    LaunchedEffect(book.id, currentChapterIndex, chapters) {
        if (!isInitialScrollRestored) {
            if (book.currentChapter == currentChapterIndex && book.currentScrollProgress > 0f) {
                val totalParagraphs = currentChapter.paragraphs.size
                val totalItems = totalParagraphs + 1
                val targetIndex = (book.currentScrollProgress * totalItems).toInt().coerceIn(0, totalParagraphs)
                if (targetIndex > 0) {
                    listState.scrollToItem(targetIndex)
                }
            } else {
                listState.scrollToItem(0)
            }
            isInitialScrollRestored = true
        }
    }

    // Continuously monitor and report scroll position within chapter
    LaunchedEffect(listState, book.id, currentChapterIndex) {
        snapshotFlow {
            val totalItems = currentChapter.paragraphs.size + 1
            if (totalItems > 1) {
                val visibleIndex = listState.firstVisibleItemIndex
                val offset = listState.firstVisibleItemScrollOffset
                val itemProgress = visibleIndex.toFloat() / (totalItems - 1).coerceAtLeast(1).toFloat()
                val offsetProgress = (offset.toFloat() / 1000f) / totalItems.toFloat()
                (itemProgress + offsetProgress).coerceIn(0f, 1f)
            } else {
                0f
            }
        }
        .distinctUntilChanged()
        .collect { progress ->
            if (isInitialScrollRestored) {
                onUpdateReadingProgress(book.id, currentChapterIndex, progress)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .testTag("book_reader_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top Reader Bar
            Surface(
                color = containerColor,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackToLibrary,
                            modifier = Modifier.testTag("reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back to library",
                                tint = textColor
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                maxLines = 1
                            )
                            Text(
                                text = "Chapter ${currentChapterIndex + 1}: ${currentChapter.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Search Toggle Button
                        IconButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) {
                                    onClearBookSearch()
                                }
                            },
                            modifier = Modifier.testTag("reader_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search phrase or keywords",
                                tint = if (showSearch) MaterialTheme.colorScheme.primary else textColor
                            )
                        }

                        // Bookmark Chapter Toggle Button
                        IconButton(
                            onClick = {
                                val firstSnippet = currentChapter.paragraphs.firstOrNull()?.take(80) ?: currentChapter.title
                                onToggleBookmark(
                                    "EBOOK",
                                    book.id,
                                    "${book.title} - Ch ${currentChapterIndex + 1}",
                                    firstSnippet,
                                    book.title,
                                    currentChapterIndex,
                                    -1,
                                    -1
                                )
                            },
                            modifier = Modifier.testTag("bookmark_chapter_button")
                        ) {
                            Icon(
                                imageVector = if (isCurrentChapterBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isCurrentChapterBookmarked) "Remove bookmark" else "Bookmark chapter",
                                tint = if (isCurrentChapterBookmarked) MaterialTheme.colorScheme.primary else textColor
                            )
                        }

                        IconButton(
                            onClick = { showToolbar = !showToolbar },
                            modifier = Modifier.testTag("reader_settings_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Reader controls",
                                tint = textColor
                            )
                        }
                    }
                }
            }

            // Local Search Overlay/Bar
            if (showSearch) {
                Surface(
                    color = containerColor,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = bookSearchQuery,
                                onValueChange = { q ->
                                    val targetId = if (searchScopeThisBookOnly) book.id else null
                                    onSearchQueryChanged(q, targetId)
                                },
                                placeholder = { Text("Search phrase/keywords...", color = textColor.copy(alpha = 0.5f)) },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = textColor)
                                },
                                trailingIcon = {
                                    if (bookSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = onClearBookSearch) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = textColor)
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = textColor.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reader_search_input")
                            )

                            IconButton(onClick = {
                                showSearch = false
                                onClearBookSearch()
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search", tint = textColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Scope Filter Chips: "This Book" vs "All Books"
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = searchScopeThisBookOnly,
                                onClick = {
                                    searchScopeThisBookOnly = true
                                    onSearchQueryChanged(bookSearchQuery, book.id)
                                },
                                label = { Text("This Book Only") },
                                modifier = Modifier.testTag("search_scope_this_book")
                            )

                            FilterChip(
                                selected = !searchScopeThisBookOnly,
                                onClick = {
                                    searchScopeThisBookOnly = false
                                    onSearchQueryChanged(bookSearchQuery, null)
                                },
                                label = { Text("Entire Library") },
                                modifier = Modifier.testTag("search_scope_all_books")
                            )

                            if (isSearchingBooks) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (bookSearchResults.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Found ${bookSearchResults.size} matching passage(s):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(bookSearchResults) { result ->
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelectChapter(result.chapterIndex)
                                                showSearch = false
                                            }
                                            .testTag("reader_search_result_item")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${result.bookTitle} • ${result.chapterTitle}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "Para ${result.paragraphIndex + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = result.snippet,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (bookSearchQuery.trim().length >= 2 && !isSearchingBooks) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No matching passages found for '$bookSearchQuery'",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Chapter Navigation Bar
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(containerColor.copy(alpha = 0.8f))
                    .padding(vertical = 6.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(chapters) { index, chap ->
                    val isSelected = index == currentChapterIndex
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectChapter(index) },
                        label = {
                            Text(
                                text = "Ch ${index + 1}",
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else textColor
                            )
                        },
                        modifier = Modifier.testTag("chapter_chip_$index")
                    )
                }
            }

            // Toolbar drawer if toggled
            if (showToolbar) {
                ReaderToolbar(
                    currentTheme = readerTheme,
                    currentFontSizeSp = fontSizeSp,
                    autoDetectScriptures = autoDetectScriptures,
                    onThemeSelected = onThemeSelected,
                    onFontSizeChanged = onFontSizeChanged,
                    onToggleAutoDetectScriptures = onToggleAutoDetectScriptures
                )
            }

            // Reading progress bar
            val totalChapters = chapters.size.coerceAtLeast(1)
            val currentScrollVal = if (book.currentChapter == currentChapterIndex) book.currentScrollProgress else 0f
            val overallBookProgress = ((currentChapterIndex.toFloat() + currentScrollVal) / totalChapters.toFloat()).coerceIn(0f, 1f)

            Surface(
                color = containerColor,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LinearProgressIndicator(
                        progress = { overallBookProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = textColor.copy(alpha = 0.15f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${(overallBookProgress * 100).toInt()}% Read",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor.copy(alpha = 0.8f),
                        modifier = Modifier.testTag("reading_progress_percentage")
                    )
                }
            }

            // Book Content Area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Chapter Title Header
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = currentChapter.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = (fontSizeSp + 6).sp,
                            lineHeight = (fontSizeSp + 12).sp
                        ),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Paragraphs
                itemsIndexed(currentChapter.paragraphs) { paraIndex, paragraphText ->
                    val paraHighlights = highlights.filter {
                        it.sourceType == "EBOOK" && it.sourceId == book.id &&
                                it.chapterIndex == currentChapterIndex && it.paragraphIndex == paraIndex
                    }

                    val paraNotes = marginNotes.filter {
                        it.sourceType == "EBOOK" && it.sourceId == book.id &&
                                it.chapterIndex == currentChapterIndex && it.paragraphIndex == paraIndex
                    }

                    val scriptureMatches = if (autoDetectScriptures) {
                        ScriptureDetector.findScriptureReferences(paragraphText)
                    } else emptyList()

                    ParagraphBlock(
                        paragraphText = paragraphText,
                        textColor = textColor,
                        fontSizeSp = fontSizeSp,
                        highlights = paraHighlights,
                        notes = paraNotes,
                        scriptureMatches = scriptureMatches,
                        onParagraphClick = {
                            activeNoteDialogParagraphIndex = paraIndex
                            activeParagraphText = paragraphText
                        },
                        onScriptureClick = { match ->
                            onLoadScripturePopup(match.bookName, match.chapter, match.startVerse)
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Chapter Bottom Navigation Buttons
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentChapterIndex > 0) {
                            TextButton(
                                onClick = { onSelectChapter(currentChapterIndex - 1) },
                                modifier = Modifier.testTag("prev_chapter_button")
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = null)
                                Text("Previous Chapter", color = textColor)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (currentChapterIndex < chapters.size - 1) {
                            TextButton(
                                onClick = { onSelectChapter(currentChapterIndex + 1) },
                                modifier = Modifier.testTag("next_chapter_button")
                            ) {
                                Text("Next Chapter", color = textColor)
                                Icon(Icons.Default.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }

        // Dialog for margin notes / highlighting
        val paraIdx = activeNoteDialogParagraphIndex
        if (paraIdx != null) {
            HighlightNoteDialog(
                initialPassageSnippet = activeParagraphText,
                initialTitle = "${book.title} - Ch ${currentChapterIndex + 1}, Para ${paraIdx + 1}",
                onDismiss = { activeNoteDialogParagraphIndex = null },
                onSaveHighlight = { colorHex ->
                    onAddHighlight("EBOOK", book.id, currentChapterIndex, paraIdx, activeParagraphText, colorHex)
                },
                onSaveNote = { noteText, tag ->
                    onAddMarginNote("EBOOK", book.id, "${book.title} Ch ${currentChapterIndex + 1}", activeParagraphText, noteText, tag, currentChapterIndex, paraIdx)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParagraphBlock(
    paragraphText: String,
    textColor: Color,
    fontSizeSp: Float,
    highlights: List<HighlightEntity>,
    notes: List<MarginNoteEntity>,
    scriptureMatches: List<ScriptureMatch>,
    onParagraphClick: () -> Unit,
    onScriptureClick: (ScriptureMatch) -> Unit
) {
    val highlightColor = highlights.firstOrNull()?.let {
        try { Color(android.graphics.Color.parseColor(it.colorHex)) } catch (e: Exception) { Color(0xFFFFF59D) }
    }

    val primaryLinkColor = MaterialTheme.colorScheme.primary

    val annotatedParagraph = remember(paragraphText, scriptureMatches, primaryLinkColor) {
        buildAnnotatedString {
            if (scriptureMatches.isEmpty()) {
                append(paragraphText)
            } else {
                var lastIndex = 0
                val sortedMatches = scriptureMatches.sortedBy { it.startOffset }
                sortedMatches.forEachIndexed { idx, match ->
                    if (match.startOffset >= lastIndex && match.startOffset <= paragraphText.length) {
                        append(paragraphText.substring(lastIndex, match.startOffset))
                        val matchEnd = minOf(match.endOffset, paragraphText.length)
                        val matchedSubstring = paragraphText.substring(match.startOffset, matchEnd)

                        pushStringAnnotation(tag = "SCRIPTURE_INDEX", annotation = idx.toString())
                        withStyle(
                            SpanStyle(
                                color = primaryLinkColor,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(matchedSubstring)
                        }
                        pop()
                        lastIndex = matchEnd
                    }
                }
                if (lastIndex < paragraphText.length) {
                    append(paragraphText.substring(lastIndex))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(highlightColor ?: Color.Transparent)
            .padding(8.dp)
    ) {
        // Main Paragraph text with clickable scripture references
        if (scriptureMatches.isNotEmpty()) {
            ClickableText(
                text = annotatedParagraph,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.55f).sp,
                    fontFamily = FontFamily.Serif,
                    color = textColor
                ),
                onClick = { offset ->
                    val annotations = annotatedParagraph.getStringAnnotations(
                        tag = "SCRIPTURE_INDEX",
                        start = offset,
                        end = offset
                    )
                    if (annotations.isNotEmpty()) {
                        val idx = annotations.first().item.toIntOrNull()
                        if (idx != null) {
                            val sortedMatches = scriptureMatches.sortedBy { it.startOffset }
                            val match = sortedMatches.getOrNull(idx)
                            if (match != null) {
                                onScriptureClick(match)
                                return@ClickableText
                            }
                        }
                    }
                    onParagraphClick()
                },
                modifier = Modifier.testTag("hyperlinked_paragraph_text")
            )
        } else {
            Text(
                text = paragraphText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.55f).sp
                ),
                fontFamily = FontFamily.Serif,
                color = textColor,
                modifier = Modifier
                    .clickable { onParagraphClick() }
                    .testTag("paragraph_text")
            )
        }

        // Auto-connected scripture reference chips directly below paragraph
        if (scriptureMatches.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                scriptureMatches.forEach { match ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .clickable { onScriptureClick(match) }
                            .testTag("scripture_chip_${match.formattedReference}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "📖 ${match.formattedReference}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Margin Notes linked to paragraph
        notes.forEach { note ->
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Margin Note [${note.tag}]:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = note.noteText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}
