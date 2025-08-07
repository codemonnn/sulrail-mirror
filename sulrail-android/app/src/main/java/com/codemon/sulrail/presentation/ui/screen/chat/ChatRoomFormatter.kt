package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageDto
import com.codemon.sulrail.data.remote.dto.chat.ChatParticipantDto
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.ChatParticipant
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

fun ChatMessageDto.toChatMessage(): ChatMessage {
    val parsedTime = try {
        LocalDateTime.parse(sentAt)
    } catch (e: Exception) {
        LocalDateTime.now()
    }

    return ChatMessage(
        id = id,
        content = content,
        sentAt = parsedTime,
        senderId = senderId,
        messageType = messageType
    )
}

fun ChatParticipantDto.toChatParticipant(): ChatParticipant {
    return ChatParticipant(
        id = id,
        nickname = nickname,
        profile = profile
    )
}
