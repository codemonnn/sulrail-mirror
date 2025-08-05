package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("unreadCount")
    val unreadCount: Int,

    @SerializedName("lastMessageCount")
    val lastMessage: String,

    @SerializedName("lastMessageTime")
    val sentAt: String,

    @SerializedName("isHost")
    val isHost: Boolean,

    @SerializedName("type")
    val type: String // "MATE" or "APPLY"
)
