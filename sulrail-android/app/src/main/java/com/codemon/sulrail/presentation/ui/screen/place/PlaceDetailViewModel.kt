package com.codemon.sulrail.presentation.ui.screen.place

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter
import com.codemon.sulrail.domain.usecase.place.GetPlaceDetailUseCase
import com.codemon.sulrail.domain.usecase.place.GetPlaceReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    private val getPlaceDetailUseCase: GetPlaceDetailUseCase,
    private val getPlaceReviewUseCase: GetPlaceReviewUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceDetailUiState(
        placeId = savedStateHandle.get<Long>("placeId") ?: 0L
    ))
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()
    
    init {
        initializeDummyData()
        loadPlaceDetail()
        loadPlaceReviews()
    }
    
    private fun initializeDummyData() {
        val dummyMenuItems = listOf(
            MenuItem("김치찌개", 8000),
            MenuItem("된장찌개", 7500),
            MenuItem("부대찌개", 9000),
            MenuItem("비빔밥", 8500),
            MenuItem("불고기", 12000),
            MenuItem("제육볶음", 10000),
            MenuItem("생선구이", 11000),
            MenuItem("닭갈비", 10500),
            MenuItem("냉면", 7000),
            MenuItem("칼국수", 6500)
        )
        
        _uiState.value = _uiState.value.copy(
            menuItems = dummyMenuItems,
            averageRating = 4.5f,
            likeCount = 127
        )
    }
    
    private fun loadPlaceDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                getPlaceDetailUseCase(uiState.value.placeId).fold(
                    onSuccess = { placeDetail ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            placeDetail = placeDetail
                        )
                    },
                    onFailure = { throwable ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "장소 상세 정보를 불러오는 중 오류가 발생했습니다."
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "장소 상세 정보를 불러오는 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    private fun loadPlaceReviews() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingReviews = true,
                reviewsErrorMessage = null
            )
            
            try {
                val filter = ReviewSearchFilter(
                    placeId = uiState.value.placeId,
                    lastLike = null,
                    lastCreatedAt = null,
                    sort = null
                )
                
                getPlaceReviewUseCase(filter).fold(
                    onSuccess = { reviews ->
                        _uiState.value = _uiState.value.copy(
                            isLoadingReviews = false,
                            reviews = reviews,
                            reviewCount = reviews.size,
                            averageRating = if (reviews.isNotEmpty()) {
                                reviews.map { it.rating }.average().toFloat()
                            } else {
                                0f
                            }
                        )
                    },
                    onFailure = { throwable ->
                        _uiState.value = _uiState.value.copy(
                            isLoadingReviews = false,
                            reviewsErrorMessage = throwable.message ?: "리뷰를 불러오는 중 오류가 발생했습니다."
                        )
                        Log.d("리뷰 조회 실패", "loadPlaceDetail: ${throwable.message}")
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingReviews = false,
                    reviewsErrorMessage = e.message ?: "리뷰를 불러오는 중 오류가 발생했습니다."
                )
                Log.d("리뷰 조회 실패", "loadPlaceDetail: ${e.message}")
            }
        }
    }

    fun refreshReviews() {
        loadPlaceReviews()
    }
    
    fun selectTab(tab: PlaceDetailTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
    
    fun toggleLike() {
        viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val newLikedState = !currentState.isLiked
                val newLikeCount = if (newLikedState) {
                    currentState.likeCount + 1
                } else {
                    (currentState.likeCount - 1).coerceAtLeast(0)
                }
                
                _uiState.value = currentState.copy(
                    isLiked = newLikedState,
                    likeCount = newLikeCount
                )
                
                // TODO-jh: 실제 좋아요 API 호출 구현 예정
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "좋아요 처리 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    fun toggleShowAllMenus() {
        _uiState.value = _uiState.value.copy(showAllMenus = !_uiState.value.showAllMenus)
    }
    
    fun toggleShowAllReviews() {
        _uiState.value = _uiState.value.copy(showAllReviews = !_uiState.value.showAllReviews)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun clearReviewError() {
        _uiState.value = _uiState.value.copy(reviewsErrorMessage = null)
    }
}