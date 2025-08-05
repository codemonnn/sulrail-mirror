package com.codemon.sulrail.presentation.ui.model.mate

import com.codemon.sulrail.domain.entity.schedule.Schedule

data class MatePlanSelectUiState(
    val isLoading: Boolean = false,
    val schedules: List<Schedule> = emptyList(),
    val error: String? = null
)