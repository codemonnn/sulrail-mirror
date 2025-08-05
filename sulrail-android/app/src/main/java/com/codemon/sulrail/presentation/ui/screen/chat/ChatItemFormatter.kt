package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun ChatRoomDto.toChatItem(): ChatItem {
    val parsedDateTime = try {
        LocalDateTime.parse(sentAt)
    } catch (e: Exception) {
        LocalDateTime.now()
    }

    return ChatItem(
        id = this.id,
        title = title,
        unreadCount = unreadCount,
        lastMessage = lastMessage,
        sentAt = parsedDateTime, // TODO: 실제 sentAt 받아오면 수정
        isHost = isHost,
        type = type,
    )
}

fun ChatItem.formattedTime(): String {
    return if (sentAt.toLocalDate() == LocalDate.now()) {
        val amPm = if (sentAt.hour < 12) "오전" else "오후"
        val hour = if (sentAt.hour % 12 == 0) 12 else sentAt.hour % 12
        val minute = sentAt.minute.toString().padStart(2, '0')
        "$amPm $hour:$minute"
    } else {
        val formatter = DateTimeFormatter.ofPattern("M월 d일")
        sentAt.format(formatter)
    }
}