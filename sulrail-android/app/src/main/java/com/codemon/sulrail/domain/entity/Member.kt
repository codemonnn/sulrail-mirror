package com.codemon.sulrail.domain.entity

data class Member(
    val memberId: Long,
    val username: String,
    val password: String,
    val googleEmail: String?,
    val kakaoEmail: String?,
    val sulrailSpeed: Int = 150,
    val name: String,
    val phone: String,
    val birthDate: String,
    val gender: Gender,
    val nickname: String,
    val profile: String?,
    val introduction: String?,
    val mbti: MBTI?,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)
