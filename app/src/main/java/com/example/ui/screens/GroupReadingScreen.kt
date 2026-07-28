package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.GroupChatMessageEntity
import com.example.data.database.entities.GroupReadingRoomEntity
import com.example.data.database.entities.UserEntity
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GroupReadingScreen(
    currentUser: UserEntity?,
    allRooms: List<GroupReadingRoomEntity>,
    activeRoom: GroupReadingRoomEntity?,
    chatMessages: List<GroupChatMessageEntity>,
    books: List<BookEntity>,
    chatInputText: String,
    sharedQuote: String?,
    joinCodeInput: String,
    newRoomTitle: String,
    newRoomDesc: String,
    newRoomBookId: String,
    isHostReadingAloud: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onChatInputChanged: (String) -> Unit,
    onJoinCodeChanged: (String) -> Unit,
    onNewRoomTitleChanged: (String) -> Unit,
    onNewRoomDescChanged: (String) -> Unit,
    onNewRoomBookSelected: (String, String) -> Unit,
    onEnterRoom: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onSendChatMessage: () -> Unit,
    onCreateRoom: () -> Unit,
    onJoinRoomByCode: () -> Unit,
    onSyncHostChapterPosition: (Int) -> Unit,
    onToggleHostReadingAloud: () -> Unit,
    onClearSharedQuote: () -> Unit,
    onClearMessages: () -> Unit,
    onOpenBookReader: (String, Int) -> Unit
) {
    var showCreateRoomDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("group_reading_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        if (activeRoom != null) {
            // Live Group Room View
            ActiveRoomView(
                room = activeRoom,
                currentUser = currentUser,
                chatMessages = chatMessages,
                chatInputText = chatInputText,
                sharedQuote = sharedQuote,
                isHostReadingAloud = isHostReadingAloud,
                onChatInputChanged = onChatInputChanged,
                onSendChatMessage = onSendChatMessage,
                onLeaveRoom = onLeaveRoom,
                onSyncHostChapterPosition = onSyncHostChapterPosition,
                onToggleHostReadingAloud = onToggleHostReadingAloud,
                onClearSharedQuote = onClearSharedQuote,
                onOpenBookReader = onOpenBookReader
            )
        } else {
            // Group Rooms Hub View
            GroupHubView(
                currentUser = currentUser,
                allRooms = allRooms,
                joinCodeInput = joinCodeInput,
                errorMessage = errorMessage,
                successMessage = successMessage,
                onJoinCodeChanged = onJoinCodeChanged,
                onJoinRoomByCode = onJoinRoomByCode,
                onEnterRoom = onEnterRoom,
                onOpenCreateRoomDialog = { showCreateRoomDialog = true },
                onClearMessages = onClearMessages
            )
        }

        // Create Room Dialog
        if (showCreateRoomDialog) {
            CreateRoomDialog(
                title = newRoomTitle,
                desc = newRoomDesc,
                books = books,
                selectedBookId = newRoomBookId,
                onTitleChange = onNewRoomTitleChanged,
                onDescChange = onNewRoomDescChanged,
                onBookSelect = onNewRoomBookSelected,
                onDismiss = { showCreateRoomDialog = false },
                onCreate = {
                    onCreateRoom()
                    showCreateRoomDialog = false
                }
            )
        }
    }
}

@Composable
private fun GroupHubView(
    currentUser: UserEntity?,
    allRooms: List<GroupReadingRoomEntity>,
    joinCodeInput: String,
    errorMessage: String?,
    successMessage: String?,
    onJoinCodeChanged: (String) -> Unit,
    onJoinRoomByCode: () -> Unit,
    onEnterRoom: (String) -> Unit,
    onOpenCreateRoomDialog: () -> Unit,
    onClearMessages: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BurgundyPrimary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Online Private Group Reading",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Host live reading sessions & chat together with fellow believers",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onOpenCreateRoomDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("host_new_room_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BurgundyPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Host a New Private Group Room",
                            fontWeight = FontWeight.Bold,
                            color = BurgundyPrimary
                        )
                    }
                }
            }
        }

        // Join Room by Code Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Join Room with Invite Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = joinCodeInput,
                            onValueChange = onJoinCodeChanged,
                            placeholder = { Text("e.g. GR-8821") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("join_code_input")
                        )

                        Button(
                            onClick = onJoinRoomByCode,
                            enabled = joinCodeInput.isNotBlank(),
                            modifier = Modifier.testTag("join_room_button")
                        ) {
                            Text("Join Room")
                        }
                    }
                }
            }
        }

        // Section Title: Active Group Reading Rooms
        item {
            Text(
                text = "Active Group Reading Sessions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Rooms List
        if (allRooms.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_group_rooms_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Active Group Reading Sessions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Host a new private group room or enter an invite code above to read together with fellow believers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(allRooms) { room ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEnterRoom(room.roomId) }
                        .testTag("room_item_${room.roomId}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ForestGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ForestGreen)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LIVE SESSION",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Code: ${room.inviteCode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${room.bookTitle} • Chapter ${room.currentChapterIndex + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = room.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Host: ${room.hostUserName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            TextButton(onClick = { onEnterRoom(room.roomId) }) {
                                Text("Enter Room Chat")
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveRoomView(
    room: GroupReadingRoomEntity,
    currentUser: UserEntity?,
    chatMessages: List<GroupChatMessageEntity>,
    chatInputText: String,
    sharedQuote: String?,
    isHostReadingAloud: Boolean,
    onChatInputChanged: (String) -> Unit,
    onSendChatMessage: () -> Unit,
    onLeaveRoom: () -> Unit,
    onSyncHostChapterPosition: (Int) -> Unit,
    onToggleHostReadingAloud: () -> Unit,
    onClearSharedQuote: () -> Unit,
    onOpenBookReader: (String, Int) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Chat, 1: Passage View

    Column(modifier = Modifier.fillMaxSize()) {
        // Room Header Bar
        Surface(
            color = BurgundyPrimary,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onLeaveRoom,
                        modifier = Modifier.testTag("leave_room_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Leave Room", tint = Color.White)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${room.bookTitle} • Code: ${room.inviteCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent
                        )
                    }

                    // Open Book in Reader Button
                    IconButton(
                        onClick = { onOpenBookReader(room.bookId, room.currentChapterIndex) },
                        modifier = Modifier.testTag("open_book_in_reader_button")
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = "Open Book", tint = Color.White)
                    }
                }

                // Voice Reading / Host Sync Control Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onToggleHostReadingAloud,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isHostReadingAloud) GoldAccent else Color.Transparent,
                            contentColor = if (isHostReadingAloud) BurgundyPrimary else Color.White
                        ),
                        modifier = Modifier.testTag("toggle_voice_reading_button")
                    ) {
                        Icon(
                            imageVector = if (isHostReadingAloud) Icons.Default.Headphones else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHostReadingAloud) "Live Audio Active" else "Start Live Voice",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    if (currentUser?.id == room.hostUserId) {
                        Button(
                            onClick = { onSyncHostChapterPosition(room.currentChapterIndex + 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            modifier = Modifier.testTag("sync_next_chapter_button")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, tint = BurgundyPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Advance Chapter", style = MaterialTheme.typography.labelSmall, color = BurgundyPrimary)
                        }
                    }
                }
            }
        }

        // Navigation Tab Bar (Live Chat vs Room Passages)
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Live Chat (${chatMessages.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_live_chat")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Current Chapter ${room.currentChapterIndex + 1}", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_passage_view")
            )
        }

        if (activeTab == 0) {
            // Live Chat Messages Column
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatMessages) { msg ->
                    ChatMessageItem(msg = msg, currentUserId = currentUser?.id)
                }
            }

            // Quoted Passage Attachment Indicator
            if (sharedQuote != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FormatQuote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sharing: \"$sharedQuote\"",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClearSharedQuote) {
                            Icon(Icons.Default.Close, contentDescription = "Remove quote")
                        }
                    }
                }
            }

            // Chat Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = onChatInputChanged,
                        placeholder = { Text("Share thoughts or reflection...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("group_chat_input")
                    )

                    IconButton(
                        onClick = onSendChatMessage,
                        enabled = chatInputText.isNotBlank() || sharedQuote != null,
                        modifier = Modifier.testTag("send_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            // Passage View Tab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = room.bookTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Chapter ${room.currentChapterIndex + 1}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Host ${room.hostUserName} is leading this live chapter session. Tap 'Open Book' in the header to read along in full interactive eBook mode or share highlights directly into live chat!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onOpenBookReader(room.bookId, room.currentChapterIndex) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Chapter ${room.currentChapterIndex + 1} in eBook Reader")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageItem(msg: GroupChatMessageEntity, currentUserId: String?) {
    val isMe = msg.senderUserId == currentUserId

    if (msg.isSystemAnnouncement) {
        Surface(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = msg.messageText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(8.dp)
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isMe) "You" else msg.senderName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (msg.senderIsVerified) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Verified Member",
                    tint = ForestGreen,
                    modifier = Modifier.size(12.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(msg.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isMe)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                if (msg.quotedPassage != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = "\"${msg.quotedPassage}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isMe) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }

                Text(
                    text = msg.messageText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRoomDialog(
    title: String,
    desc: String,
    books: List<BookEntity>,
    selectedBookId: String,
    onTitleChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    onBookSelect: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onCreate: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedBookTitle by remember { mutableStateOf(books.firstOrNull()?.title ?: "The Pilgrim's Progress") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Host Private Group Reading Room", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Room Title") },
                    placeholder = { Text("e.g. Grace Fellowship Group") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_room_title_input")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = onDescChange,
                    label = { Text("Description / Study Goal") },
                    placeholder = { Text("Weekly reading and chat discussion") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Book Selector Dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedBookTitle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Book to Read") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        books.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b.title) },
                                onClick = {
                                    selectedBookTitle = b.title
                                    onBookSelect(b.id, b.title)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCreate,
                modifier = Modifier.testTag("submit_create_room_button")
            ) {
                Text("Create Room & Get Code")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
