package com.codemon.sulrail.presentation.ui.screen.chat

import java.time.LocalDateTime

data class ChatItem(
    val id: Long,
    val title: String,
    val unreadCount: Int,
    val lastMessage: String,
    val sentAt: LocalDateTime,
    val isHost: Boolean,
    val type: String,
)

data class ChatLobbyUiState(
    val chatList: List<ChatItem> = emptyList(),
    val selectedFilter: ChatFilter = ChatFilter.ALL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

enum class ChatFilter {
    ALL, PERSONAL, GROUP
}
