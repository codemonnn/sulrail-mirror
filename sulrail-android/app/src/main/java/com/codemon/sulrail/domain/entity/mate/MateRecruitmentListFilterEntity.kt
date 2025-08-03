package com.codemon.sulrail.domain.entity.mate

import java.util.Date

data class MateRecruitmentListFilterEntity(
    val start: Date? = null,
    val end: Date? = null,
    val regionCodes: List<String>? = null,
    val gender: String? = null,
    val minAge: Short? = null,
    val maxAge: Short? = null,
    val minBudget: Int? = null,
    val maxBudget: Int? = null,
    val styles: List<String>? = null,
    val isBookmark: Boolean? = false,
    val sortKey: String? = "DEADLINE_ASC",
    val lastCreatedAt: String? = null,
    val lastDeadline: String? = null,
    val lastLeftSeat: Short? = null,
    val size: Int? = 8
)