package com.codemon.sulrail.domain.entity.mate

import com.codemon.sulrail.domain.entity.member.mate.Member
import com.codemon.sulrail.domain.entity.plan.Plan
import java.time.LocalDateTime

data class MateRecruitmentDetail(
    val mateRecruitmentId: Long,
    val title: String,
    val content: String,
    val startPlanId: Long? = null,
    val endPlanId: Long? = null,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val maximumPeople: Short?,
    val genderFilter: GenderFilter,
    val minimumAgeFilter: Short?,
    val maximumAgeFilter: Short?,
    val budget: Int?,
    val style: TravelStyle?,
    val isClosed: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val bookmark: Boolean,
    val host: Member,
    val guests: List<Member>,
    val plans: List<Plan>
)