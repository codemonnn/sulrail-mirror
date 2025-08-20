package com.codemon.sulrail.data.remote.dto.chat

import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class ChatMessageDto(
    @SerializedName("id")
    val id: Long?,

    @SerializedName("content")
    val content: String?,

    @SerializedName("sentAt")
    val sentAt: String, // ISO 8601 문자열

    @SerializedName("senderId")
    val senderId: Long,

    @SerializedName("type")
    val messageType: String
)

fun ChatMessageDto.toDomain(): ChatMessage {
    return ChatMessage(
        id = id ?: -1L,
        content = content,
        sentAt = LocalDateTime.parse(sentAt),
        senderId = senderId,
        messageType = messageType
    )
}