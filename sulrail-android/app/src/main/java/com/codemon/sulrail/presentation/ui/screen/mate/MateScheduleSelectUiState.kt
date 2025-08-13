package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.schedule.Schedule

data class MateScheduleSelectUiState(
    val isLoading: Boolean = false,
    val schedules: List<Schedule> = emptyList(),
    val error: String? = null
)