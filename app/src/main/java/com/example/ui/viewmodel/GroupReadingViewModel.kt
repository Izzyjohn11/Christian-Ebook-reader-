package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.entities.GroupChatMessageEntity
import com.example.data.database.entities.GroupReadingRoomEntity
import com.example.data.database.entities.UserEntity
import com.example.data.repository.GroupReadingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GroupReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GroupReadingRepository(application)

    val allRooms: StateFlow<List<GroupReadingRoomEntity>> = repository.allRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoom: StateFlow<GroupReadingRoomEntity?> = _activeRoomId
        .flatMapLatest { id ->
            if (id != null) repository.getRoomFlow(id) else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomMessages: StateFlow<List<GroupChatMessageEntity>> = _activeRoomId
        .flatMapLatest { id ->
            if (id != null) repository.getRoomMessagesFlow(id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatInputText = MutableStateFlow("")
    val sharedPassageQuote = MutableStateFlow<String?>(null)

    val newRoomTitle = MutableStateFlow("")
    val newRoomDesc = MutableStateFlow("")
    val newRoomBookId = MutableStateFlow("")
    val newRoomBookTitle = MutableStateFlow("")

    val joinCodeInput = MutableStateFlow("")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isHostReadingAloud = MutableStateFlow(false)
    val isHostReadingAloud: StateFlow<Boolean> = _isHostReadingAloud.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedSampleRoomsIfNeeded()
        }
    }

    fun enterRoom(roomId: String) {
        _activeRoomId.value = roomId
    }

    fun leaveRoom() {
        _activeRoomId.value = null
        sharedPassageQuote.value = null
        chatInputText.value = ""
    }

    fun sendChatMessage(currentUser: UserEntity?) {
        val roomId = activeRoomId.value ?: return
        val text = chatInputText.value
        val quote = sharedPassageQuote.value

        val senderId = currentUser?.id ?: "guest_user"
        val senderName = currentUser?.displayName ?: "Guest Listener"
        val senderIsVerified = currentUser?.isEmailVerified ?: false

        viewModelScope.launch {
            repository.sendChatMessage(
                roomId = roomId,
                senderUserId = senderId,
                senderName = senderName,
                senderIsVerified = senderIsVerified,
                messageText = text,
                quotedPassage = quote
            )
            chatInputText.value = ""
            sharedPassageQuote.value = null
        }
    }

    fun sharePassageToChat(quote: String) {
        sharedPassageQuote.value = quote
    }

    fun clearSharedPassageQuote() {
        sharedPassageQuote.value = null
    }

    fun createRoom(currentUser: UserEntity?) {
        val title = newRoomTitle.value
        val desc = newRoomDesc.value
        val bookId = newRoomBookId.value.ifBlank { "custom_ebook" }
        val bookTitle = newRoomBookTitle.value.ifBlank { "Group Reading eBook" }

        val hostId = currentUser?.id ?: "usr_guest"
        val hostName = currentUser?.displayName ?: "Host Member"

        viewModelScope.launch {
            val room = repository.createRoom(
                title = title,
                description = desc,
                bookId = bookId,
                bookTitle = bookTitle,
                hostUserId = hostId,
                hostUserName = hostName
            )
            _successMessage.value = "Group reading room created! Invite Code: ${room.inviteCode}"
            _activeRoomId.value = room.roomId
            newRoomTitle.value = ""
            newRoomDesc.value = ""
        }
    }

    fun joinRoomByCode() {
        val code = joinCodeInput.value
        if (code.isBlank()) return

        viewModelScope.launch {
            val room = repository.joinRoomByCode(code)
            if (room != null) {
                _activeRoomId.value = room.roomId
                _successMessage.value = "Joined ${room.title}!"
                joinCodeInput.value = ""
            } else {
                _errorMessage.value = "No active room found with code '$code'."
            }
        }
    }

    fun syncHostChapterPosition(newChapterIndex: Int) {
        val room = activeRoom.value ?: return
        viewModelScope.launch {
            repository.syncHostChapterPosition(room, newChapterIndex)
            _successMessage.value = "Synchronized all members to Chapter ${newChapterIndex + 1}"
        }
    }

    fun toggleHostReadingAloud() {
        _isHostReadingAloud.value = !_isHostReadingAloud.value
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
