package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.usecase.mate.GetMateRevieweeUseCase
import com.codemon.sulrail.domain.usecase.mate.SubmitMateReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateReviewViewModel @Inject constructor(
    private val getMateRevieweeUseCase: GetMateRevieweeUseCase,
    private val submitMateReviewUseCase: SubmitMateReviewUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateReviewUiState(
        mateRecruitmentId = savedStateHandle.get<Long>("mateRecruitmentId") ?: 0L
    ))
    val uiState: StateFlow<MateReviewUiState> = _uiState.asStateFlow()

    init {
        initializeReview()
    }

    private fun initializeReview() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                val result = getMateRevieweeUseCase(_uiState.value.mateRecruitmentId)
                
                result.fold(
                    onSuccess = { mates ->
                        _uiState.update {
                            it.copy(
                                mates = mates,
                                currentMateIndex = 0,
                                selectedFeeling = null,
                                reviewText = "",
                                isReviewComplete = false,
                                isLoading = false
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "동행인 조회에 실패했습니다"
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

    fun selectFeeling(feeling: ReviewFeeling) {
        _uiState.update { 
            it.copy(
                selectedFeeling = feeling,
                validationError = null // 감정 선택 시 유효성 검증 오류 초기화
            ) 
        }
    }

    fun updateReviewText(text: String) {
        _uiState.update { it.copy(reviewText = text) }
    }

    fun moveToNextTeammate(): Boolean {
        val currentState = _uiState.value

        if (currentState.selectedFeeling == null) {
            _uiState.update { 
                it.copy(validationError = "동행인에 대한 평가를 선택해주세요")
            }
            return false
        }

        // 유효성 검증 오류 초기화
        _uiState.update { it.copy(validationError = null) }

        saveCurrentReview()

        if (currentState.hasNextTeammate) {
            _uiState.update {
                it.copy(
                    currentMateIndex = it.currentMateIndex + 1,
                    selectedFeeling = null,
                    reviewText = ""
                )
            }
            return true
        } else {
            _uiState.update { it.copy(isReviewComplete = true) }
            return false
        }
    }

    private fun saveCurrentReview() {
        val currentState = _uiState.value
        val currentTeammate = currentState.currentTeammate
        val feeling = currentState.selectedFeeling
        val reviewText = currentState.reviewText
        
        if (currentTeammate == null) {
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                val mateReview = MateReview(
                    userId = currentTeammate.id,
                    rating = when (feeling) {
                        ReviewFeeling.GOOD -> 3
                        ReviewFeeling.NORMAL -> 2
                        ReviewFeeling.BAD -> 1
                        null -> 0
                    },
                    comment = reviewText.takeIf { it.isNotBlank() }
                )

                val result = submitMateReviewUseCase(mateReview)
                
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isLoading = false) }
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "리뷰 저장에 실패했습니다"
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

    fun moveToPreviousTeammate() {
        val currentState = _uiState.value
        
        if (currentState.currentMateIndex > 0) {
            _uiState.update {
                it.copy(
                    currentMateIndex = it.currentMateIndex - 1,
                    selectedFeeling = null,
                    reviewText = ""
                )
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