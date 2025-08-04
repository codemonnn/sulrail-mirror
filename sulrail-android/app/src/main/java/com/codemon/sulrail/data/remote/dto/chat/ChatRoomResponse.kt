package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("chatRooms")
    val chatRooms: List<ChatRoomDto>
)
