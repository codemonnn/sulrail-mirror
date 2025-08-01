package com.codemon.sulrail.domain.entity

data class MateReview(
    val mateReviewId: Long,
    val reviewerId: Long,
    val revieweeId: Long,
    val rating: Short,
    val content: String?,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)
