package com.codemon.sulrail.presentation.ui.screen.train

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrainAiRecommendationViewModel @Inject constructor(
    private val getScheduleDetailUseCase: GetScheduleDetailUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TrainAiRecommendationUiState(
        scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L
    ))
    val uiState: StateFlow<TrainAiRecommendationUiState> = _uiState.asStateFlow()

    init {
        loadSchedule()
    }
    
    private fun loadSchedule() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            getScheduleDetailUseCase(uiState.value.scheduleId)
                .onSuccess { schedule ->
                    val sortedPlans = schedule.plans?.sortedWith(
                        compareBy<Plan> { it.date }.thenBy { it.startTime }
                    ) ?: emptyList()
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        plans = sortedPlans
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "일정을 불러오는데 실패했습니다."
                    )
                }
        }
    }
    
    fun selectPlan(planId: Long) {
        val currentSelectedId = _uiState.value.selectedPlanId
        _uiState.value = _uiState.value.copy(
            selectedPlanId = if (currentSelectedId == planId) null else planId
        )
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}