package com.codemon.sulrail.domain.entity

data class TokenInfo(
    val accessToken: String,
    val refreshToken: String,
    val memberId: Long
)