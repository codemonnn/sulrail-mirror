package com.codemon.sulrail.domain.entity

data class CustomPlan(
    val basePlanId: Long,
    val title: String,
    val content: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?
)
