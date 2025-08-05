package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter

interface ScheduleRepository {
    suspend fun getCurrentSchedules(memberId: Long): List<ScheduleWithDetails>
    suspend fun getAiRecommendedCourses(): List<AiRecommendedCourse>
    suspend fun getScheduleById(scheduleId: Long): Schedule?
    suspend fun createSchedule(schedule: Schedule): Long
    suspend fun getSchedules(filter: ScheduleSearchFilter): Result<List<Schedule>>
    suspend fun getScheduleDetail(scheduleId: Long): Result<Schedule>
}