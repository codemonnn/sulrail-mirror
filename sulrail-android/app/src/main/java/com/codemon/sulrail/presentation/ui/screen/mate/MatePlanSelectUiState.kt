package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem

data class MatePlanSelectUiState(
    val isLoading: Boolean = false,
    val scheduleId: Long,
    val schedule: Schedule? = null,
    val scheduleTitle: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val totalDays: Int = 1,
    val allScheduleItems: List<ScheduleDetailItem> = emptyList(),
    val scheduleItemsByDay: Map<Int, List<ScheduleDetailItem>> = emptyMap(),
    val errorMessage: String? = null,
    
    // Plan 선택 관련 - FIFO 기반 선택 로직
    val selectedPlanIds: List<String> = emptyList(), // 선택된 플랜 ID들 (최대 2개, FIFO 순서)
    val selectedStartPlan: ScheduleDetailItem? = null, // 계산된 시작 플랜 (위쪽)
    val selectedEndPlan: ScheduleDetailItem? = null, // 계산된 종료 플랜 (아래쪽)
    val rangePlanIds: Set<String> = emptySet(), // 시작~종료 사이의 모든 플랜 ID들
)

data class DaySectionItem(
    val dayIndex: Int,
    val dateString: String,
    val dayOfWeek: String,
    val items: List<ScheduleDetailItem>
)