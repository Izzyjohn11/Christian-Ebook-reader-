package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.database.entities.GroupChatMessageEntity
import com.example.data.database.entities.GroupReadingRoomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupReadingDao {
    @Query("SELECT * FROM group_rooms ORDER BY createdTimestamp DESC")
    fun getAllRoomsFlow(): Flow<List<GroupReadingRoomEntity>>

    @Query("SELECT * FROM group_rooms WHERE roomId = :roomId LIMIT 1")
    fun getRoomFlow(roomId: String): Flow<GroupReadingRoomEntity?>

    @Query("SELECT * FROM group_rooms WHERE inviteCode = :code LIMIT 1")
    suspend fun getRoomByInviteCode(code: String): GroupReadingRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: GroupReadingRoomEntity)

    @Update
    suspend fun updateRoom(room: GroupReadingRoomEntity)

    @Query("SELECT * FROM group_chat_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getRoomMessagesFlow(roomId: String): Flow<List<GroupChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: GroupChatMessageEntity)

    @Query("DELETE FROM group_rooms WHERE roomId IN ('room_grace_pilgrim', 'room_spurgeon_devotion')")
    suspend fun deleteSampleRooms()

    @Query("DELETE FROM group_rooms")
    suspend fun deleteAllRooms()
}
