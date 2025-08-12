package com.codemon.sulrail.domain.entity.place

import java.time.LocalDateTime

data class ReviewSearchFilter(
    val placeId: Long,
    val lastLike: Long?,
    val lastCreatedAt: LocalDateTime?,
    val sort: String?
)