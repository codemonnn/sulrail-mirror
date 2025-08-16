package com.codemon.sulrail.presentation.ui.screen.profile

import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.entity.profile.MannerRating
import com.codemon.sulrail.domain.entity.profile.TravelReview

data class ProfileDetailUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userId: Long,
    val memberInfo: MemberInfo = MemberInfo(
        userName = "",
        phone = "",
        profile = "",
        nickname = "사용자",
        gender = "MALE",
        birthDate = "2000-01-01",
        introduction = null,
        mbti = null,
        sulrailSpeed = 150.0,
        userReviews = emptyList()
    ),
    val mannerRatings: List<MannerRating> = emptyList(),
    val receivedReviews: List<TravelReview> = emptyList()
)