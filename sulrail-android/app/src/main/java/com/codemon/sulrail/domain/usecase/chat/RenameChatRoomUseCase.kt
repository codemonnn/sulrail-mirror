package com.codemon.sulrail.domain.usecase.chat

import com.codemon.sulrail.domain.repository.ChatRepository
import javax.inject.Inject

class RenameChatRoomUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatRoomId: Long,
        newTitle: String
    ) = repository.renameChatRoom(
        chatRoomId = chatRoomId,
        title = newTitle.trim()
    )
}