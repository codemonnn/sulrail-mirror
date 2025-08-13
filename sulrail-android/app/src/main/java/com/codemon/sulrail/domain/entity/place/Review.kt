package com.codemon.sulrail.domain.entity.place

import com.codemon.sulrail.domain.entity.member.BasicMember
import java.time.LocalDate
import java.time.LocalDateTime

data class Review(
    val reviewId: Long,
    val content: String,
    val rating: Short,
    val startDate: LocalDate,
    val images: List<String>,
    val isVerified: Boolean,
    val createdAt: LocalDateTime,
    val likeCount: Int,
    val isLiked: Boolean,
    val reviewer: BasicMember
)