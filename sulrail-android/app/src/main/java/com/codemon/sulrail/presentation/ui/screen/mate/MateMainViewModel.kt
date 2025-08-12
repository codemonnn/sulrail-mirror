package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.entity.region.Sido
import com.codemon.sulrail.domain.entity.region.Sigungu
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
class MateViewModel @Inject constructor(
    private val getMateRecruitmentListUseCase: GetMateRecruitmentListUseCase,
    private val createBookmarkUseCase: CreateBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase,
    private val getRegionsUseCase: GetRegionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateMainUiState())
    val uiState: StateFlow<MateMainUiState> = _uiState.asStateFlow()
    
    private val _filterState = MutableStateFlow(MateFilterState())
    val filterState: StateFlow<MateFilterState> = _filterState.asStateFlow()

    init {
        // 초기 데이터 로드
        loadMateRecruitments()
        // 지역 정보 로드
        loadRegions()
    }

    // 에러 메시지 초기화
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 동행목록 조회
    fun loadMateRecruitments() {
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
                        recruitments = response,
//                        hasNext = hasNext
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

    // 북마크 토글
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

    // ==== 필터 관련 함수들 ====
    
    private fun loadRegions() {
        println("DEBUG: loadRegions 시작")
        viewModelScope.launch {
            _filterState.value = _filterState.value.copy(isLoadingRegions = true)
            
            getRegionsUseCase()
                .onSuccess { regions ->
                    println("DEBUG: 지역 데이터 로드 성공 - 시/도 개수: ${regions.sds.size}")
                    regions.sds.take(3).forEach { sido ->
                        println("DEBUG: 시/도: ${sido.sdName}, 시/군/구 개수: ${sido.sggs.size}")
                    }
                    _filterState.value = _filterState.value.copy(
                        isLoadingRegions = false,
                        regions = regions
                    )
                    println("DEBUG: 필터 상태 업데이트 완료")
                }
                .onFailure { error ->
                    println("DEBUG: 지역 데이터 로드 실패 - ${error.message}")
                    _filterState.value = _filterState.value.copy(
                        isLoadingRegions = false,
                        errorMessage = "지역 정보를 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }
    
    // 날짜 선택기 표시/숨김
    fun showDatePicker() {
        _filterState.value = _filterState.value.copy(isDatePickerVisible = true)
    }
    
    fun hideDatePicker() {
        _filterState.value = _filterState.value.copy(isDatePickerVisible = false)
    }
    
    // 날짜 범위 선택
    fun selectDateRange(dateRange: DateRange) {
        _filterState.value = _filterState.value.copy(dateRange = dateRange)
        // hideDatePicker() 제거 - 확인 버튼에서만 모달 닫기
    }
    
    // 지역 추가
    fun addSelectedRegion(regionCode: String, regionName: String) {
        val currentState = _filterState.value
        
        // 이미 선택된 지역이 아닌 경우에만 추가
        if (!currentState.selectedRegionCodes.contains(regionCode)) {
            _filterState.value = _filterState.value.copy(
                selectedRegionCodes = currentState.selectedRegionCodes + regionCode,
                selectedRegionNames = currentState.selectedRegionNames + regionName
            )
            println("DEBUG: 지역 추가됨 - $regionName ($regionCode)")
        } else {
            println("DEBUG: 이미 선택된 지역입니다 - $regionName")
        }
    }
    
    // 선택된 지역 제거
    fun removeSelectedRegion(index: Int) {
        val currentState = _filterState.value
        _filterState.value = _filterState.value.copy(
            selectedRegionCodes = currentState.selectedRegionCodes.toMutableList().apply { removeAt(index) },
            selectedRegionNames = currentState.selectedRegionNames.toMutableList().apply { removeAt(index) }
        )
    }
    
    // 예산 입력
    fun updateMinBudget(budget: String) {
        _filterState.value = _filterState.value.copy(minBudget = budget)
    }
    
    fun updateMaxBudget(budget: String) {
        _filterState.value = _filterState.value.copy(maxBudget = budget)
    }
    
    // 나이 입력
    fun updateMinAge(age: String) {
        _filterState.value = _filterState.value.copy(minAge = age)
    }
    
    fun updateMaxAge(age: String) {
        _filterState.value = _filterState.value.copy(maxAge = age)
    }
    
    // 여행 스타일 토글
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
    
    // 성별 토글
    fun toggleGender(gender: GenderFilter) {
        val currentGenders = _filterState.value.selectedGenders
        _filterState.value = _filterState.value.copy(
            selectedGenders = if (currentGenders.contains(gender)) {
                currentGenders - gender
            } else {
                currentGenders + gender
            }
        )
    }
    
    // 필터 적용
    fun applyFilter() {
        val filterState = _filterState.value
        
        val filterEntity = MateRecruitmentSearchFilter(
            start = filterState.dateRange.startDate,
            end = filterState.dateRange.endDate,
            regionCodes = if (filterState.selectedRegionCodes.isEmpty()) null else filterState.selectedRegionCodes,
            gender = filterState.selectedGenders.firstOrNull(),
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
    
    // 필터 초기화
    fun clearFilter() {
        _filterState.value = MateFilterState(regions = _filterState.value.regions)
        loadMateRecruitments() // 초기화 후 전체 목록 다시 로드
    }
    
    // 필터 에러 메시지 초기화
    fun clearFilterError() {
        _filterState.value = _filterState.value.copy(errorMessage = null)
    }
}
