package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.region.response.RegionGetResponseDTO
import retrofit2.http.GET

interface RegionApi {

    @GET("/region")
    suspend fun getRegions(): RegionGetResponseDTO
}