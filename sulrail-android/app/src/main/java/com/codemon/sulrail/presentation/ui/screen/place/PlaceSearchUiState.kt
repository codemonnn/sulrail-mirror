package com.codemon.sulrail.presentation.ui.screen.place

import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.google.android.gms.maps.model.LatLng

data class PlaceSearchUiState(
    val searchText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearching: Boolean = false,
    val selectedCategory: PlaceCategory = PlaceCategory.ALL,
    val places: List<Place> = emptyList(),
    val mapState: MapState? = null,
    val markers: List<TravelMarker> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val focusedPlaceIndex: Int = 0,
    val hasSearched: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true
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

fun PlaceDetail.toPlace(): Place {
    val placeCategory = when (this.category.lowercase()) {
        "음식점", "restaurant" -> PlaceCategory.RESTAURANT
        "명소", "attraction" -> PlaceCategory.ATTRACTION
        "숙소", "accommodation" -> PlaceCategory.ACCOMMODATION
        else -> PlaceCategory.ALL
    }
    
    val address = this.streetAddress ?: this.lotAddress ?: ""
    
    return Place(
        id = this.placeId.toString(),
        name = this.name,
        address = address,
        category = placeCategory,
        imageUrl = this.image,
        tags = listOf(this.category),
        rating = null,
        reviewCount = 0,
        distance = null,
        position = LatLng(this.latitude, this.longitude)
    )
}

