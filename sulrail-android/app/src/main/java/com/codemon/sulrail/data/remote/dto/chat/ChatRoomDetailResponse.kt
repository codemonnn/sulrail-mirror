package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("mateRecruitmentId")
    val mateRecruitmentId: Long?,

    @SerializedName("title")
    val title: String,

    @SerializedName("type")
    val type: String,          // MATE / APPLY

    // yyyy-MM-dd 형태 문자열 (API 스펙)
    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("endDate")
    val endDate: String,

    @SerializedName("isHost")
    val isHost: Boolean,

    // 스케줄 포함 여부(호스트면 항상 true)
    @SerializedName("isScheduled")
    val isScheduled: Boolean,

    // 다른 사용자 리뷰 완료 여부
    @SerializedName("isReviewed")
    val isReviewed: Boolean,

    // 방 이미지 (nullable)
    @SerializedName("image")
    val image: String?,

    // 참여자 목록
    @SerializedName("participants")
    val participants: List<ChatParticipantDto>
)