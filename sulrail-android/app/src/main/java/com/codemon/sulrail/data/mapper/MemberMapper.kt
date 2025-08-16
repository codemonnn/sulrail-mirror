package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.member.MemberInfoResponseDTO
import com.codemon.sulrail.data.remote.dto.mate.common.MateReviewDTO
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.entity.member.UserReview

object MemberMapper {

    fun MemberDTO.toEntity(): BasicMember =
        BasicMember(
            id = id,
            nickname = nickname,
            profile = profile
        )
    
    fun MemberInfoResponseDTO.toEntity(): MemberInfo =
        MemberInfo(
            userName = username,
            phone = phone,
            profile = profile,
            nickname = nickname,
            gender = gender,
            birthDate = birthDate,
            introduction = introduction,
            mbti = mbti,
            sulrailSpeed = sulrailSpeed,
            userReviews = mateReviews.map { it.toUserReview() }
        )
    
    fun MateReviewDTO.toUserReview(): UserReview =
        UserReview(
            content = content,
            rating = rating.toInt()
        )
}