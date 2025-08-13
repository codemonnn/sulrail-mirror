package com.codemon.sulrail.domain.entity.place

import com.google.android.gms.maps.model.LatLng

data class PlaceCardDetail(
    val placeDetail: PlaceDetail,
    val categoryType: PlaceCategoryType,
    val displayAddress: String,
    val position: LatLng,
    val tags: List<String>,
    val operatingHours: String?,
//    val rating: Double?,
//    val reviewCnt: Double?
)
