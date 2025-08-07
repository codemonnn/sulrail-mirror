package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("messages")
    val messages: List<ChatMessageDto>,

    @SerializedName("participants")
    val participants: List<ChatParticipantDto>
)
