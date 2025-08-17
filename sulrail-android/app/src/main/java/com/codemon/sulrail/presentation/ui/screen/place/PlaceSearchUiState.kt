package com.codemon.sulrail.presentation.ui.screen.place

import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.domain.entity.place.AiRecommendation
import com.codemon.sulrail.domain.entity.region.Region

/**
 * PlaceSearch 화면의 UI 상태를 관리하는 데이터 클래스
 * Clean Architecture를 준수하여 domain entity를 직접 사용
 */
data class PlaceSearchUiState(
    val searchText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearching: Boolean = false,
    val selectedCategory: PlaceCategoryType = PlaceCategoryType.ALL,
    val availableCategories: List<PlaceCategory> = emptyList(),
    val places: List<PlaceCardDetail> = emptyList(),
    val mapState: MapState? = null,
    val markers: List<TravelMarker> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val focusedPlaceIndex: Int = 0,
    val hasSearched: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    // 지역 필터링 관련
    val region: Region? = null,
    val selectedRegionCode: String? = null,
    val selectedRegionName: String? = null,
    val isLoadingRegions: Boolean = false,
    // AI 추천 모드 관련
    val isAiRecommendMode: Boolean = false,
    val aiRecommendations: List<AiRecommendation> = emptyList(),
    val selectedAiCategory: String = "전체",
    val availableAiCategories: List<String> = emptyList()
)

