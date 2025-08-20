package com.codemon.sulrail.domain.entity.member

data class BasicMember(
    val id: Long = 0,
    val nickname: String,
    val profile: String?
)