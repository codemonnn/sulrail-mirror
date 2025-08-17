package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.CommonResponse
import com.codemon.sulrail.data.remote.dto.place.response.PlaceAiRecommendGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceCategoryGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceReviewGetResponseDTO
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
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

    @GET("/place/{place-id}/review")
    suspend fun getPlaceReviews(
        @Path("place-id") placeId: Long,
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): PlaceReviewGetResponseDTO

    @POST("/place/review/{review-id}/recommend")
    suspend fun recommendReview(
        @Path("review-id") reviewId: Long
    ): CommonResponse

    @DELETE("/place/review/{review-id}/recommend")
    suspend fun deleteRecommendReview(
        @Path("review-id") reviewId: Long
    ): CommonResponse

    @GET("/place/ai-recommend")
    suspend fun getAiRecommendPlaces(
        @Query("schedule-id") scheduleId: Long,
        @Query("date") date: String
    ): PlaceAiRecommendGetResponseDTO
}