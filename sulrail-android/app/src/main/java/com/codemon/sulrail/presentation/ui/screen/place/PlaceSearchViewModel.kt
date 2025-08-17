package com.codemon.sulrail.presentation.ui.screen.place

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.domain.usecase.place.GetPlaceListUseCase
import com.codemon.sulrail.domain.usecase.place.GetPlaceCategoriesUseCase
import com.codemon.sulrail.domain.usecase.place.GetAiRecommendPlacesUseCase
import com.codemon.sulrail.domain.usecase.region.GetRegionsUseCase
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.codemon.sulrail.presentation.util.PlaceUiMapper
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PlaceSearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getPlaceListUseCase: GetPlaceListUseCase,
    private val getPlaceCategoriesUseCase: GetPlaceCategoriesUseCase,
    private val getAiRecommendPlacesUseCase: GetAiRecommendPlacesUseCase,
    private val getRegionsUseCase: GetRegionsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceSearchUiState())
    val uiState: StateFlow<PlaceSearchUiState> = _uiState.asStateFlow()
    
    init {
        loadCategories()
        loadRegions()
    }
    
    /**
     * 장소 카테고리 목록 로드
     */
    private fun loadCategories() {
        viewModelScope.launch {
            getPlaceCategoriesUseCase()
                .onSuccess { categories ->
                    _uiState.value = _uiState.value.copy(availableCategories = categories)
                }
                .onFailure { exception ->
                    android.util.Log.e("PlaceSearchViewModel", "Failed to load categories: ${exception.message}", exception)
                    // 카테고리 로드 실패는 UI에 에러로 표시하지 않고 로그만 남김
                }
        }
    }
    
    /**
     * 지역 목록 로드
     */
    private fun loadRegions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingRegions = true)
            getRegionsUseCase()
                .onSuccess { region ->
                    _uiState.value = _uiState.value.copy(
                        region = region,
                        isLoadingRegions = false
                    )
                }
                .onFailure { exception ->
                    android.util.Log.e("PlaceSearchViewModel", "Failed to load regions: ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(isLoadingRegions = false)
                }
        }
    }
    
    fun updateSearchText(text: String) {
        _uiState.value = _uiState.value.copy(searchText = text)
    }
    
    fun searchPlaces(query: String) {
        if (query.isBlank()) return
        
        android.util.Log.d("PlaceSearchViewModel", "searchPlaces called with query: $query")
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isSearching = true,
                errorMessage = null,
                hasSearched = true,
                places = emptyList(),
                hasMore = true
            )
            
            try {
                val filter = PlaceSearchFilter(
                    keyword = query,
                    firstCategoryId = getSelectedCategoryId(),
                    regionCode = _uiState.value.selectedRegionCode,
                    pageSize = 20,
                    lastRelevanceScore = null,
                    lastPlaceId = null
                )
                
                android.util.Log.d("PlaceSearchViewModel", "Calling getPlaceListUseCase with filter: $filter")
                
                getPlaceListUseCase(filter)
                    .onSuccess { placeDetails ->
                        android.util.Log.d("PlaceSearchViewModel", "Success: received ${placeDetails.size} places")
                        val places = PlaceUiMapper.mapToUiModelList(placeDetails)
                        _uiState.value = _uiState.value.copy(
                            places = places,
                            isLoading = false,
                            isSearching = false,
                            hasMore = placeDetails.size == 20
                        )
                    }
                    .onFailure { exception ->
                        android.util.Log.e("PlaceSearchViewModel", "Failure: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSearching = false,
                            errorMessage = exception.message ?: "검색 중 오류가 발생했습니다."
                        )
                    }
            } catch (e: Exception) {
                android.util.Log.e("PlaceSearchViewModel", "Exception: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSearching = false,
                    errorMessage = e.message ?: "검색 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchText = "",
            errorMessage = null,
            isSearching = false,
            hasSearched = false,
            places = emptyList()
        )
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun setMapData(mapState: MapState?, markers: List<TravelMarker>, routes: List<TravelRoute>) {
        _uiState.value = _uiState.value.copy(
            mapState = mapState,
            markers = markers,
            routes = routes
        )
    }
    
    /**
     * 카테고리 선택 및 재검색
     */
    fun selectCategory(category: PlaceCategoryType) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        
        // 카테고리 변경 시 재검색
        if (_uiState.value.searchText.isNotBlank()) {
            searchPlaces(_uiState.value.searchText)
        }
    }
    
    /**
     * 선택된 카테고리에 해당하는 실제 PlaceCategory ID 반환
     */
    private fun getSelectedCategoryId(): Long? {
        val selectedCategoryType = _uiState.value.selectedCategory
        if (selectedCategoryType == PlaceCategoryType.ALL) return null
        
        // availableCategories에서 선택된 타입에 맞는 카테고리 찾기
        return _uiState.value.availableCategories.find { category ->
            PlaceCategoryType.fromString(category.name) == selectedCategoryType
        }?.placeCategoryId
    }
    
    fun updateMapState(newMapState: MapState) {
        _uiState.value = _uiState.value.copy(mapState = newMapState)
    }
    
    fun setFocusedPlace(index: Int) {
        val currentState = _uiState.value
        if (index >= 0 && index < currentState.places.size) {
            _uiState.value = currentState.copy(focusedPlaceIndex = index)
        }
    }
    
    fun focusNextPlace() {
        val currentState = _uiState.value
        val nextIndex = (currentState.focusedPlaceIndex + 1) % currentState.places.size
        setFocusedPlace(nextIndex)
    }
    
    fun focusPreviousPlace() {
        val currentState = _uiState.value
        val prevIndex = if (currentState.focusedPlaceIndex == 0) {
            currentState.places.size - 1
        } else {
            currentState.focusedPlaceIndex - 1
        }
        setFocusedPlace(prevIndex)
    }
    
    fun loadMorePlaces() {
        val currentState = _uiState.value
        if (currentState.isLoadingMore || !currentState.hasMore || currentState.searchText.isBlank()) {
            return
        }
        
        android.util.Log.d("PlaceSearchViewModel", "loadMorePlaces called")
        
        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoadingMore = true)
            
            try {
                val lastPlaceId = currentState.places.lastOrNull()?.placeDetail?.placeId
                
                val filter = PlaceSearchFilter(
                    keyword = currentState.searchText,
                    firstCategoryId = getSelectedCategoryId(),
                    regionCode = currentState.selectedRegionCode,
                    pageSize = 20,
                    lastRelevanceScore = null,
                    lastPlaceId = lastPlaceId
                )
                
                android.util.Log.d("PlaceSearchViewModel", "Loading more with filter: $filter")
                
                getPlaceListUseCase(filter)
                    .onSuccess { placeDetails ->
                        android.util.Log.d("PlaceSearchViewModel", "LoadMore success: received ${placeDetails.size} places")
                        val newPlaces = PlaceUiMapper.mapToUiModelList(placeDetails)
                        _uiState.value = _uiState.value.copy(
                            places = currentState.places + newPlaces,
                            isLoadingMore = false,
                            hasMore = placeDetails.size == 20
                        )
                    }
                    .onFailure { exception ->
                        android.util.Log.e("PlaceSearchViewModel", "LoadMore failure: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(
                            isLoadingMore = false,
                            errorMessage = exception.message ?: "더 불러오기 중 오류가 발생했습니다."
                        )
                    }
            } catch (e: Exception) {
                android.util.Log.e("PlaceSearchViewModel", "LoadMore exception: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoadingMore = false,
                    errorMessage = e.message ?: "더 불러오기 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    /**
     * 지역 선택
     */
    fun selectRegion(regionCode: String, regionName: String) {
        _uiState.value = _uiState.value.copy(
            selectedRegionCode = regionCode,
            selectedRegionName = regionName
        )
        
        // 지역 변경 시 재검색
        if (_uiState.value.searchText.isNotBlank()) {
            searchPlaces(_uiState.value.searchText)
        }
    }
    
    /**
     * 지역 필터 초기화
     */
    fun clearRegionFilter() {
        _uiState.value = _uiState.value.copy(
            selectedRegionCode = null,
            selectedRegionName = null
        )
        
        // 지역 필터 해제 시 재검색
        if (_uiState.value.searchText.isNotBlank()) {
            searchPlaces(_uiState.value.searchText)
        }
    }
    
    /**
     * AI 추천 모드 설정
     */
    fun setAiRecommendMode(isAiMode: Boolean) {
        _uiState.value = _uiState.value.copy(isAiRecommendMode = isAiMode)
    }
    
    /**
     * AI 추천 장소 로드
     */
    fun loadAiRecommendPlaces(scheduleId: Long, date: LocalDate) {
        android.util.Log.d("PlaceSearchViewModel", "loadAiRecommendPlaces called: scheduleId=$scheduleId, date=$date, isAiMode=${_uiState.value.isAiRecommendMode}")
        
        if (!_uiState.value.isAiRecommendMode) {
            android.util.Log.d("PlaceSearchViewModel", "Not in AI recommend mode, returning early")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            android.util.Log.d("PlaceSearchViewModel", "Starting AI recommendation API call")
            
            try {
                getAiRecommendPlacesUseCase(scheduleId, date)
                    .onSuccess { recommendations ->
                        android.util.Log.d("PlaceSearchViewModel", "AI recommendations success: ${recommendations.size} categories")
                        
                        val allCategories = recommendations.map { it.category }.distinct()
                        val categoriesWithAll = listOf("전체") + allCategories
                        
                        // AI 추천 데이터를 PlaceCardDetail로 변환
                        val allPlaces = recommendations.flatMap { recommendation ->
                            recommendation.places.map { place ->
                                PlaceUiMapper.mapToUiModel(place)
                            }
                        }
                        
                        android.util.Log.d("PlaceSearchViewModel", "Converted to ${allPlaces.size} places")
                        android.util.Log.d("PlaceSearchViewModel", "Categories: $categoriesWithAll")
                        
                        _uiState.value = _uiState.value.copy(
                            aiRecommendations = recommendations,
                            availableAiCategories = categoriesWithAll,
                            places = allPlaces,
                            isLoading = false,
                            hasSearched = true
                        )
                    }
                    .onFailure { exception ->
                        android.util.Log.e("PlaceSearchViewModel", "AI recommendations failure: ${exception.message}", exception)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "AI 추천을 불러오는 중 오류가 발생했습니다."
                        )
                    }
            } catch (e: Exception) {
                android.util.Log.e("PlaceSearchViewModel", "AI recommendations exception: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "AI 추천을 불러오는 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    /**
     * AI 추천 카테고리 선택
     */
    fun selectAiCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedAiCategory = category)
        
        // 카테고리에 따라 장소 필터링
        val filteredPlaces = if (category == "전체") {
            _uiState.value.aiRecommendations.flatMap { recommendation ->
                recommendation.places.map { place ->
                    PlaceUiMapper.mapToUiModel(place)
                }
            }
        } else {
            _uiState.value.aiRecommendations
                .filter { it.category == category }
                .flatMap { recommendation ->
                    recommendation.places.map { place ->
                        PlaceUiMapper.mapToUiModel(place)
                    }
                }
        }
        
        _uiState.value = _uiState.value.copy(places = filteredPlaces)
    }
}