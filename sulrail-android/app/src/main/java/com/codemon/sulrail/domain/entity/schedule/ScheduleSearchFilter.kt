package com.codemon.sulrail.domain.entity.schedule

import java.time.LocalDate
import java.time.LocalDateTime

data class ScheduleSearchFilter(
    val start: LocalDate? = null,
    val end: LocalDate? = null,
    val sortKey: ScheduleSortKey = ScheduleSortKey.END_DATE_ASC,
    val lastCreatedAt: LocalDateTime? = null,
    val lastEndDate: LocalDate? = null,
    val size: Int? = null
)