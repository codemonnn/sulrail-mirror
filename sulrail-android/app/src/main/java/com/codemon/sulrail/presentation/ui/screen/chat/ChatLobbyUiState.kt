package com.codemon.sulrail.presentation.ui.screen.chat

import java.time.LocalDateTime

data class ChatItem(
    val id: Long,
    val title: String?,
    val unreadCount: Int,
    val type: String,
    val isHost: Boolean,
    val isMuted: Boolean,
    val lastMessageContent: String,
    val lastMessageTime: LocalDateTime,
    val participantSize: Int,
    val images: List<String>
)

data class ChatLobbyUiState(
    val chatList: List<ChatItem> = emptyList(),
    val selectedFilter: ChatFilter = ChatFilter.ALL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totalUnreadCount: Int = 0
)

enum class ChatFilter {
    ALL, PERSONAL, GROUP
}
