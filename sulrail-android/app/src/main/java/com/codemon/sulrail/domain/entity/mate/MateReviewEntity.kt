package com.codemon.sulrail.domain.entity.mate

data class MateReviewEntity(
    val rating: Int,            // 1~3 별점
    val comment: String? = null // 리뷰 코멘트 (선택)
)