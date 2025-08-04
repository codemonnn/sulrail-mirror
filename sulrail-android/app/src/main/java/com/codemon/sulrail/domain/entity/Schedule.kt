package com.codemon.sulrail.domain.entity

data class Schedule(
    val scheduleId: Long,
    val ownerId: Long,
    val title: String,
    val startDate: String,
    val endDate: String,
    val createdAt: String,
    val updatedAt: String,
    val aiCreated: Boolean = false
)