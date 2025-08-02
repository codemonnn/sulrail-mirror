package com.codemon.sulrail.presentation.ui.screen.train

import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class Station(
    val nameKo: String,
    val nameEn: String
)

data class TrainChangeUiState(
    val departure: Station? = null,
    val arrival: Station? = null,
    val selectedDate: LocalDate? = null,
    val selectedAmPm: String = "오전",
    val selectedHour: Int = 0,
    val adultCount: Int = 1,
    val childCount: Int = 0,
    val seniorCount: Int = 0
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
