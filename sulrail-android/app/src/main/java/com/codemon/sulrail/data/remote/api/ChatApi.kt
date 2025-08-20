package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.chat.request.ApplyMateRecruitmentRequestDTO
import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.data.remote.dto.chat.response.ApplyMateRecruitmentResponseDTO
import com.codemon.sulrail.data.remote.dto.chat.LeaveChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.RenameChatRoomDto
import com.codemon.sulrail.data.remote.dto.chat.RenameChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.request.AddMateParticipantRequestDTO
import com.codemon.sulrail.data.remote.dto.chat.response.AddMateParticipantResponseDTO

import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.DELETE
import retrofit2.http.POST

import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {

    @GET("chat/{chatRoomId}/detail")
    suspend fun getChatRoomDetail(
        @Path("chatRoomId") chatRoomId: Long
    ): ChatRoomDetailResponse

    @GET("chat/{chatRoomId}/message")
    suspend fun getMessages(
        @Path("chatRoomId") chatRoomId: Long,
        @Query("last-sent-at") lastSentAt: String? = null,
        @Query("size") size: Int? = null
    ): ChatMessageListResponse

    @GET("/chat")
    suspend fun getChatRoomList(
        @Query("filter") filter: String = "ALL"
    ): ChatRoomListResponse

    @POST("/mate/application")
    suspend fun applyMateRecruitment(
        @Body request: ApplyMateRecruitmentRequestDTO
    ): ApplyMateRecruitmentResponseDTO

    @PATCH("/chat/{chatRoomId}")
    suspend fun renameChatRoom(
        @Path("chatRoomId") chatRoomId: Long,
        @Body body: RenameChatRoomDto
    ): RenameChatRoomResponse

    @DELETE("/chat/{chatRoomId}")
    suspend fun leaveChatRoom(
        @Path("chatRoomId") chatRoomId: Long
    ): LeaveChatRoomResponse

    @POST("/mate/participant")
    suspend fun addMateParticipant(
        @Body request: AddMateParticipantRequestDTO
    ): AddMateParticipantResponseDTO
}
