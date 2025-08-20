package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class RenameChatRoomDto(
    @SerializedName("title")
    val title: String
)