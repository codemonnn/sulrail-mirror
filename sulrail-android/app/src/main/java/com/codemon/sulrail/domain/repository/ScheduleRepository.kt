package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.Schedule
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails

interface ScheduleRepository {
    suspend fun getCurrentSchedules(memberId: Long): List<ScheduleWithDetails>
    suspend fun getAiRecommendedCourses(): List<AiRecommendedCourse>
    suspend fun getScheduleById(scheduleId: Long): Schedule?
    suspend fun createSchedule(schedule: Schedule): Long
}