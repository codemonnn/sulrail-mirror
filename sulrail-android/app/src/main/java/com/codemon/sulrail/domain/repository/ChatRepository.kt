package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomResponse

interface ChatRepository {
    suspend fun getChatRoomList(
        filter: String = "ALL"
    ): ChatRoomListResponse

    suspend fun getChatRoomDetail(
        chatRoomId: Long
    ): ChatRoomDetailResponse

    suspend fun getChatMessages(
        chatRoomId: Long,
        lastMessageId: Long? = null,
        size: Int? = null
    ): ChatRoomResponse

    suspend fun getMessages(
        chatRoomId: Long,
        lastSentAt: String? = null,
        size: Int? = null
    ): ChatMessageListResponse
}
