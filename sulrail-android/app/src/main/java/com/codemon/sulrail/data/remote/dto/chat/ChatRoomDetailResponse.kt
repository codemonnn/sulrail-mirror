package com.codemon.sulrail.data.remote.dto.chat

data class ChatRoomDetailResponse(
    val success: Boolean,
    val title: String,          // 채팅방 제목
    val type: String,           // "MATE" | "APPLY"
    val isHost: Boolean,
    val isScheduled: Boolean?,  // APPLY면 null 가능
    val isReviewed: Boolean?,   // APPLY면 null 가능
    val isAccept: Boolean?,     // MATE면 null 가능
    val mateRecruitment: MateRecruitmentDto,
    val participants: List<ChatParticipantDto>
)

data class MateRecruitmentDto(
    val id: Long,
    val title: String,      // 동행 글 제목
    val startDate: String,  // "yyyy-MM-dd"
    val endDate: String,    // "yyyy-MM-dd"
    val image: String
)