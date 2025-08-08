package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.place.response.PlaceCategoryGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceGetResponseDTO
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface PlaceApi {

    @GET("/place/{place-id}")
    suspend fun getPlaceDetail(
        @Path("place-id") placeId: Long
    ): PlaceDetailGetResponseDTO

    @GET("/place/search")
    suspend fun getPlaces(
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): PlaceGetResponseDTO

    @GET("/place/category")
    suspend fun getPlaceCategories(): PlaceCategoryGetResponseDTO
}