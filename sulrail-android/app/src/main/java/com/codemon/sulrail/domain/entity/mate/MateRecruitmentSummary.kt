package com.codemon.sulrail.domain.entity.mate

import java.time.LocalDateTime

data class MateRecruitmentSummary(
    val mateRecruitmentId: Long,
    val title: String,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val genderFilter: GenderFilter,
    val isClosed: Boolean,
    val bookmark: Boolean,
    val createdAt: LocalDateTime,
    val leftSeat: Short
)