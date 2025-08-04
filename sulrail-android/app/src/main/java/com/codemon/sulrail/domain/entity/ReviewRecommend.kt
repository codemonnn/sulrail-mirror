package com.codemon.sulrail.domain.entity

data class ReviewRecommend(
    val key: Long,
    val memberId: Long,
    val reviewId: Long,
    val createdAt: String,
    val isDeleted: Boolean = false
)
