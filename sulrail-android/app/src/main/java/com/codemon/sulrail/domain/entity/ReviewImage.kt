package com.codemon.sulrail.domain.entity

data class ReviewImage(
    val reviewImageId: Long,
    val reviewId: Long,
    val url: String,
    val sequence: Short,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)
