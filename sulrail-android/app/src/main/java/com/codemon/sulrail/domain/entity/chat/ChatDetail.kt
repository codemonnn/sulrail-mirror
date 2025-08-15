package com.codemon.sulrail.domain.entity.chat

import java.time.LocalDate

data class ChatDetail(
    val roomTitle: String,           // 응답 상위 title = 채팅방 제목
    val type: String,                // "MATE" | "APPLY"
    val isHost: Boolean,
    val isScheduled: Boolean?,       // APPLY면 null 가능
    val isReviewed: Boolean?,        // APPLY면 null 가능
    val isAccept: Boolean?,          // MATE면 null 가능
    val mateRecruitment: MateRecruitment, // ✅ 동행 글 정보
    val participants: List<Member>
)

data class MateRecruitment(
    val id: Long,
    val title: String,               // 동행 글 제목
    val startDate: LocalDate,
    val endDate: LocalDate,
    val image: String
)