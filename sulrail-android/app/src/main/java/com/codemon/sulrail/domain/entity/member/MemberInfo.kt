package com.codemon.sulrail.domain.entity.member

data class MemberInfo(
    val userName: String? = "",
    val phone: String? = "",
    val profile: String,
    val nickname: String,
    val gender: String,
    val birthDate: String,
    val introduction: String?,
    val mbti: String?,
    val sulrailSpeed: Double,
    val userReviews: List<UserReview>
)
