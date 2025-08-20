package com.codemon.sulrail.domain.entity.schedule

import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import java.time.LocalDate
import java.time.LocalDateTime

data class Schedule(
    val scheduleId: Long,
    val owner: BasicMember,
    val title: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val aiCreated: Boolean = false,
    val regions: List<BasicRegion>,
    val createdAt: LocalDateTime? = null,
    val plans: List<Plan>?
)