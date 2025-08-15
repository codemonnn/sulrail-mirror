package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.data.remote.dto.chat.LeaveChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.RenameChatRoomResponse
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

    suspend fun applyMateRecruitment(mateRecruitmentId: Long): Result<Long>

    suspend fun renameChatRoom(
        chatRoomId: Long,
        title: String
    ): RenameChatRoomResponse

    suspend fun leaveChatRoom(
        chatRoomId: Long
    ): LeaveChatRoomResponse

    suspend fun addMateParticipant(
        mateRecruitmentId: Long,
        mateId: Long): Result<Long>
}
