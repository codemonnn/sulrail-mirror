package com.codemon.sulrail.domain.entity.mate

data class MateRecruitmentCreate(
    val title: String = "",
    val content: String = "",
    val startPlanId: Long = 0L,
    val endPlanId: Long = 0L,
    val maximumPeople: Short? = null,
    val budget: Int? = null,
    val genderFilter: GenderFilter = GenderFilter.ALL,
    val minimumAgeFilter: Short? = 20,
    val maximumAgeFilter: Short? = 35,
    val style: TravelStyle? = null
) {
    val isValid: Boolean
        get() = title.isNotBlank() && 
                content.isNotBlank() && 
                startPlanId > 0 && 
                endPlanId > 0
}