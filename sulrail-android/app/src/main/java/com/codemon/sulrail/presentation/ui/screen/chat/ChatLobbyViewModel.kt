package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.lifecycle.ViewModel
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ChatLobbyViewModel @Inject constructor(
    // 실제 서버 연결 시 repository 추가
    // private val repository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatLobbyUiState())
    val uiState: StateFlow<ChatLobbyUiState> = _uiState.asStateFlow()

    init {
        loadSampleData() // 임시로 샘플 데이터 로드
    }

    private fun loadSampleData() {
        val sampleList = listOf(
            ChatRoomDto(1, "7.24~7.26 부산·경주 여행", 2, "저녁 메뉴 뭐로 할까요?", "2025-08-01T14:30:00", true, "MATE"),
            ChatRoomDto(2, "호랑이", 1, "동행 구하신다고 하셨죠?", "2025-08-02T09:10:00", false, "APPLY"),
            ChatRoomDto(3, "7.30~8.1 속초 캠핑가서 불멍하고 한 잔 때리고 구미 돌아오기", 0, "장비는 제가 챙길게요!", "2025-08-03T22:45:00", true, "MATE"),
            ChatRoomDto(4, "고양이", 3, "어디서 만날까요?", "2025-07-31T19:00:00", false, "APPLY"),
            ChatRoomDto(5, "여행조아", 0, "사진 너무 예쁘네요! 언제 이런 사진을 찍으셨대요 너무 좋은데요", "2025-08-01T12:20:00", false, "APPLY"),
            ChatRoomDto(6, "8.6~8.12 경주 투어", 0, "캘리포니아 비치!", "2025-08-04T15:15:00", false, "MATE"),
            ChatRoomDto(7, "민수", 0, "확정되면 알려주세요~", "2025-07-30T17:50:00", false, "APPLY"),
            ChatRoomDto(8, "카페탐방", 4, "성수 근처 괜찮은 데 많아요!", "2025-08-02T08:05:00", false, "APPLY"),
            ChatRoomDto(9, "주말 등산모임", 0, "이번 주는 북한산 어때요?", "2025-08-03T10:00:00", false, "APPLY"),
            ChatRoomDto(10, "은하수", 1, "오늘도 좋은 하루 보내세요!", "2025-07-29T21:25:00", false, "APPLY")
        )

        // ChatRoomDto → ChatItem 으로 매핑
        val chatItems = sampleList.map { it.toChatItem() }

        _uiState.value = _uiState.value.copy(chatList = chatItems)
    }

    fun selectFilter(filter: ChatFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }
}
