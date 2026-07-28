package com.example.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_rooms")
data class GroupReadingRoomEntity(
    @PrimaryKey val roomId: String,
    val inviteCode: String,
    val title: String,
    val description: String,
    val bookId: String,
    val bookTitle: String,
    val hostUserId: String,
    val hostUserName: String,
    val currentChapterIndex: Int,
    val createdTimestamp: Long,
    val isLive: Boolean
)

@Entity(tableName = "group_chat_messages")
data class GroupChatMessageEntity(
    @PrimaryKey val messageId: String,
    val roomId: String,
    val senderUserId: String,
    val senderName: String,
    val senderIsVerified: Boolean,
    val messageText: String,
    val quotedPassage: String?,
    val timestamp: Long,
    val isSystemAnnouncement: Boolean
)
