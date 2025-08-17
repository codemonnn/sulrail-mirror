package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.entity.mate.MateReviewCreate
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
        val currentState = _uiState.value
        val currentMate = currentState.currentTeammate ?: return
        
        val updatedReviewData = currentState.reviewDataMap[currentMate.id]?.copy(
            selectedFeeling = feeling
        ) ?: ReviewData(selectedFeeling = feeling)
        
        _uiState.update { 
            it.copy(
                selectedFeeling = feeling,
                reviewDataMap = it.reviewDataMap + (currentMate.id to updatedReviewData),
                validationError = null
            ) 
        }
    }

    fun updateReviewText(text: String) {
        val currentState = _uiState.value
        val currentMate = currentState.currentTeammate ?: return
        
        val updatedReviewData = currentState.reviewDataMap[currentMate.id]?.copy(
            reviewText = text
        ) ?: ReviewData(reviewText = text)
        
        _uiState.update { 
            it.copy(
                reviewText = text,
                reviewDataMap = it.reviewDataMap + (currentMate.id to updatedReviewData)
            ) 
        }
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

        if (currentState.hasNextTeammate) {
            // 다음 동행인으로 이동하면서 저장된 데이터 불러오기
            val nextMateIndex = currentState.currentMateIndex + 1
            val nextMate = currentState.mates.getOrNull(nextMateIndex)
            val nextReviewData = nextMate?.let { currentState.reviewDataMap[it.id] }
            
            _uiState.update {
                it.copy(
                    currentMateIndex = nextMateIndex,
                    selectedFeeling = nextReviewData?.selectedFeeling,
                    reviewText = nextReviewData?.reviewText ?: ""
                )
            }
            return true
        } else {
            // 마지막 동행인이면 모든 리뷰 한번에 제출
            submitAllReviews()
            return false
        }
    }

    private fun submitAllReviews() {
        val currentState = _uiState.value
        
        if (!currentState.canSubmitAllReviews) {
            _uiState.update { 
                it.copy(validationError = "모든 동행인에 대한 평가를 완료해주세요")
            }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                val mateReviews = currentState.mates.mapNotNull { mate ->
                    val reviewData = currentState.reviewDataMap[mate.id]
                    if (reviewData?.selectedFeeling != null) {
                        MateReview(
                            userId = mate.id,
                            rating = when (reviewData.selectedFeeling) {
                                ReviewFeeling.GOOD -> 3
                                ReviewFeeling.NORMAL -> 2
                                ReviewFeeling.BAD -> 1
                            },
                            comment = reviewData.reviewText.takeIf { it.isNotBlank() }
                        )
                    } else null
                }
                
                val mateReviewCreate = MateReviewCreate(
                    mateRecruitmentId = currentState.mateRecruitmentId,
                    mateReview = mateReviews
                )

                val result = submitMateReviewUseCase(mateReviewCreate)
                
                result.fold(
                    onSuccess = {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                isReviewComplete = true
                            ) 
                        }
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
            val previousMateIndex = currentState.currentMateIndex - 1
            val previousMate = currentState.mates.getOrNull(previousMateIndex)
            val previousReviewData = previousMate?.let { currentState.reviewDataMap[it.id] }
            
            _uiState.update {
                it.copy(
                    currentMateIndex = previousMateIndex,
                    selectedFeeling = previousReviewData?.selectedFeeling,
                    reviewText = previousReviewData?.reviewText ?: ""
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