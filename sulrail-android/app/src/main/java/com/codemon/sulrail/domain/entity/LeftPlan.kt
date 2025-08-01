package com.codemon.sulrail.domain.entity

data class LeftPlan(
    val leftPlanId: Long,
    val scheduleId: Long,
    val date: String,
    val sequence: Double,
    val planType: PlanType,
    val title: String?,
    val content: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: String?,
    val isDeleted: Boolean?,
    val placeId: Long?
)