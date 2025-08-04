package com.codemon.sulrail.presentation.ui.screen.train

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TrainChangeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(TrainChangeUiState())
    val uiState: StateFlow<TrainChangeUiState> = _uiState.asStateFlow()

    fun setDeparture(station: Station) {
        _uiState.value = _uiState.value.copy(departure = station)
    }

    fun setArrival(station: Station) {
        _uiState.value = _uiState.value.copy(arrival = station)
    }

    fun swapStations() {
        _uiState.value = _uiState.value.copy(
            departure = _uiState.value.arrival,
            arrival = _uiState.value.departure
        )
    }

    fun setDateTime(date: LocalDate, amPm: String, hour: Int) {
        _uiState.value = _uiState.value.copy(
            selectedDate = date,
            selectedAmPm = amPm,
            selectedHour = hour,
        )
    }

    fun setPassengerCount(type: String, count: Int) {
        _uiState.value = when (type) {
            "어른" -> _uiState.value.copy(adultCount = count)
            "어린이" -> _uiState.value.copy(childCount = count)
            "경로" -> _uiState.value.copy(seniorCount = count)
            else -> _uiState.value
        }
    }
}
