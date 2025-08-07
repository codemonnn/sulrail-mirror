package com.codemon.sulrail.presentation.ui.screen.train

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.train.TrainSchedule
import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.usecase.schedule.CreateTrainPlanUseCase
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
    private val createTrainPlanUseCase: CreateTrainPlanUseCase,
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
        Log.d("TrainPickViewModel", "scheduleId: ${uiState.value.scheduleId}")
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

    fun showTrainConfirmModal(trainSchedule: TrainSchedule) {
        _uiState.value = _uiState.value.copy(
            showConfirmModal = true,
            selectedTrain = trainSchedule
        )
    }
    
    fun hideConfirmModal() {
        _uiState.value = _uiState.value.copy(
            showConfirmModal = false,
            selectedTrain = null
        )
    }
    
    fun confirmTrainSelection() {
        val selectedTrain = _uiState.value.selectedTrain ?: return
        
        hideConfirmModal()
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCreatingPlan = true,
                planCreationError = null,
                planCreationSuccess = false
            )
            
            val trainType = if (selectedTrain.trainGradeName.contains("KTX", ignoreCase = true)) {
                "KTX"
            } else {
                "GENERAL"
            }
            
            val trainPlanCreate = TrainPlanCreate(
                scheduleId = _uiState.value.scheduleId,
                trainType = trainType,
                startStationId = _uiState.value.startStationId,
                endStationId = _uiState.value.endStationId,
                departTime = selectedTrain.depPlanTime,
                arriveTime = selectedTrain.arrPlanTime
            )
            
            createTrainPlanUseCase(trainPlanCreate).fold(
                onSuccess = { planId ->
                    Log.d("TrainPick", "기차 계획 생성 성공: planId=$planId")
                    _uiState.value = _uiState.value.copy(
                        isCreatingPlan = false,
                        planCreationSuccess = true
                    )
                },
                onFailure = { throwable ->
                    Log.e("TrainPick", "기차 계획 생성 실패", throwable)
                    _uiState.value = _uiState.value.copy(
                        isCreatingPlan = false,
                        planCreationError = throwable.message ?: "기차 계획 생성에 실패했습니다."
                    )
                }
            )
        }
    }

    fun refreshTrainList() {
        loadTrainSchedules()
    }
    
    fun clearPlanCreationState() {
        _uiState.value = _uiState.value.copy(
            planCreationSuccess = false,
            planCreationError = null
        )
    }
}