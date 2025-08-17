package com.codemon.sulrail.domain.entity.mate

import com.codemon.sulrail.domain.entity.schedule.plan.Plan

data class MateGuest(
    val mateId: Long,
    val title: String,
    val plans: List<Plan>?,
)
