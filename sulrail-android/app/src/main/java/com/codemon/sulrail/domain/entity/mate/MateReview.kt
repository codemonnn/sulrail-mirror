package com.codemon.sulrail.domain.entity.mate

data class MateReview(
    val userId: Long,
    val rating: Int,
    val comment: String?
)