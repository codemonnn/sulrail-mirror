package com.codemon.sulrail.presentation.ui.screen.train

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.usecase.train.GetTrainSchedulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TrainPickViewModel @Inject constructor(
    private val getTrainSchedulesUseCase: GetTrainSchedulesUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TrainPickUiState(
            scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L,
            startStationId = savedStateHandle.get<Long>("startStationId") ?: 0L,
            endStationId = savedStateHandle.get<Long>("endStationId") ?: 0L,
            depPlaceCode = savedStateHandle.get<String>("depPlaceCode") ?: "",
            arrPlaceCode = savedStateHandle.get<String>("arrPlaceCode") ?: "",
            depPlaceName = savedStateHandle.get<String>("depPlaceName") ?: "",
            arrPlaceName = savedStateHandle.get<String>("arrPlaceName") ?: "",
            depDate = savedStateHandle.get<String>("depDate")?.let { LocalDate.parse(it) },
            selectedAmPm = savedStateHandle.get<String>("selectedAmPm") ?: "오전",
            selectedHour = savedStateHandle.get<String>("selectedHour")?.toIntOrNull() ?: 0
        )
    )
    val uiState: StateFlow<TrainPickUiState> = _uiState.asStateFlow()

    init {
        Log.d("TrainPickScreen", "startStationId: ${uiState.value.startStationId}, endStationId: ${uiState.value.endStationId}")
        loadTrainSchedules()
    }

    private fun loadTrainSchedules() {
        val currentState = _uiState.value
        if (currentState.depPlaceCode.isEmpty() || currentState.arrPlaceCode.isEmpty() || currentState.depDate == null) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val request = TrainScheduleGet(
                depPlaceCode = currentState.depPlaceCode,
                arrPlaceCode = currentState.arrPlaceCode,
                depDate = currentState.depDate!!,
                pageNo = currentState.pageNo
            )
            
            getTrainSchedulesUseCase(request).fold(
                onSuccess = { scheduleInfo ->
                    _uiState.value = _uiState.value.copy(
                        trainSchedules = scheduleInfo.trainSchedule,
                        totalCount = scheduleInfo.totalCount,
                        isLoading = false
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "열차 정보를 불러오는데 실패했습니다."
                    )
                }
            )
        }
    }

    fun refreshTrainList() {
        loadTrainSchedules()
    }
}