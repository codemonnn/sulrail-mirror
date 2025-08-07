package com.codemon.sulrail.presentation.ui.screen.train

import com.codemon.sulrail.domain.entity.train.TrainSchedule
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
    val pageNo: Int = 1,
    val totalCount: Int = 0
) {
    val formattedDateTime: String
        get() {
            return if (depDate != null) {
                val hour = if (selectedAmPm == "오후" && selectedHour != 12) selectedHour + 12
                          else if (selectedAmPm == "오전" && selectedHour == 12) 0
                          else selectedHour
                String.format("%02d-%02d %02d:%02d 이후", 
                    depDate.monthValue, 
                    depDate.dayOfMonth,
                    hour, 
                    0)
            } else {
                "날짜 미선택"
            }
        }
}