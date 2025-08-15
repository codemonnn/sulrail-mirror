package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.chat.ChatRoomDetailResponse
import com.codemon.sulrail.domain.entity.chat.ChatDetail
import com.codemon.sulrail.domain.entity.chat.MateRecruitment
import com.codemon.sulrail.domain.entity.chat.Member
import java.time.LocalDate

object ChatMapper {

    fun ChatRoomDetailResponse.toDomain(): ChatDetail {
        return ChatDetail(
            roomTitle = title,
            type = type,
            isHost = isHost,
            isScheduled = isScheduled,
            isReviewed = isReviewed,
            isAccept = isAccept,
            mateRecruitment = MateRecruitment(
                id = mateRecruitment.id,
                title = mateRecruitment.title,
                startDate = LocalDate.parse(mateRecruitment.startDate),
                endDate = LocalDate.parse(mateRecruitment.endDate),
                image = mateRecruitment.image
            ),
            participants = participants.map { Member(it.id, it.nickname, it.profile) }
        )
    }
}