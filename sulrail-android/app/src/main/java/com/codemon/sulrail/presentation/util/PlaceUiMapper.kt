package com.codemon.sulrail.presentation.util

import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.google.android.gms.maps.model.LatLng

/**
 * PlaceDetail을 UI에서 사용하기 위한 확장 데이터로 변환하는 Mapper
 * Clean Architecture의 Presentation Layer에서 Domain Entity를 UI Model로 변환
 */
object PlaceUiMapper {
    
    /**
     * PlaceDetail을 UI용 PlaceCardDetail로 변환
     */
    fun mapToUiModel(placeDetail: PlaceDetail): PlaceCardDetail {
        return PlaceCardDetail(
            placeDetail = placeDetail,
            categoryType = PlaceCategoryType.fromString(placeDetail.category),
            displayAddress = placeDetail.streetAddress ?: placeDetail.lotAddress ?: "",
            position = LatLng(placeDetail.latitude, placeDetail.longitude),
            tags = listOf(placeDetail.category),
            operatingHours = formatOperatingHours(placeDetail.startTime, placeDetail.endTime)
            // rating과 reviewCnt는 현재 주석처리되어 있음
        )
    }
    
    /**
     * PlaceDetail 리스트를 PlaceCardDetail 리스트로 변환
     */
    fun mapToUiModelList(placeDetails: List<PlaceDetail>): List<PlaceCardDetail> {
        return placeDetails.map { mapToUiModel(it) }
    }
    
    /**
     * 운영시간 포맷팅
     */
    private fun formatOperatingHours(startTime: String?, endTime: String?): String? {
        return if (startTime != null && endTime != null) {
            "$startTime - $endTime"
        } else {
            null
        }
    }
}