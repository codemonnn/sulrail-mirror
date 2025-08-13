package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.ChatParticipant
import java.time.LocalDate

data class ChatRoomUiState(
    val title: String? = "",

    val mateRecruitmentId: Long? = null,
    val imageUrl: String? = null,
    val type: String? = "",

    val participants: Map<Long, ChatParticipant> = emptyMap(),
    val messages: List<ChatMessage> = emptyList(),

    // 상단 보조바 & 버튼 분기용
    val isHost: Boolean = false,
    val planStartDate: LocalDate? = null,
    val planEndDate: LocalDate? = null,
    val hasAddedToPlan: Boolean = false,       // = isScheduled
    val hasAcceptedCompanion: Boolean = false, // (API 미제공) 개인채팅-호스트 수락 여부
    val hasReviewedCompanion: Boolean = false, // = isReviewed

    // 로딩 상태
    val isLoading: Boolean = false, // 초기/전체 로딩
    val isPaging: Boolean = false,  // 추가(상단) 로딩

    // 페이지네이션
    val hasNext: Boolean = true,    // 다음 페이지 존재 여부

    // 나가기
    val isLeaving: Boolean = false,

    val errorMessage: String? = null
)
