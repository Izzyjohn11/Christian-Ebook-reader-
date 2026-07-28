package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleBookInfo
import com.example.data.bible.BibleCatalog
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptureSelectionModal(
    currentBook: String,
    currentChapter: Int,
    onDismiss: () -> Unit,
    onScriptureSelected: (bookName: String, chapter: Int, verse: Int?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Navigator State: 0 = Book, 1 = Chapter, 2 = Verse
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTestament by remember { mutableStateOf("ALL") } // ALL, OT, NT
    var bookSearchQuery by remember { mutableStateOf("") }
    var quickInputText by remember { mutableStateOf("") }

    var selectedBookInfo by remember {
        mutableStateOf(BibleCatalog.getBookInfo(currentBook) ?: BibleCatalog.books.first())
    }
    var chosenChapter by remember { mutableIntStateOf(currentChapter) }

    // Popular Quick Shortcuts
    val popularPassages = remember {
        listOf(
            Triple("John", 3, 16),
            Triple("Psalms", 23, 1),
            Triple("Romans", 8, 28),
            Triple("Genesis", 1, 1),
            Triple("Matthew", 5, 3),
            Triple("1 Corinthians", 13, 4),
            Triple("Psalms", 91, 1),
            Triple("Psalms", 119, 105),
            Triple("Philippians", 4, 13),
            Triple("Proverbs", 3, 5)
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("scripture_selection_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CompassCalibration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "FAST SCRIPTURE NAVIGATOR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Find Any Bible Passage instantly",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_scripture_modal")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close navigator")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Direct Reference Input Box ("John 3:16", "Ps 23", "Rom 8")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quickInputText,
                    onValueChange = { quickInputText = it },
                    placeholder = { Text("Type passage e.g. John 3:16, Ps 23, Rom 8") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_scripture_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val parsed = parseScriptureInput(quickInputText)
                        if (parsed != null) {
                            onScriptureSelected(parsed.first, parsed.second, parsed.third)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurgundyPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("go_scripture_button")
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("JUMP", fontWeight = FontWeight.Bold)
                }
            }

            // Quick Popular Shortcuts
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "POPULAR PASSAGES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline
            )
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(popularPassages) { (b, c, v) ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .clickable {
                                onScriptureSelected(b, c, v)
                                onDismiss()
                            }
                            .testTag("popular_shortcut_${b}_$c")
                    ) {
                        Text(
                            text = "$b $c:$v",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Navigation Tabs: [1. Select Book] -> [2. Select Chapter] -> [3. Select Verse]
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "1. Book (${selectedBookInfo.shortName})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("tab_select_book")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "2. Chapter ($chosenChapter)",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("tab_select_chapter")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            text = "3. Verse",
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("tab_select_verse")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tab 0: BOOK SELECTOR
            if (selectedTab == 0) {
                Column(modifier = Modifier.weight(1f)) {
                    // Testament Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTestament == "ALL",
                            onClick = { selectedTestament = "ALL" },
                            label = { Text("All 66 Books") },
                            modifier = Modifier.testTag("modal_testament_all")
                        )
                        FilterChip(
                            selected = selectedTestament == "OT",
                            onClick = { selectedTestament = "OT" },
                            label = { Text("Old Testament (39)") },
                            modifier = Modifier.testTag("modal_testament_ot")
                        )
                        FilterChip(
                            selected = selectedTestament == "NT",
                            onClick = { selectedTestament = "NT" },
                            label = { Text("New Testament (27)") },
                            modifier = Modifier.testTag("modal_testament_nt")
                        )
                    }

                    // Search Book
                    OutlinedTextField(
                        value = bookSearchQuery,
                        onValueChange = { bookSearchQuery = it },
                        placeholder = { Text("Filter books e.g. Gen, Matt, Ps...") },
                        leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("filter_book_search")
                    )

                    val filteredBooks = remember(selectedTestament, bookSearchQuery) {
                        val testamentList = when (selectedTestament) {
                            "OT" -> BibleCatalog.otBooks
                            "NT" -> BibleCatalog.ntBooks
                            else -> BibleCatalog.books
                        }
                        if (bookSearchQuery.isBlank()) {
                            testamentList
                        } else {
                            testamentList.filter {
                                it.name.contains(bookSearchQuery, ignoreCase = true) ||
                                        it.shortName.contains(bookSearchQuery, ignoreCase = true)
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(filteredBooks, key = { it.name }) { bookInfo ->
                            val isSelected = bookInfo.name == selectedBookInfo.name
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) BurgundyPrimary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedBookInfo = bookInfo
                                        chosenChapter = 1
                                        selectedTab = 1 // Auto advance to Chapter selector!
                                    }
                                    .testTag("book_card_${bookInfo.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) GoldAccent else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = bookInfo.shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) BurgundyPrimary else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = bookInfo.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Serif,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${bookInfo.chapterCount} Chapters • ${bookInfo.testament}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 11.sp,
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 1: CHAPTER SELECTOR
            if (selectedTab == 1) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedBookInfo.name} (${selectedBookInfo.chapterCount} Chapters)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = {
                                onScriptureSelected(selectedBookInfo.name, chosenChapter, null)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BurgundyPrimary)
                        ) {
                            Text("Open Chap $chosenChapter", color = Color.White)
                        }
                    }

                    val chaptersList = (1..selectedBookInfo.chapterCount).toList()
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(chaptersList) { chapNum ->
                            val isChosen = chapNum == chosenChapter
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isChosen) BurgundyPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = if (isChosen) 2.dp else 0.dp,
                                        color = if (isChosen) GoldAccent else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        chosenChapter = chapNum
                                        selectedTab = 2 // Advance to verse selector!
                                    }
                                    .testTag("chapter_grid_item_$chapNum"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$chapNum",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Tab 2: VERSE SELECTOR
            if (selectedTab == 2) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Select Verse in ${selectedBookInfo.name} $chosenChapter:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Standard verse grid 1..50
                    val versesList = (1..50).toList()
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(versesList) { vNum ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable {
                                        onScriptureSelected(selectedBookInfo.name, chosenChapter, vNum)
                                        onDismiss()
                                    }
                                    .testTag("verse_grid_item_$vNum"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "v$vNum",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onScriptureSelected(selectedBookInfo.name, chosenChapter, null)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BurgundyPrimary)
                    ) {
                        Text("Open Full Chapter $chosenChapter without Verse focus", color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * Parses free-form user string input such as "John 3:16", "Jn 3", "Ps 23", "Rom 8:28", "Gen 1:1"
 */
private fun parseScriptureInput(input: String): Triple<String, Int, Int?>? {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return null

    // Extract book name and reference numbers
    val lastSpaceIdx = trimmed.lastIndexOfAny(charArrayOf(' ', ':'))
    if (lastSpaceIdx <= 0) {
        // Maybe user typed book name only
        val bMatch = BibleCatalog.books.firstOrNull { it.name.equals(trimmed, ignoreCase = true) || it.shortName.equals(trimmed, ignoreCase = true) }
        if (bMatch != null) {
            return Triple(bMatch.name, 1, null)
        }
        return null
    }

    // Attempt regex match for book chapter:verse or book chapter
    val regex = Regex("^(.*?)\\s+(\\d+)(?:[:.](\\d+))?$")
    val match = regex.find(trimmed) ?: return null

    val bookPart = match.groupValues[1].trim()
    val chapterPart = match.groupValues[2].toIntOrNull() ?: 1
    val versePart = match.groupValues[3].toIntOrNull()

    val matchedBook = BibleCatalog.books.firstOrNull {
        it.name.equals(bookPart, ignoreCase = true) ||
                it.shortName.equals(bookPart, ignoreCase = true) ||
                it.name.startsWith(bookPart, ignoreCase = true)
    } ?: BibleCatalog.books.firstOrNull {
        it.name.lowercase().contains(bookPart.lowercase())
    } ?: return null

    val safeChapter = chapterPart.coerceIn(1, matchedBook.chapterCount)

    return Triple(matchedBook.name, safeChapter, versePart)
}
