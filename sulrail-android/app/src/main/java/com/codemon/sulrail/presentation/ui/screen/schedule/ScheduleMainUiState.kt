package com.codemon.sulrail.presentation.ui.screen.schedule

import com.codemon.sulrail.domain.entity.schedule.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist

data class ScheduleMainUiState(
    val currentSchedules: List<ScheduleWithDetails> = emptyList(),
    val closestSchedule: ClosestSchedule? = null,
    val aiRecommendedCourses: List<AiRecommendedCourse> = emptyList(),
    val travelChecklist: List<TravelChecklist> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentMemberId: Long = 0L,
    val toastMessage: String? = null
)