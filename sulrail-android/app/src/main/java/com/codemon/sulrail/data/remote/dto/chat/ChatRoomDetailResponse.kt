package com.codemon.sulrail.data.remote.dto.chat

data class ChatRoomDetailResponse(
    val success: Boolean,
    val title: String,
    val participants: List<ChatParticipantDto>
)
