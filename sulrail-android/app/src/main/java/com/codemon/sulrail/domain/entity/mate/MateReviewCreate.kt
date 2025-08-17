package com.codemon.sulrail.domain.entity.mate

data class MateReviewCreate(
    val mateRecruitmentId: Long,
    val mateReview: List<MateReview>
)