package com.codemon.sulrail.presentation.ui.screen.place

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.usecase.place.GetPlaceDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    private val getPlaceDetailUseCase: GetPlaceDetailUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceDetailUiState())
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()

    private val placeId: Long = savedStateHandle.get<Long>("placeId") ?: 0L
    
    init {
        initializeDummyData()
        loadPlaceDetail(placeId)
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
        
        val dummyReviews = listOf(
            Review(
                id = "1",
                userName = "맛집탐험가",
                rating = 4.5f,
                content = "정말 맛있어요! 김치찌개가 특히 맛있었습니다. 다음에 또 올게요.",
                date = "2024-01-15",
                images = listOf()
            ),
            Review(
                id = "2", 
                userName = "음식러버",
                rating = 5.0f,
                content = "분위기도 좋고 음식도 맛있어요. 친구들과 오기 좋은 곳입니다.",
                date = "2024-01-10",
                images = listOf()
            ),
            Review(
                id = "3",
                userName = "미식가123",
                rating = 4.0f,
                content = "가격대비 좋은 음식점이에요. 양도 많고 맛도 괜찮습니다.",
                date = "2024-01-05",
                images = listOf()
            ),
            Review(
                id = "4",
                userName = "맛있는하루",
                rating = 4.8f,
                content = "사장님이 정말 친절하시고 음식도 빨리 나와요. 추천합니다!",
                date = "2024-01-01",
                images = listOf()
            ),
            Review(
                id = "5",
                userName = "행복한식사",
                rating = 4.2f,
                content = "깔끔하고 맛있어요. 재방문 의사 있습니다.",
                date = "2023-12-28",
                images = listOf()
            )
        )
        
        _uiState.value = _uiState.value.copy(
            menuItems = dummyMenuItems,
            reviews = dummyReviews,
            averageRating = 4.5f,
            reviewCount = dummyReviews.size,
            likeCount = 127
        )
    }
    
    private fun loadPlaceDetail(placeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                getPlaceDetailUseCase(placeId).fold(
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