package com.codemon.sulrail.domain.entity

data class Participant(
    val participantId: Long,
    val memberId: Long,
    val chatRoomId: Long,
    val lastVisited: String,
    val isLeft: Boolean = false,
    val isMuted: Boolean = false,
    val joinedAt: String
)
