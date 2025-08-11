package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomListResponse
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomResponse

import retrofit2.http.GET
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

    @GET("chat/{chatRoomId}/message")
    suspend fun getChatMessages(
        @Path("chatRoomId") chatRoomId: Long,
        @Query("last-message-id") lastMessageId: Long? = null,
        @Query("size") size: Int? = null
    ): ChatRoomResponse

    @GET("/chat")
    suspend fun getChatRoomList(
        @Query("filter") filter: String = "ALL"
    ): ChatRoomListResponse

}
