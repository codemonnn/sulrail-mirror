package com.codemon.sulrail.presentation.ui.screen.train

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.train.TrainStation
import com.codemon.sulrail.domain.usecase.train.GetTrainStationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TrainSelectViewModel @Inject constructor(
    private val getTrainStationsUseCase: GetTrainStationsUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainChangeUiState(
        scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L
    ))
    val uiState: StateFlow<TrainChangeUiState> = _uiState.asStateFlow()

    init {
        Log.d("TrainSelectViewModel", "scheduleId: ${uiState.value.scheduleId}")
        loadTrainStations()
    }

    private fun loadTrainStations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingStations = true)
            
            getTrainStationsUseCase().fold(
                onSuccess = { stations ->
                    _uiState.value = _uiState.value.copy(
                        stations = stations,
                        isLoadingStations = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoadingStations = false)
                }
            )
        }
    }

    fun setDeparture(station: TrainStation) {
        _uiState.value = _uiState.value.copy(departure = station)
    }

    fun setArrival(station: TrainStation) {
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

    fun getNavigationParameters(): Map<String, Any?> {
        val state = _uiState.value
        return mapOf(
            "scheduleId" to state.scheduleId,
            "startStationId" to state.departure?.stationId,
            "endStationId" to state.arrival?.stationId,
            "depPlaceCode" to state.departure?.stationCode,
            "arrPlaceCode" to state.arrival?.stationCode,
            "depPlaceName" to state.departure?.stationName,
            "arrPlaceName" to state.arrival?.stationName,
            "depDate" to state.selectedDate?.toString(),
            "selectedAmPm" to state.selectedAmPm,
            "selectedHour" to state.selectedHour.toString()
        )
    }
}
