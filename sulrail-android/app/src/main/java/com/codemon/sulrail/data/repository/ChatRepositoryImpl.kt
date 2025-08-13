package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.MateMapper.toMateRecruitmentCreateDTO
import com.codemon.sulrail.data.remote.api.ChatApi
import com.codemon.sulrail.data.remote.dto.chat.ApplyMateRecruitmentRequestDTO
import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.domain.repository.ChatRepository
import java.time.LocalDateTime
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val chatApi: ChatApi
) : ChatRepository {

    override suspend fun getChatRoomList(
        filter: String
    ): ChatRoomListResponse {
        return chatApi.getChatRoomList(filter)
    }

    override suspend fun getChatRoomDetail(
        chatRoomId: Long
    ): ChatRoomDetailResponse {
        return chatApi.getChatRoomDetail(
            chatRoomId
        )
    }

    override suspend fun getMessages(
        chatRoomId: Long,
        lastSentAt: LocalDateTime?,
        size: Int
    ): ChatMessageListResponse {
        return chatApi.getMessages(
            chatRoomId = chatRoomId,
            lastSentAt = lastSentAt?.toString(),
            size = size
        )
    }

    override suspend fun applyMateRecruitment(mateRecruitmentId: Long): Result<Unit> {
        return try {
            val request = ApplyMateRecruitmentRequestDTO(mateRecruitmentId)
            val response = chatApi.applyMateRecruitment(request)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to apply mate recruitment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}