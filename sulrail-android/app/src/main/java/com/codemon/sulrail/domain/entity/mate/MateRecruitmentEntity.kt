package com.codemon.sulrail.domain.entity.mate

data class MateRecruitmentEntity(
    val title: String,
    val content: String,
    val startPlanId: Long,
    val endPlanId: Long,
    val maximumPeople: Short? = null,
    val budget: Int? = null,
    val genderFilter: String,
    val minimumAgeFilter: Short? = null,
    val maximumAgeFilter: Short? = null,
    val style: String
)