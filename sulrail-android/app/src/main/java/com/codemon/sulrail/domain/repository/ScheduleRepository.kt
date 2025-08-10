package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate

interface ScheduleRepository {
    // 기존 메서드들
    suspend fun getCurrentSchedules(memberId: Long): List<ScheduleWithDetails>
    suspend fun getAiRecommendedCourses(): List<AiRecommendedCourse>
    suspend fun getScheduleById(scheduleId: Long): Schedule?
    suspend fun getSchedules(filter: ScheduleSearchFilter): Result<List<Schedule>>
    suspend fun getScheduleDetail(scheduleId: Long): Result<Schedule>
    
    // API 연동을 위한 새로운 메서드들
    suspend fun createSchedule(title: String, startDate: String, endDate: String): Result<Long>
    suspend fun deleteSchedule(scheduleId: Long): Result<Unit>
    suspend fun createPlacePlan(placePlanCreate: PlacePlanCreate): Result<Long>
    suspend fun updatePlacePlan(placePlanUpdate: PlacePlanUpdate): Result<Unit>
    suspend fun createTrainPlan(trainPlanCreate: TrainPlanCreate): Result<Long>
    suspend fun createCustomPlan(customPlanCreate: CustomPlanCreate): Result<Long>
    suspend fun updatePlanSequence(planSequenceUpdate: PlanSequenceUpdate): Result<Unit>
    suspend fun deletePlan(planId: Long): Result<Unit>
}