package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.Member
import java.time.LocalDate

data class ChatRoomUiState(
    val title: String? = "",
    val recruitTitle: String = "",

    val mateRecruitmentId: Long? = null,
    val imageUrl: String? = null,
    val type: String? = "",

    val participants: Map<Long, Member> = emptyMap(),
    val messages: List<ChatMessage> = emptyList(),

    // 상단 보조바 & 버튼 분기용
    val isHost: Boolean = false,
    val planStartDate: LocalDate? = null,
    val planEndDate: LocalDate? = null,
    val hasScheduled: Boolean? = null, // = isScheduled
    val hasReviewed: Boolean? = null, // = isReviewed
    val hasAccepted: Boolean? = null, // = isAccept

    // 로딩 상태
    val isLoading: Boolean = false, // 초기/전체 로딩
    val isPaging: Boolean = false,  // 추가(상단) 로딩

    // 페이지네이션
    val hasNext: Boolean = true,    // 다음 페이지 존재 여부

    // 나가기
    val isLeaving: Boolean = false,

    // 이름 변경
    val isRenaming: Boolean = false,

    val errorMessage: String? = null
)
