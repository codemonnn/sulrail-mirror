package com.codemon.sulrail.domain.entity.schedule

import com.codemon.sulrail.domain.entity.member.BasicMember

data class ScheduleWithDetails(
    val schedule: Schedule,
    val owner: BasicMember,
    val planCount: Int,
    val trainCount: Int,
    val route: String? = null
)