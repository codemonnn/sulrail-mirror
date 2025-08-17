package com.codemon.sulrail.presentation.ui.screen.place

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter
import com.codemon.sulrail.domain.usecase.place.GetPlaceDetailUseCase
import com.codemon.sulrail.domain.usecase.place.GetPlaceReviewUseCase
import com.codemon.sulrail.domain.usecase.place.RecommendReview
import com.codemon.sulrail.domain.usecase.place.DeleteRecommendReview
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
    private val recommendReview: RecommendReview,
    private val deleteRecommendReview: DeleteRecommendReview,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceDetailUiState(
        placeId = savedStateHandle.get<Long>("placeId") ?: 0L
    ))
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadPlaceDetail()
        loadPlaceReviews()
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
                        val menuItems = placeDetail.menus?.map { menu ->
                            MenuItem(menu.name, menu.price)
                        } ?: emptyList()
                        
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            placeDetail = placeDetail,
                            menuItems = menuItems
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
    
    fun toggleReviewRecommend(reviewId: Long) {
        viewModelScope.launch {
            try {
                val currentReviews = _uiState.value.reviews.toMutableList()
                val reviewIndex = currentReviews.indexOfFirst { it.reviewId == reviewId }
                
                if (reviewIndex == -1) return@launch
                
                val currentReview = currentReviews[reviewIndex]
                val isCurrentlyLiked = currentReview.isLiked
                
                // 낙관적 업데이트 - UI 먼저 변경
                val updatedReview = currentReview.copy(
                    isLiked = !isCurrentlyLiked,
                    likeCount = if (isCurrentlyLiked) {
                        (currentReview.likeCount - 1).coerceAtLeast(0)
                    } else {
                        currentReview.likeCount + 1
                    }
                )
                currentReviews[reviewIndex] = updatedReview
                
                _uiState.value = _uiState.value.copy(reviews = currentReviews)
                
                // API 호출
                val result = if (isCurrentlyLiked) {
                    deleteRecommendReview(reviewId)
                } else {
                    recommendReview(reviewId)
                }
                
                result.fold(
                    onSuccess = {
                        // 성공 시에는 이미 UI가 업데이트되어 있으므로 추가 작업 없음
                        Log.d("리뷰 추천", "리뷰 추천 상태 변경 성공: reviewId=$reviewId, isLiked=${!isCurrentlyLiked}")
                    },
                    onFailure = { throwable ->
                        // 실패 시 원래 상태로 롤백
                        currentReviews[reviewIndex] = currentReview
                        _uiState.value = _uiState.value.copy(
                            reviews = currentReviews,
                            errorMessage = "리뷰 추천 처리 중 오류가 발생했습니다."
                        )
                        Log.e("리뷰 추천", "리뷰 추천 실패: ${throwable.message}")
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "리뷰 추천 처리 중 오류가 발생했습니다."
                )
                Log.e("리뷰 추천", "리뷰 추천 예외: ${e.message}")
            }
        }
    }
}