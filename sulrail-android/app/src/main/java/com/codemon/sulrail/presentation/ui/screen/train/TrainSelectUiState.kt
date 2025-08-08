package com.codemon.sulrail.presentation.ui.screen.train

import com.codemon.sulrail.domain.entity.train.TrainStation
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class TrainChangeUiState(
    val scheduleId: Long,
    val departure: TrainStation? = null,
    val arrival: TrainStation? = null,
    val selectedDate: LocalDate? = null,
    val selectedAmPm: String = "오전",
    val selectedHour: Int = 0,
    val isLoadingStations: Boolean = false,
    val stations: List<TrainStation> = emptyList()
) {
    val formattedDateTime: String
        get() {
            val formatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)")
            return if (selectedDate != null) {
                "${selectedDate.format(formatter)} $selectedAmPm ${selectedHour}시"
            } else {
                "날짜 선택"
            }
        }
}
