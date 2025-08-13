package com.codemon.sulrail.domain.chat.usecase

import com.codemon.sulrail.domain.repository.ChatRepository
import javax.inject.Inject

class GetInitialMessagesUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatRoomId: Long,
        size: Int = 30
    ) = repository.getMessages(
        chatRoomId = chatRoomId,
        lastSentAt = null,
        size = size
    )
}
