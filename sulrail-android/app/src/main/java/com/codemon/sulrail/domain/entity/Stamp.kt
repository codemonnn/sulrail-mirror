package com.codemon.sulrail.domain.entity

data class Stamp(
    val stampId: Long,
    val memberId: Long,
    val stationId: Long,
    val createdAt: String
)
