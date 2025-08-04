package com.codemon.sulrail.domain.entity

data class ChatRoom(
    val chatRoomId: Long,
    val mateRecruitmentId: Long,
    val type: ChatRoomType,
    val title: String,
    val createdAt: String,
    val updatedAt: String
)
