package com.codemon.sulrail.domain.chat.usecase

import com.codemon.sulrail.domain.repository.ChatRepository
import java.time.LocalDateTime
import javax.inject.Inject

class GetOlderMessagesUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatRoomId: Long,
        oldestSentAt: LocalDateTime?,
        size: Int = 30
    ) = repository.getMessages(
        chatRoomId = chatRoomId,
        lastSentAt = oldestSentAt,
        size = size)
}
