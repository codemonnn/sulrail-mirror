package com.codemon.sulrail.presentation.ui.screen.mate

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.usecase.mate.CreateMateRecruitmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateRecruitmentCreateViewModel @Inject constructor(
    private val createMateRecruitmentUseCase: CreateMateRecruitmentUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateRecruitmentCreateUiState())
    val uiState: StateFlow<MateRecruitmentCreateUiState> = _uiState.asStateFlow()

    init {
        val scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L
        val startPlanId = savedStateHandle.get<Long>("startPlanId") ?: 0L
        val endPlanId = savedStateHandle.get<Long>("endPlanId") ?: 0L

        Log.d("MateRecruitmentCreateViewModel", "scheduleId: ${scheduleId} ")
        
        _uiState.update {
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(
                    startPlanId = startPlanId,
                    endPlanId = endPlanId
                )
            )
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { 
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(title = title),
                validationError = null
            ) 
        }
    }

    fun updateContent(content: String) {
        _uiState.update { 
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(content = content),
                validationError = null
            ) 
        }
    }

    fun updateMaximumPeople(people: String) {
        _uiState.update { 
            it.copy(
                maximumPeopleText = people,
                mateRecruitment = it.mateRecruitment.copy(
                    maximumPeople = people.toShortOrNull()
                )
            ) 
        }
    }

    fun updateBudget(budget: String) {
        _uiState.update { 
            it.copy(
                budgetText = budget,
                mateRecruitment = it.mateRecruitment.copy(
                    budget = budget.toIntOrNull()
                )
            ) 
        }
    }

    fun selectGenderFilter(genderFilter: GenderFilter) {
        _uiState.update { 
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(genderFilter = genderFilter)
            ) 
        }
    }

    fun updateAgeRange(minAge: Int, maxAge: Int) {
        _uiState.update { 
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(
                    minimumAgeFilter = minAge.toShort(),
                    maximumAgeFilter = maxAge.toShort()
                )
            ) 
        }
    }

    fun selectTravelStyle(style: TravelStyle) {
        _uiState.update { 
            it.copy(
                mateRecruitment = it.mateRecruitment.copy(style = style)
            ) 
        }
    }

    fun createMateRecruitment() {
        val currentState = _uiState.value

        // 유효성 검증
        if (!currentState.mateRecruitment.isValid) {
            _uiState.update { 
                it.copy(validationError = "제목과 상세 설명을 입력해주세요") 
            }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null, validationError = null) }

                val result = createMateRecruitmentUseCase(currentState.mateRecruitment)

                result.fold(
                    onSuccess = {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                isCreateComplete = true
                            ) 
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "모집글 작성에 실패했습니다"
                            ) 
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "알 수 없는 오류가 발생했습니다"
                    ) 
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearValidationError() {
        _uiState.update { it.copy(validationError = null) }
    }
}