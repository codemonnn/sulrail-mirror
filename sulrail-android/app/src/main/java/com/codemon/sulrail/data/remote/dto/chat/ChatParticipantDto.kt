package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatParticipantDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profile")
    val profile: String
)
