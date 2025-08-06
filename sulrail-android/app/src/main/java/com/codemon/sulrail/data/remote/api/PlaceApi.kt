package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailResponseDTO
import retrofit2.http.GET
import retrofit2.http.Path

interface PlaceApi {

    @GET("/place/{place-id}")
    suspend fun getPlaceDetail(
        @Path("place-id") placeId: Long
    ): PlaceDetailResponseDTO
}