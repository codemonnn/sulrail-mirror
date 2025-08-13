package com.codemon.sulrail.presentation.ui.model.place

import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.google.android.gms.maps.model.LatLng

/**
 * UI에서 사용할 PlaceDetail 확장 데이터 모델
 * Clean Architecture의 Presentation Layer에서 사용하는 UI 전용 모델
 */
data class PlaceUiModel(
    val placeDetail: PlaceDetail,
    val categoryType: PlaceCategoryType,
    val displayAddress: String,
    val position: LatLng,
    val tags: List<String>,
    val operatingHours: String? = null,
    val rating: Float? = null,
    val reviewCount: Int = 0,
    val distance: String? = null
)