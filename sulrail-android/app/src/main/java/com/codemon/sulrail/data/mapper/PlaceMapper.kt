package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailResponseDTO
import com.codemon.sulrail.domain.entity.place.PlaceDetail

object PlaceMapper {

    fun PlaceDetailResponseDTO.toEntity() : PlaceDetail {
        return PlaceDetail(
            placeId = place.placeId,
            category = placeCategory.name,
            name = place.name,
            image = place.image,
            streetAddress = place.streetAddress,
            lotAddress = place.lotAddress,
            startTime = place.startTime,
            endTime = place.endTime,
            latitude = place.latitude,
            longitude = place.longitude
        )
    }
}