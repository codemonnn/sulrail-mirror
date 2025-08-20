package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.train.response.TrainGetResponseDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainRecommendResponseDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainScheduleGetResponseDTO
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface TrainApi {

    @GET("/train/station")
    suspend fun getStations(): TrainGetResponseDTO

    @GET("/train/route")
    suspend fun getTrainSchedule(
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): TrainScheduleGetResponseDTO

    @GET("/train/recommend")
    suspend fun getTrainRecommendations(
        @Query("planId") planId: Long
    ): TrainRecommendResponseDTO
}