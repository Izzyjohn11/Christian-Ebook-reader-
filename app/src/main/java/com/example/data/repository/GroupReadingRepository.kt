package com.example.data.repository

import android.content.Context
import com.example.data.database.AppDatabase
import com.example.data.database.entities.GroupChatMessageEntity
import com.example.data.database.entities.GroupReadingRoomEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GroupReadingRepository(context: Context) {

    private val groupDao = AppDatabase.getDatabase(context).groupReadingDao()

    val allRoomsFlow: Flow<List<GroupReadingRoomEntity>> = groupDao.getAllRoomsFlow()

    fun getRoomFlow(roomId: String): Flow<GroupReadingRoomEntity?> = groupDao.getRoomFlow(roomId)

    fun getRoomMessagesFlow(roomId: String): Flow<List<GroupChatMessageEntity>> =
        groupDao.getRoomMessagesFlow(roomId)

    suspend fun seedSampleRoomsIfNeeded() {
        groupDao.deleteSampleRooms()
    }

    suspend fun createRoom(
        title: String,
        description: String,
        bookId: String,
        bookTitle: String,
        hostUserId: String,
        hostUserName: String
    ): GroupReadingRoomEntity {
        val randomNum = (1000..9999).random()
        val inviteCode = "GR-$randomNum"
        val roomId = "room_" + UUID.randomUUID().toString().take(8)

        val newRoom = GroupReadingRoomEntity(
            roomId = roomId,
            inviteCode = inviteCode,
            title = title.ifBlank { "$bookTitle Reading Room" },
            description = description.ifBlank { "Live group reading room for $bookTitle." },
            bookId = bookId,
            bookTitle = bookTitle,
            hostUserId = hostUserId,
            hostUserName = hostUserName,
            currentChapterIndex = 0,
            createdTimestamp = System.currentTimeMillis(),
            isLive = true
        )

        groupDao.insertRoom(newRoom)

        val announcement = GroupChatMessageEntity(
            messageId = "msg_" + UUID.randomUUID().toString().take(8),
            roomId = roomId,
            senderUserId = "usr_system",
            senderName = "System",
            senderIsVerified = true,
            messageText = "Live reading room created by $hostUserName. Share invite code [$inviteCode] with friends to join!",
            quotedPassage = null,
            timestamp = System.currentTimeMillis(),
            isSystemAnnouncement = true
        )
        groupDao.insertChatMessage(announcement)

        return newRoom
    }

    suspend fun joinRoomByCode(code: String): GroupReadingRoomEntity? {
        val cleanCode = code.trim().uppercase()
        return groupDao.getRoomByInviteCode(cleanCode)
    }

    suspend fun sendChatMessage(
        roomId: String,
        senderUserId: String,
        senderName: String,
        senderIsVerified: Boolean,
        messageText: String,
        quotedPassage: String? = null
    ) {
        if (messageText.isBlank() && quotedPassage.isNullOrBlank()) return

        val msg = GroupChatMessageEntity(
            messageId = "msg_" + UUID.randomUUID().toString().take(8),
            roomId = roomId,
            senderUserId = senderUserId,
            senderName = senderName,
            senderIsVerified = senderIsVerified,
            messageText = messageText.trim(),
            quotedPassage = quotedPassage,
            timestamp = System.currentTimeMillis(),
            isSystemAnnouncement = false
        )
        groupDao.insertChatMessage(msg)
    }

    suspend fun syncHostChapterPosition(room: GroupReadingRoomEntity, newChapterIndex: Int) {
        val updatedRoom = room.copy(currentChapterIndex = newChapterIndex)
        groupDao.updateRoom(updatedRoom)

        val announcement = GroupChatMessageEntity(
            messageId = "msg_" + UUID.randomUUID().toString().take(8),
            roomId = room.roomId,
            senderUserId = "usr_system",
            senderName = "System",
            senderIsVerified = true,
            messageText = "Host ${room.hostUserName} updated group reading position to Chapter ${newChapterIndex + 1}.",
            quotedPassage = null,
            timestamp = System.currentTimeMillis(),
            isSystemAnnouncement = true
        )
        groupDao.insertChatMessage(announcement)
    }
}
