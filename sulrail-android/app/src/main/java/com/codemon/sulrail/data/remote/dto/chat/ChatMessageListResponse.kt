package com.codemon.sulrail.data.remote.dto.chat

data class ChatMessageListResponse(
    val success: Boolean,
    val hasNext: Boolean,
    val messages: List<ChatMessageDto>
)
