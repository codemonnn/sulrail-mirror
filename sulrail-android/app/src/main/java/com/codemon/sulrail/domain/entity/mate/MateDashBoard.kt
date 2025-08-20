package com.codemon.sulrail.domain.entity.mate

data class MateDashBoard(
    val totalGuestCount: Int,
    val totalHostCount: Int,
    val applyChatCount: Int,
    val closestDeadlineMates: List<MateRecruitment>,
    val closestPostedMates: List<MateRecruitment>
)