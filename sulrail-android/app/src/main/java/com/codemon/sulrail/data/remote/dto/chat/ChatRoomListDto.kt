package com.codemon.sulrail.data.remote.dto.chat

import com.google.gson.annotations.SerializedName

data class ChatRoomListDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("unreadCount")
    val unreadCount: Int,

    @SerializedName("type")
    val type: String, // "MATE" or "APPLY"

    @SerializedName("isHost")
    val isHost: Boolean,

    @SerializedName("isMuted")
    val isMuted: Boolean,

    @SerializedName("lastMessageContent")
    val lastMessageContent: String?, // Optional

    @SerializedName("lastMessageTime")
    val lastMessageTime: String?, // Optional (e.g., ISO format String)

    @SerializedName("participantSize")
    val participantSize: Int,

    @SerializedName("images")
    val images: List<String>
)
