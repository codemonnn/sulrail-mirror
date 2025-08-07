package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.ChatParticipant

data class ChatRoomUiState(
    val title: String = "",
    val participants: Map<Long, ChatParticipant> = emptyMap(), // senderId 기준으로 매핑
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)