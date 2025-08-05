package com.codemon.sulrail.domain.entity.composite

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.Member

data class ScheduleWithDetails(
    val schedule: Schedule,
    val owner: Member,
    val planCount: Int,
    val trainCount: Int,
    val route: String? = null
)
