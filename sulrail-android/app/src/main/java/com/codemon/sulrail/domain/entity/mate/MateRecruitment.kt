package com.codemon.sulrail.domain.entity.mate

import java.time.LocalDate
import java.time.LocalDateTime

data class MateRecruitment(
    val mateRecruitmentId: Long,
    val title: String,
    val image: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val genderFilter: GenderFilter,
    val isClosed: Boolean? = null,
    val bookmark: Boolean,
    val createdAt: LocalDateTime? = null,
    val maxPeople: Short,
    val leftSeat: Short,
    val regionNames: List<String>? = null
)