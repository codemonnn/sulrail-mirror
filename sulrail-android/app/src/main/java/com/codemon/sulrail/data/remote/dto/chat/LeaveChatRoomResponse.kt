package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class LeaveChatRoomResponse(
    @SerializedName("success")
    val success: Boolean
)