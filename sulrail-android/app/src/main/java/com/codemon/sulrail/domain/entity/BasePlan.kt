package com.codemon.sulrail.domain.entity

data class BasePlan(
    val basePlanId: Long,
    val scheduleId: Long,
    val date: String,
    val sequence: Double,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)
