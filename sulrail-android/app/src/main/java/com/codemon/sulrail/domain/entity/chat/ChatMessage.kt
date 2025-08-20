package com.codemon.sulrail.domain.entity.chat

import java.time.LocalDateTime

data class ChatMessage(
    val id: Long?,
    val content: String?,
    val sentAt: LocalDateTime,
    val senderId: Long,
    val messageType: String
)
