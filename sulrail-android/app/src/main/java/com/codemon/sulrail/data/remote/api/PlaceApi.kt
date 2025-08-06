package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.place.request.PlaceSearchRequestDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceGetResponseDTO
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path

interface PlaceApi {

    @GET("/place/{place-id}")
    suspend fun getPlaceDetail(
        @Path("place-id") placeId: Long
    ): PlaceDetailGetResponseDTO

    @GET("/place/search")
    suspend fun getPlaces(
        @Body placeSearchRequestDTO: PlaceSearchRequestDTO
    ): PlaceGetResponseDTO
}