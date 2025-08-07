package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter

interface PlaceRepository {
    suspend fun getPlaceDetail(placeId: Long): Result<PlaceDetail>
    suspend fun getPlaces(filter: PlaceSearchFilter): Result<List<PlaceDetail>>
    suspend fun getPlaceCategories(): Result<List<PlaceCategory>>
}