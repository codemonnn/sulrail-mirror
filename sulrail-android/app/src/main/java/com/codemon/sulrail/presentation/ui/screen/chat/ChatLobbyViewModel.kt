package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListDto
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

        // websocket
//        loadChatRooms()
        loadSampleData() // 임시로 샘플 데이터 로드
    }

    fun loadChatRooms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            runCatching {
                chatRepository.getChatRoomList("ALL")
            }.onSuccess { response ->
                if (response.success) {
                    val chatItems = response.chatRooms.map { it.toChatItem() }  // mapper 필요
                    _uiState.value = _uiState.value.copy(chatList = chatItems, isLoading = false)
                } else {
                    _uiState.value = _uiState.value.copy(errorMessage = "서버 오류", isLoading = false)
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(errorMessage = it.message, isLoading = false)
            }
        }
    }

    private fun loadSampleData() {
        val sampleList = listOf(
            ChatRoomListDto(
                id = 1,
                title = "7.24~7.26 부산·경주 여행",
                unreadCount = 2,
                type = "MATE",
                isHost = true,
                isMuted = false,
                lastMessageContent = "저녁 메뉴 뭐로 할까요?",
                lastMessageTime = "2025-08-01T14:30:00",
                participantSize = 5,
                images = listOf("icon_default", "icon_red", "icon_blue", "icon_green", "icon_yellow")
            ),
            ChatRoomListDto(
                id = 2,
                title = "호랑이",
                unreadCount = 1,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "동행 구하신다고 하셨죠?",
                lastMessageTime = "2025-08-02T09:10:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 3,
                title = "7.30~8.1 속초 캠핑가서 불멍하고 한 잔 때리고 구미 돌아오기",
                unreadCount = 0,
                type = "MATE",
                isHost = true,
                isMuted = false,
                lastMessageContent = "장비는 제가 챙길게요!",
                lastMessageTime = "2025-08-03T22:45:00",
                participantSize = 2,
                images = listOf("icon_default", "icon_red")
            ),
            ChatRoomListDto(
                id = 4,
                title = "고양이",
                unreadCount = 3,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "어디서 만날까요?",
                lastMessageTime = "2025-07-31T19:00:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 5,
                title = "여행조아",
                unreadCount = 0,
                type = "APPLY",
                isHost = true,
                isMuted = false,
                lastMessageContent = "사진 너무 예쁘네요! 언제 이런 사진을 찍으셨대요 너무 좋은데요",
                lastMessageTime = "2025-08-01T12:20:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 6,
                title = "8.6~8.12 경주 투어",
                unreadCount = 0,
                type = "MATE",
                isHost = false,
                isMuted = false,
                lastMessageContent = "캘리포니아 비치!",
                lastMessageTime = "2025-08-04T15:15:00",
                participantSize = 3,
                images = listOf("icon_default", "icon_red", "icon_blue")
            ),
            ChatRoomListDto(
                id = 7,
                title = "민수",
                unreadCount = 0,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "확정되면 알려주세요~",
                lastMessageTime = "2025-07-30T17:50:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 8,
                title = "카페탐방",
                unreadCount = 4,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "성수 근처 괜찮은 데 많아요!",
                lastMessageTime = "2025-08-02T08:05:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 9,
                title = "주말 등산모임",
                unreadCount = 0,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "이번 주는 북한산 어때요?",
                lastMessageTime = "2025-08-03T10:00:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
            ChatRoomListDto(
                id = 10,
                title = "은하수",
                unreadCount = 1,
                type = "APPLY",
                isHost = false,
                isMuted = false,
                lastMessageContent = "오늘도 좋은 하루 보내세요!",
                lastMessageTime = "2025-07-29T21:25:00",
                participantSize = 1,
                images = listOf("icon_default")
            ),
        )

        // ChatRoomDto → ChatItem 으로 매핑
        val chatItems = sampleList.map { it.toChatItem() }

        _uiState.value = _uiState.value.copy(chatList = chatItems)
    }

    fun selectFilter(filter: ChatFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }
}
