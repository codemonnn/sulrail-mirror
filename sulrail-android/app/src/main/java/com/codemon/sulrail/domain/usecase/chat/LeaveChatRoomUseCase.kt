package com.codemon.sulrail.domain.usecase.chat

import com.codemon.sulrail.domain.repository.ChatRepository
import javax.inject.Inject

class LeaveChatRoomUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(chatRoomId: Long): Result<Boolean> = runCatching {
        chatRepository.leaveChatRoom(chatRoomId).success
    }
}
