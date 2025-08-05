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
import javax.inject.Inject

@HiltViewModel
class PlaceSearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
    // TODO-jh: Repository 의존성 추가 예정
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlaceSearchUiState())
    val uiState: StateFlow<PlaceSearchUiState> = _uiState.asStateFlow()
    
    fun updateSearchText(text: String) {
        _uiState.value = _uiState.value.copy(searchText = text)
    }
    
    fun searchPlaces(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isSearching = true,
                errorMessage = null
            )
            
            try {
                // TODO-jh: 실제 검색 로직 구현 예정
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSearching = false
                )
            } catch (e: Exception) {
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
            isSearching = false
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
    
    fun selectCategory(category: PlaceCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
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
}