package com.codemon.sulrail.presentation.ui.screen.place

import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.google.android.gms.maps.model.LatLng

data class PlaceSearchUiState(
    val searchText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearching: Boolean = false,
    val selectedCategory: PlaceCategory = PlaceCategory.ALL,
    val places: List<Place> = getSamplePlaces(),
    val mapState: MapState? = null,
    val markers: List<TravelMarker> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val focusedPlaceIndex: Int = 0
)

enum class PlaceCategory {
    ALL, RESTAURANT, ATTRACTION, ACCOMMODATION
}

data class Place(
    val id: String,
    val name: String,
    val address: String,
    val category: PlaceCategory,
    val imageUrl: String? = null,
    val tags: List<String> = emptyList(),
    val rating: Float? = null,
    val reviewCount: Int = 0,
    val distance: String? = null,
    val position: LatLng? = null
)

private fun getSamplePlaces() = listOf(
    Place(
        id = "1",
        name = "부산 해운대 해수욕장",
        address = "부산광역시 해운대구 해운대해변로 264",
        category = PlaceCategory.ATTRACTION,
        tags = listOf("명소"),
        rating = 4.5f,
        reviewCount = 1250,
        distance = "500m",
        position = LatLng(35.1595, 129.1600) // 해운대 해수욕장
    ),
    Place(
        id = "2",
        name = "해운대 그랜드 호텔",
        address = "부산광역시 해운대구 해운대로 570",
        category = PlaceCategory.ACCOMMODATION,
        tags = listOf("숙소"),
        rating = 4.2f,
        reviewCount = 850,
        distance = "300m",
        position = LatLng(35.1586, 129.1598) // 해운대 그랜드 호텔
    ),
    Place(
        id = "3",
        name = "밀면의 집",
        address = "부산광역시 해운대구 중동 1394-65",
        category = PlaceCategory.RESTAURANT,
        tags = listOf("음식점"),
        rating = 4.3f,
        reviewCount = 420,
        distance = "200m",
        position = LatLng(35.1610, 129.1635) // 해운대 중동
    ),
    Place(
        id = "4",
        name = "광안리 해수욕장",
        address = "부산광역시 수영구 광안해변로 219",
        category = PlaceCategory.ATTRACTION,
        tags = listOf("명소"),
        rating = 4.4f,
        reviewCount = 980,
        distance = "2.1km",
        position = LatLng(35.1532, 129.1186) // 광안리 해수욕장
    ),
    Place(
        id = "5",
        name = "부산 스테이",
        address = "부산광역시 해운대구 우동 1408",
        category = PlaceCategory.ACCOMMODATION,
        tags = listOf("숙소"),
        rating = 4.0f,
        reviewCount = 234,
        distance = "800m",
        position = LatLng(35.1622, 129.1650) // 해운대 우동
    ),
    Place(
        id = "6",
        name = "씨앤블루 카페",
        address = "부산광역시 해운대구 달맞이길 117",
        category = PlaceCategory.RESTAURANT,
        tags = listOf("음식점"),
        rating = 4.1f,
        reviewCount = 156,
        distance = "1.2km",
        position = LatLng(35.1665, 129.1807) // 달맞이고개
    )
)