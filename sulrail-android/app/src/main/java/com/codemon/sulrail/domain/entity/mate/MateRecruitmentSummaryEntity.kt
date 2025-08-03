package com.codemon.sulrail.domain.entity.mate

data class MateRecruitmentSummaryEntity(
    val recruitmentId : Long,
    val title: String,
    val startDate: String,
    val endDate: String,
    val genderFilter: String,
    val isClosed: Boolean,
    val bookmark: Boolean
)