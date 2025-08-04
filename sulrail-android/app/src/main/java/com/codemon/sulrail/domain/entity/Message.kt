package com.codemon.sulrail.domain.entity

data class Message(
    val messageId: Long,
    val chatRoomId: Long,
    val participantId: Long,
    val content: String,
    val sentAt: String
)
