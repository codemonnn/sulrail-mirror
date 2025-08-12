package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("title")
    val title: String,

    // 개인 채팅, 단체 채팅
    @SerializedName("type")
    val type: String,

    // 시작일 yyyy-mm-dd
    @SerializedName("startDate")
    val startDate: String,

    // 도착일 yyyy-mm-dd
    @SerializedName("endDate")
    val endDate: String,

    // 호스트인지 확인
    @SerializedName("isHost")
    val isHost: Boolean,

    // 스케줄에 포함했는지 확인 (사용자가 호스트인 경우 항상 포함)
    @SerializedName("isScheduled")
    val isScheduled: Boolean,

    // 다른 사용자를 리뷰했는지 확인
    @SerializedName("isReviewed")
    val isReviewed: Boolean,

    // 방 이미지
    @SerializedName("image")
    val image: String?,

    @SerializedName("messages")
    val messages: List<ChatMessageDto>,

    @SerializedName("participants")
    val participants: List<ChatParticipantDto>
)
