package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleDetailResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleResponseDTO
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface ScheduleApi {

    // 스케줄 목록 조회
    @GET("/schedule")
    suspend fun getSchedule(
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): ScheduleResponseDTO
    
    // 스케줄 조회
    @GET("/schedule/{scheduleId}")
    suspend fun getScheduleDetail(
        @Path("scheduleId") scheduleId: Long
    ): ScheduleDetailResponseDTO
}