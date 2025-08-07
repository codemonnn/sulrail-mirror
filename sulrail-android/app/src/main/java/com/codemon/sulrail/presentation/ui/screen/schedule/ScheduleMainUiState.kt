package com.codemon.sulrail.presentation.ui.screen.schedule

import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.composite.TravelChecklist

data class ScheduleMainUiState(
    val currentSchedules: List<ScheduleWithDetails> = emptyList(),
    val aiRecommendedCourses: List<AiRecommendedCourse> = emptyList(),
    val travelChecklist: List<TravelChecklist> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentMemberId: Long = 0L,
    val toastMessage: String? = null
)