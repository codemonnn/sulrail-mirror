package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.remote.api.ChatApi
import com.codemon.sulrail.data.remote.dto.chat.request.ApplyMateRecruitmentRequestDTO
import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.data.remote.dto.chat.LeaveChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.RenameChatRoomDto
import com.codemon.sulrail.data.remote.dto.chat.RenameChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.request.AddMateParticipantRequestDTO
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

    override suspend fun applyMateRecruitment(mateRecruitmentId: Long): Result<Long> {
        return try {
            val request = ApplyMateRecruitmentRequestDTO(mateRecruitmentId)
            val response = chatApi.applyMateRecruitment(request)
            if (response.success) {
                Result.success(response.chatRoomId)
            } else {
                Result.failure(Exception("Failed to apply mate recruitment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun renameChatRoom(
        chatRoomId: Long,
        newTitle: String
    ): RenameChatRoomResponse {
        return chatApi.renameChatRoom(
            chatRoomId = chatRoomId,
            body = RenameChatRoomDto(newTitle)
        )
    }

    override suspend fun leaveChatRoom(
        chatRoomId: Long
    ): LeaveChatRoomResponse {
        return chatApi.leaveChatRoom(
            chatRoomId = chatRoomId
        )
    }

    override suspend fun addMateParticipant(
        mateRecruitmentId: Long,
        mateId: Long
    ): Result<Long> = try {
        val res = chatApi.addMateParticipant(
            AddMateParticipantRequestDTO(mateRecruitmentId, mateId)
        )
        if (res.success) Result.success(res.mateChatRoomId)
        else Result.failure(IllegalStateException("addMateParticipant failed"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}