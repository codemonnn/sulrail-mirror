package com.codemon.sulrail.domain.entity.schedule.plan

import java.time.LocalDateTime

data class PlacePlanUpdate(
    val planId: Long,
    val startTime: LocalDateTime?
)