package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.entity.schedule.MateScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleAiCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleGuest
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate

interface ScheduleRepository {
    // API 연동 메서드들
    suspend fun getSchedules(filter: ScheduleSearchFilter): Result<List<Schedule>>
    suspend fun getScheduleDetail(scheduleId: Long): Result<Schedule>
    suspend fun createSchedule(scheduleCreate: ScheduleCreate): Result<Long>
    suspend fun deleteSchedule(scheduleId: Long): Result<Unit>
    suspend fun createPlacePlan(placePlanCreate: PlacePlanCreate): Result<Long>
    suspend fun updatePlacePlan(placePlanUpdate: PlacePlanUpdate): Result<Unit>
    suspend fun createTrainPlan(trainPlanCreate: TrainPlanCreate): Result<Long>
    suspend fun createCustomPlan(customPlanCreate: CustomPlanCreate): Result<Long>
    suspend fun updatePlanSequence(planSequenceUpdate: PlanSequenceUpdate): Result<Unit>
    suspend fun deletePlan(planId: Long): Result<Unit>
    suspend fun createAiSchedule(scheduleAiCreate: ScheduleAiCreate): Result<String>
    suspend fun getAiScheduleDetail(aiCreatedId: String): Result<Schedule>
    suspend fun recreateAiSchedule(aiCreatedId: String): Result<String>
    suspend fun confirmAiSchedule(aiCreatedId: String): Result<Long>
    suspend fun createMateSchedule(mateScheduleCreate: MateScheduleCreate): Result<Unit>
    suspend fun getScheduleGuest(scheduleGuest: ScheduleGuest): Result<List<com.codemon.sulrail.domain.entity.mate.MateGuest>>
    suspend fun getClosestSchedule(): Result<ClosestSchedule?>
    
    // TODO: 나중에 실제 AI 추천 API 연결 시 구현
    // suspend fun getAiRecommendedCourses(): Result<List<AiRecommendedCourse>>
}