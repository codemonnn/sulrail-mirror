package com.codemon.sulrail.domain.entity

data class Review(
    val reviewId: Long,
    val placeId: Long,
    val reviewerId: Long,
    val rating: Short,
    val content: String?,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false,
    val isVerified: Boolean = false
)
