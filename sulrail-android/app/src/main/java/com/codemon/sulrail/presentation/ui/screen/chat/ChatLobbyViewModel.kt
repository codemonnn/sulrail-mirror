package com.codemon.sulrail.presentation.ui.screen.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatLobbyViewModel @Inject constructor(
     private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatLobbyUiState())
    val uiState: StateFlow<ChatLobbyUiState> = _uiState.asStateFlow()

    init {
        loadChatRooms()
    }

    fun loadChatRooms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            runCatching {
                chatRepository.getChatRoomList("ALL")
            }.onSuccess { response ->
                if (response.success) {
                    val chatItems = response.chatRooms.map { it.toChatItem() }
                    val total = response.chatRooms.sumOf { it.unreadCount }.coerceAtMost(99)

                    _uiState.value = _uiState.value.copy(
                        chatList = chatItems,
                        totalUnreadCount = total,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(errorMessage = "서버 오류", isLoading = false)
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(errorMessage = it.message, isLoading = false)
            }
        }
    }

    fun setUnreadCount(roomId: Long, count: Int) {
        val cur = _uiState.value
        val newList = cur.chatList.map {
            if (it.id == roomId) it.copy(unreadCount = count) else it
        }
        val newTotal = newList.sumOf { it.unreadCount }.coerceAtMost(99)
        _uiState.value = cur.copy(chatList = newList, totalUnreadCount = newTotal)
    }

    fun selectFilter(filter: ChatFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    /**
     * 안 읽은 메시지 전체 갯수
     */
    fun loadUnreadCount() {
        viewModelScope.launch {
            runCatching { chatRepository.getChatRoomList("ALL") }
                .onSuccess { res ->
                    if (res.success) {
                        val total = res.chatRooms.sumOf { it.unreadCount }
                        _uiState.value = _uiState.value.copy(totalUnreadCount = total)

                        Log.d("ChatLobbyViewModel", "총 안읽은 메시지: $total")

                    }
                }
                .onFailure {
                    Log.e("ChatLobbyViewModel", "총 안읽음 로드 실패", it)
                }
        }
    }

    /**
     * 안 읽은 메시지 감산
     */
    fun applyUnreadDelta(roomId: Long, delta: Int) {
        val cur = _uiState.value
        val newList = cur.chatList.map { r ->
            if (r.id == roomId) r.copy(unreadCount = (r.unreadCount + delta).coerceAtLeast(0))
            else r
        }
        val newTotal = newList.sumOf { it.unreadCount }.coerceAtMost(99)
        _uiState.value = cur.copy(chatList = newList, totalUnreadCount = newTotal)
    }
}