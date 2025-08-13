package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import java.time.LocalDateTime

interface ChatRepository {
    suspend fun getChatRoomList(
        filter: String = "ALL"
    ): ChatRoomListResponse

    suspend fun getChatRoomDetail(
        chatRoomId: Long
    ): ChatRoomDetailResponse

    suspend fun getMessages(
        chatRoomId: Long,
        lastSentAt: LocalDateTime?,
        size: Int = 30
    ): ChatMessageListResponse

    suspend fun applyMateRecruitment(mateRecruitmentId: Long): Result<Unit>
}
