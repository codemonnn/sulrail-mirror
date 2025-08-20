package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun ChatRoomListDto.toChatItem(): ChatItem {
    val parsedDateTime = try {
        LocalDateTime.parse(lastMessageTime)
    } catch (e: Exception) {
        LocalDateTime.now()
    }

    return ChatItem(
        id = this.id,
        title = title,
        unreadCount = unreadCount,
        type = type,
        isHost = isHost,
        isMuted = isMuted,
        lastMessageContent = lastMessageContent?: "",
        lastMessageTime = parsedDateTime,
        participantSize = participantSize,
        images = images
    )
}

fun ChatItem.formattedTime(): String {
    return if (lastMessageTime.toLocalDate() == LocalDate.now()) {
        val amPm = if (lastMessageTime.hour < 12) "오전" else "오후"
        val hour = if (lastMessageTime.hour % 12 == 0) 12 else lastMessageTime.hour % 12
        val minute = lastMessageTime.minute.toString().padStart(2, '0')
        "$amPm $hour:$minute"
    } else {
        val formatter = DateTimeFormatter.ofPattern("M월 d일")
        lastMessageTime.format(formatter)
    }
}