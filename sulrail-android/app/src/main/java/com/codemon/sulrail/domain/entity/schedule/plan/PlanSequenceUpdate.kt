package com.codemon.sulrail.domain.entity.schedule.plan

data class PlanSequenceUpdate(
    val planId: Long,
    val anchorPlanId: Long,
    val direction: String
)