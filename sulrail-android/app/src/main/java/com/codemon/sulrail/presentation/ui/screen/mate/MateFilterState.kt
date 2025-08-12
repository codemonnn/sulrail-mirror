package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.entity.region.Region
import com.codemon.sulrail.domain.entity.region.Sido
import com.codemon.sulrail.domain.entity.region.Sigungu
import com.codemon.sulrail.presentation.ui.component.DateRange
import java.time.LocalDate

data class MateFilterState(
    // 여행 기간
    val dateRange: DateRange = DateRange(),
    val isDatePickerVisible: Boolean = false,
    
    // 여행 지역
    val regions: Region? = null,
    val selectedRegionCodes: List<String> = emptyList(),
    val selectedRegionNames: List<String> = emptyList(),
    
    // 예상 경비
    val minBudget: String = "",
    val maxBudget: String = "",
    
    // 여행 스타일
    val selectedTravelStyles: Set<TravelStyle> = emptySet(),
    
    // 성별
    val selectedGenders: Set<GenderFilter> = emptySet(),
    
    // 연령대
    val minAge: String = "",
    val maxAge: String = "",
    
    // 로딩 상태
    val isLoadingRegions: Boolean = false,
    val errorMessage: String? = null
)

data class SelectedRegion(
    val code: String,
    val name: String
)