package com.codemon.sulrail.domain.entity.mate

import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import java.time.LocalDate
import java.time.LocalDateTime

data class MateRecruitmentDetail(
    val mateRecruitmentId: Long,
    val title: String,
    val content: String,
    val startPlanId: Long? = null,
    val endPlanId: Long? = null,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val maximumPeople: Short?,
    val genderFilter: GenderFilter,
    val minimumAgeFilter: Short?,
    val maximumAgeFilter: Short?,
    val budget: Int?,
    val style: TravelStyle?,
    val isClosed: Boolean,
    val isApplied: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val bookmark: Boolean,
    val host: BasicMember,
    val guests: List<BasicMember>,
    val plans: List<Plan>,
    val regionNames: List<String>
)