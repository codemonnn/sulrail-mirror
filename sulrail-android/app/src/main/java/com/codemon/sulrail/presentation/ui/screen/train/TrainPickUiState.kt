package com.codemon.sulrail.presentation.ui.screen.train

import com.codemon.sulrail.domain.entity.train.TrainSchedule
import com.codemon.sulrail.presentation.util.DateTimeUtils
import java.time.LocalDate

data class TrainPickUiState(
    val scheduleId: Long,
    val startStationId: Long,
    val endStationId: Long,
    val depPlaceCode: String = "",
    val arrPlaceCode: String = "",
    val depPlaceName: String = "",
    val arrPlaceName: String = "",
    val depDate: LocalDate? = null,
    val selectedAmPm: String = "오전",
    val selectedHour: Int = 0,
    val trainSchedules: List<TrainSchedule> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val size: Int? = null,
    val lastDepPlanTime: String? = null,
    val lastTrainNo: Int? = null,
    val isCreatingPlan: Boolean = false,
    val planCreationSuccess: Boolean = false,
    val planCreationError: String? = null,
    val showConfirmModal: Boolean = false,
    val selectedTrain: TrainSchedule? = null,
    val isLoadingMore: Boolean = false,
    val hasMorePages: Boolean = true
) {
    val formattedDateTime: String
        get() = DateTimeUtils.formatScheduleDateTime(depDate, selectedAmPm, selectedHour)
}