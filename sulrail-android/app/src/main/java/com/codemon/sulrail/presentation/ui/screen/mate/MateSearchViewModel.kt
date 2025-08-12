package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.usecase.mate.CreateBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.DeleteBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentListUseCase
import com.codemon.sulrail.domain.usecase.region.GetRegionsUseCase
import com.codemon.sulrail.presentation.ui.component.DateRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateSearchViewModel @Inject constructor(
    private val getMateRecruitmentListUseCase: GetMateRecruitmentListUseCase,
    private val createBookmarkUseCase: CreateBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase,
    private val getRegionsUseCase: GetRegionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateSearchUiState())
    val uiState: StateFlow<MateSearchUiState> = _uiState.asStateFlow()
    
    private val _filterState = MutableStateFlow(MateFilterState())
    val filterState: StateFlow<MateFilterState> = _filterState.asStateFlow()

    init {
        loadMateRecruitments()
        loadRegions()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun toggleBookmarkFilter() {
        val newBookmarkOnlyState = !_uiState.value.isBookmarkOnly
        _uiState.value = _uiState.value.copy(isBookmarkOnly = newBookmarkOnlyState)
        loadMateRecruitments(isBookmarkOnly = newBookmarkOnlyState)
    }

    fun loadMateRecruitments(isBookmarkOnly: Boolean = false) {
        val filterEntity = MateRecruitmentSearchFilter(
            start = null,
            end = null,
            regionCodes = null,
            gender = null,
            minAge = null,
            maxAge = null,
            minBudget = null,
            maxBudget = null,
            styles = null,
            isBookmark = isBookmarkOnly,
            lastCreatedAt = null,
            lastDeadline = null,
            lastLeftSeat = null
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            getMateRecruitmentListUseCase(filterEntity)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        recruitments = response
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "동행 목록을 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }

    fun toggleBookmark(recruitmentId: Long) {
        val currentRecruitment = _uiState.value.recruitments.find { it.mateRecruitmentId == recruitmentId }
        if (currentRecruitment == null) return

        viewModelScope.launch {
            if (currentRecruitment.bookmark) {
                deleteBookmarkUseCase(recruitmentId)
                    .onSuccess {
                        updateBookmarkStatus(recruitmentId, false)
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 제거 중 오류가 발생했습니다."
                        )
                    }
            } else {
                createBookmarkUseCase(recruitmentId)
                    .onSuccess {
                        updateBookmarkStatus(recruitmentId, true)
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 추가 중 오류가 발생했습니다."
                        )
                    }
            }
        }
    }

    private fun updateBookmarkStatus(recruitmentId: Long, isBookmarked: Boolean) {
        val updatedRecruitments = _uiState.value.recruitments.map { recruitment ->
            if (recruitment.mateRecruitmentId == recruitmentId) {
                recruitment.copy(bookmark = isBookmarked)
            } else {
                recruitment
            }
        }
        _uiState.value = _uiState.value.copy(recruitments = updatedRecruitments)
    }

    // 필터 관련 함수들
    
    private fun loadRegions() {
        viewModelScope.launch {
            _filterState.value = _filterState.value.copy(isLoadingRegions = true)
            
            getRegionsUseCase()
                .onSuccess { regions ->
                    _filterState.value = _filterState.value.copy(
                        isLoadingRegions = false,
                        regions = regions
                    )
                }
                .onFailure { error ->
                    _filterState.value = _filterState.value.copy(
                        isLoadingRegions = false,
                        errorMessage = "지역 정보를 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }
    
    fun showDatePicker() {
        _filterState.value = _filterState.value.copy(isDatePickerVisible = true)
    }
    
    fun hideDatePicker() {
        _filterState.value = _filterState.value.copy(isDatePickerVisible = false)
    }
    
    fun selectDateRange(dateRange: DateRange) {
        _filterState.value = _filterState.value.copy(dateRange = dateRange)
    }
    
    fun addSelectedRegion(regionCode: String, regionName: String) {
        val currentState = _filterState.value
        
        if (!currentState.selectedRegionCodes.contains(regionCode)) {
            _filterState.value = _filterState.value.copy(
                selectedRegionCodes = currentState.selectedRegionCodes + regionCode,
                selectedRegionNames = currentState.selectedRegionNames + regionName
            )
        }
    }
    
    fun removeSelectedRegion(index: Int) {
        val currentState = _filterState.value
        _filterState.value = _filterState.value.copy(
            selectedRegionCodes = currentState.selectedRegionCodes.toMutableList().apply { removeAt(index) },
            selectedRegionNames = currentState.selectedRegionNames.toMutableList().apply { removeAt(index) }
        )
    }
    
    fun updateMinBudget(budget: String) {
        _filterState.value = _filterState.value.copy(minBudget = budget)
    }
    
    fun updateMaxBudget(budget: String) {
        _filterState.value = _filterState.value.copy(maxBudget = budget)
    }
    
    fun updateMinAge(age: String) {
        _filterState.value = _filterState.value.copy(minAge = age)
    }
    
    fun updateMaxAge(age: String) {
        _filterState.value = _filterState.value.copy(maxAge = age)
    }
    
    fun toggleTravelStyle(style: TravelStyle) {
        val currentStyles = _filterState.value.selectedTravelStyles
        _filterState.value = _filterState.value.copy(
            selectedTravelStyles = if (currentStyles.contains(style)) {
                currentStyles - style
            } else {
                currentStyles + style
            }
        )
    }
    
    fun selectGender(gender: GenderFilter) {
        val currentGender = _filterState.value.selectedGender
        _filterState.value = _filterState.value.copy(
            selectedGender = if (currentGender == gender) null else gender
        )
    }
    
    fun applyFilter() {
        val filterState = _filterState.value
        val currentUiState = _uiState.value
        
        val filterEntity = MateRecruitmentSearchFilter(
            start = filterState.dateRange.startDate,
            end = filterState.dateRange.endDate,
            regionCodes = if (filterState.selectedRegionCodes.isEmpty()) null else filterState.selectedRegionCodes,
            gender = filterState.selectedGender,
            minAge = filterState.minAge.toShortOrNull(),
            maxAge = filterState.maxAge.toShortOrNull(),
            minBudget = filterState.minBudget.toIntOrNull(),
            maxBudget = filterState.maxBudget.toIntOrNull(),
            styles = if (filterState.selectedTravelStyles.isEmpty()) null else filterState.selectedTravelStyles.toList(),
            isBookmark = false,
            lastCreatedAt = null,
            lastDeadline = null,
            lastLeftSeat = null
        )
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            getMateRecruitmentListUseCase(filterEntity)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        recruitments = response
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "동행 목록을 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }
    
    fun clearFilter() {
        _filterState.value = MateFilterState(regions = _filterState.value.regions)
        loadMateRecruitments(isBookmarkOnly = _uiState.value.isBookmarkOnly)
    }
    
    fun clearFilterError() {
        _filterState.value = _filterState.value.copy(errorMessage = null)
    }
}