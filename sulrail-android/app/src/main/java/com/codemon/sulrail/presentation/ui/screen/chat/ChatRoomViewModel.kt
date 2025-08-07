package com.codemon.sulrail.presentation.ui.screen.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.remote.dto.chat.ChatMessageDto
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomResponse
import com.codemon.sulrail.data.remote.websocket.StompManager
import com.codemon.sulrail.domain.repository.ChatRepository
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.ChatParticipant
import com.codemon.sulrail.presentation.ui.screen.chat.toChatMessage
import com.codemon.sulrail.presentation.ui.screen.chat.toChatParticipant
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _chatRoomId: Long = checkNotNull(
        savedStateHandle.get<Long>("chatRoomId")
    )

    val chatRoomId: Long
        get() = _chatRoomId

    private val _uiState = MutableStateFlow(ChatRoomUiState())
    val uiState: StateFlow<ChatRoomUiState> = _uiState

    val currentUserId = 1L // 임시 하드코딩

    val fakeMessages = listOf(
        ChatMessage(1, "안녕하세요", LocalDateTime.parse("2025-07-21T09:00:00"), 1, "CHAT"),
        ChatMessage(2, "두둥근님", LocalDateTime.parse("2025-07-21T09:01:00"), 1, "CHAT"),
        ChatMessage(3, "네 안녕하세요", LocalDateTime.parse("2025-07-21T09:02:00"), 2, "CHAT"),
        ChatMessage(4, "내일 보실까요?", LocalDateTime.parse("2025-07-21T09:03:00"), 1, "CHAT"),
        ChatMessage(5, null, LocalDateTime.parse("2025-07-21T09:03:00"), 3, "JOIN"),
        ChatMessage(6, "언제 오세요?", LocalDateTime.parse("2025-07-22T09:00:00"), 1, "CHAT"),
        ChatMessage(7, "기다리고 있어요!", LocalDateTime.parse("2025-07-22T09:00:30"), 1, "CHAT"),
        ChatMessage(8, null, LocalDateTime.parse("2025-07-22T09:05:00"), 3, "LEAVE"),
        ChatMessage(9, "죄송합니다 금방 가겠습니다", LocalDateTime.parse("2025-07-22T09:06:00"), 2, "CHAT"),
        ChatMessage(10, "카페 앞에서 기다릴게요!", LocalDateTime.parse("2025-07-22T09:07:00"), 1, "CHAT"),
    )

    init {
        Log.d("ChatRoomViewModel", "chatRoomId: $chatRoomId")
        loadChatRoom(chatRoomId)
    }

    fun loadChatRoom(chatRoomId: Long, lastMessageId: Long? = null, size: Int? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val response: ChatRoomResponse = chatRepository.getChatMessages(
                    chatRoomId = chatRoomId,
                    lastMessageId = lastMessageId,
                    size = size
                )

                if (response.success) {
                    val messages = response.messages.map { it.toChatMessage() }
                    val participants = response.participants
                        ?.associateBy { it.id }
                        ?.mapValues { it.value.toChatParticipant() }
                        ?: emptyMap()

                    Log.d("ChatRoomViewModel", "불러온 메시지 수: ${messages.size}")

                    _uiState.update {
                        it.copy(
                            messages = messages,
                            participants = participants,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("ChatRoomViewModel", "채팅방 로딩 실패: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun addSocketMessage(socketMessage: StompManager.ChatSocketResponse) {
        val message = ChatMessage(
            id = System.currentTimeMillis(),
            content = socketMessage.content,
            sentAt = LocalDateTime.parse(socketMessage.sentAt),
            senderId = socketMessage.senderId,
            messageType = socketMessage.type
        )

        _uiState.update {
            it.copy(messages = it.messages + message)
        }
    }

}
