package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.domain.entity.member.BasicMember

object MemberMapper {

    fun MemberDTO.toEntity(): BasicMember =
        BasicMember(
            id = id,
            nickname = nickname,
            profile = profile
        )
}