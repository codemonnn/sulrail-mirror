package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class RenameChatRoomResponse(
    @SerializedName("success")
    val success: Boolean
)
