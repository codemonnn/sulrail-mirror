package com.codemon.sulrail.presentation.ui.screen.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    // TODO-jh: Repository 의존성 추가 예정
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceDetailUiState())
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()
    
    fun loadPlaceDetail(placeId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                // TODO-jh: 실제 API 호출 구현 예정
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    placeId = placeId
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "장소 상세 정보를 불러오는 중 오류가 발생했습니다."
                )
            }
        }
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
}