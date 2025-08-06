package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter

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
    suspend fun createPlacePlan(scheduleId: Long, placeId: Long, date: String, startTime: String?): Result<Long>
    suspend fun createTrainPlan(scheduleId: Long, trainType: String, departureStationId: Long, arrivalStationId: Long, departureTime: String, arrivalTime: String): Result<Long>
    suspend fun createCustomPlan(scheduleId: Long, date: String, startTime: String?, title: String, content: String?, address: String, latitude: Double?, longitude: Double?): Result<Long>
    suspend fun updatePlanSequence(planSequences: List<Pair<Long, Int>>): Result<Unit>
    suspend fun deletePlan(planId: Long): Result<Unit>
}