package com.codemon.sulrail.presentation.ui.screen.chat

import com.codemon.sulrail.domain.entity.schedule.Schedule

data class ChatScheduleSelectUiState(
    val isLoading: Boolean = false,
    val mateRecruitmentId: Long,
    val schedules: List<Schedule> = emptyList(),
    val error: String? = null
)