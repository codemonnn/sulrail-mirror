package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.place.PlaceDetail

interface PlaceRepository {
    suspend fun getPlaceDetail(placeId: Long): Result<PlaceDetail>
}