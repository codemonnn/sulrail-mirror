package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.data.remote.dto.chat.ChatMessageDto
import com.codemon.sulrail.data.remote.dto.chat.ChatParticipantDto
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.entity.chat.Member
import com.codemon.sulrail.data.remote.dto.chat.toDomain

fun ChatMessageDto.toChatMessage(): ChatMessage {
    return this.toDomain()
}

fun ChatParticipantDto.toMember(): Member {
    return Member(
        id = id,
        nickname = nickname,
        profile = profile
    )
}
