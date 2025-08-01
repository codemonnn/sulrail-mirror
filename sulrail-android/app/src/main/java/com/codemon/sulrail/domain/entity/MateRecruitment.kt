package com.codemon.sulrail.domain.entity

data class MateRecruitment(
    val mateRecruitmentId: Long,
    val startPlanId: Long,
    val endPlanId: Long,
    val title: String,
    val content: String,
    val maximumPeople: Short?,
    val budget: Int?,
    val genderFilter: Gender,
    val minimumAgeFilter: Short,
    val maximumAgeFilter: Short,
    val style: TravelStyle,
    val isClosed: Boolean = false,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)