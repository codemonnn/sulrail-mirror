package com.codemon.sulrail.presentation.ui.screen.train

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.train.TrainRecommendation
import com.codemon.sulrail.domain.usecase.train.GetTrainRecommendationsUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreateTrainPlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrainRecommendationResultViewModel @Inject constructor(
    private val getTrainRecommendationsUseCase: GetTrainRecommendationsUseCase,
    private val createTrainPlanUseCase: CreateTrainPlanUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(
        TrainRecommendationResultUiState(
            scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L,
            planId = savedStateHandle.get<Long>("planId") ?: 0L
        )
    )
    val uiState: StateFlow<TrainRecommendationResultUiState> = _uiState.asStateFlow()

    init {
        loadTrainRecommendations()
    }
    
    private fun loadTrainRecommendations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            getTrainRecommendationsUseCase(uiState.value.planId)
                .onSuccess { recommendations ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        trainRecommendations = recommendations
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "기차 추천을 불러오는데 실패했습니다."
                    )
                }
        }
    }
    
    fun selectTrainRecommendation(recommendation: TrainRecommendation) {
        val currentSelected = _uiState.value.selectedTrainRecommendation
        _uiState.value = _uiState.value.copy(
            selectedTrainRecommendation = if (currentSelected == recommendation) null else recommendation
        )
    }
    
    fun addTrainToSchedule(onSuccess: () -> Unit) {
        val selectedRecommendation = _uiState.value.selectedTrainRecommendation ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreatingPlan = true, errorMessage = null)

            val trainType = if (selectedRecommendation.trainGradeName.contains("KTX", ignoreCase = true)) {
                "KTX"
            } else {
                "GENERAL"
            }
            
            val trainPlanCreate = TrainPlanCreate(
                scheduleId = _uiState.value.scheduleId,
                trainType = trainType,
                startStationId = selectedRecommendation.depStationId,
                endStationId = selectedRecommendation.arrStationId,
                departTime = selectedRecommendation.depPlanTime,
                arriveTime = selectedRecommendation.arrPlanTime
            )
            
            createTrainPlanUseCase(trainPlanCreate)
                .onSuccess { planId ->
                    _uiState.value = _uiState.value.copy(isCreatingPlan = false)
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isCreatingPlan = false,
                        errorMessage = error.message ?: "기차 일정 추가에 실패했습니다."
                    )
                }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}