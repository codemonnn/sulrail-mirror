package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.place.request.PlaceSearchRequestDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceCategoryGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceGetResponseDTO
import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter

object PlaceMapper {

    fun PlaceDetailGetResponseDTO.toEntity(): PlaceDetail {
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

    fun PlaceGetResponseDTO.toEntity(): List<PlaceDetail> {
        return places.map { place ->
            PlaceDetail(
                placeId = place.placeId,
                category = place.firstCategory,
                name = place.name,
                image = place.image,
                streetAddress = place.streetAddress,
                lotAddress = place.lotAddress,
                startTime = null,
                endTime = null,
                latitude = place.latitude ?: 0.0,
                longitude = place.longitude ?: 0.0
            )
        }
    }

    fun PlaceSearchFilter.toDTO(): PlaceSearchRequestDTO {
        return PlaceSearchRequestDTO(
            keyword = keyword,
            firstCategoryId = firstCategoryId,
            code = code,
            size = size,
            lastPlaceId = lastPlaceId
        )
    }

    fun PlaceSearchRequestDTO.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()

        keyword.let { map["keyword"] = it }
        firstCategoryId?.let { map["firstCategoryId"] = it }
        code?.let { map["code"] = it }
        size?.let { map["size"] = it }
        lastPlaceId?.let { map["lastPlaceId"] = it }

        return map
    }

    fun PlaceCategoryGetResponseDTO.toEntity(): List<PlaceCategory> {
        return categories.map { category ->
            PlaceCategory(
                placeCategoryId = category.placeCategoryId,
                name = category.name
            )
        }
    }
}