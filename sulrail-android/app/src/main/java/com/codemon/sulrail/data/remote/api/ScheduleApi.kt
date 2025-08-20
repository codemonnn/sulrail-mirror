package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.CommonResponse
import com.codemon.sulrail.data.remote.dto.schedule.request.CustomPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.MateScheduleCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlanSequenceUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiConfirmedRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiRecreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleGuestGetRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.TrainPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.CustomPlanCreateResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.PlacePlanCreateResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleAiConfirmedResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleAiRecreateResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleClosestPlanResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleCreateResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleDetailResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleGuestGetResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.TrainPlanCreateResponseDTO
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap
import retrofit2.http.Query

interface ScheduleApi {

    // 스케줄 항목 생성
    @POST("/schedule")
    suspend fun createSchedule(
        @Body request: ScheduleCreateRequestDTO
    ): ScheduleCreateResponseDTO

    // 스케줄 항목 조회
    @GET("/schedule")
    suspend fun getSchedule(
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): ScheduleResponseDTO

    // 스케줄 항목 삭제
    @DELETE("/schedule/{scheduleId}")
    suspend fun deleteSchedule(
        @Path("scheduleId") scheduleId: Long
    ): CommonResponse
    
    // 스케줄 상세 조회
    @GET("/schedule/{scheduleId}")
    suspend fun getScheduleDetail(
        @Path("scheduleId") scheduleId: Long
    ): ScheduleDetailResponseDTO

    // 플레이스 플랜 생성
    @POST("/schedule/plan/place")
    suspend fun createPlacePlan(
        @Body request: PlacePlanCreateRequestDTO
    ): PlacePlanCreateResponseDTO

    // 플레이스 플랜 수정
    @PATCH("/schedule/plan/place")
    suspend fun updatePlacePlan(
        @Body request: PlacePlanUpdateRequestDTO
    ): CommonResponse

    // 기차 플랜 생성
    @POST("/schedule/plan/train")
    suspend fun createTrainPlan(
        @Body request: TrainPlanCreateRequestDTO
    ): TrainPlanCreateResponseDTO

    // 커스텀 플랜 생성
    @POST("/schedule/plan/custom")
    suspend fun createCustomPlan(
        @Body request: CustomPlanCreateRequestDTO
    ): CustomPlanCreateResponseDTO

    // 플랜 시퀀스 수정
    @PATCH("/schedule/plan/sequence")
    suspend fun updatePlanSequence(
        @Body request: PlanSequenceUpdateRequestDTO
    ): CommonResponse

    // 플랜 삭제
    @DELETE("/schedule/plan/{planId}")
    suspend fun deletePlan(
        @Path("planId") planId: Long
    ): CommonResponse

    // AI 스케줄 생성
    @POST("/schedule/ai-creation")
    suspend fun createAiSchedule(
        @Body request: ScheduleAiCreateRequestDTO
    ): ScheduleAiRecreateResponseDTO

    // 캐시된 AI 스케줄 조회
    @GET("/schedule/ai-creation/{aiCreatedId}")
    suspend fun getAiScheduleDetail(
        @Path("aiCreatedId") aiCreatedId: String
    ): ScheduleDetailResponseDTO

    // AI 스케줄 재생성
    @POST("/schedule/ai-creation/recreate")
    suspend fun recreateAiSchedule(
        @Body request: ScheduleAiRecreateRequestDTO
    ): ScheduleAiRecreateResponseDTO

    // AI 스케줄 확정
    @POST("/schedule/ai-creation/confirm")
    suspend fun confirmAiSchedule(
        @Body request: ScheduleAiConfirmedRequestDTO
    ): ScheduleAiConfirmedResponseDTO

    // 내 스케줄에 동행 추가
    @POST("/schedule/{schedule-id}/mate")
    suspend fun createMateSchedule(
        @Path("schedule-id") scheduleId: Long,
        @Body request: MateScheduleCreateRequestDTO
    ): CommonResponse

    @GET("/schedule/{schedule-id}/guest")
    suspend fun getScheduleGuest(
        @Path("schedule-id") scheduleId: Long,
        @Query("date") date: String
    ): ScheduleGuestGetResponseDTO

    @GET("/schedule/plan/closest")
    suspend fun getClosestSchedule(): ScheduleClosestPlanResponseDTO
}