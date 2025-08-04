package com.codemon.sulrail.domain.entity

data class FcmToken(
    val fcmTokenId: Long,
    val memberId: Long,
    val token: String
)
