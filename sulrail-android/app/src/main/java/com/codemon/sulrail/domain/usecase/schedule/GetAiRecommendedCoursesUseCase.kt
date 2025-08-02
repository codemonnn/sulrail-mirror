package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.repository.ScheduleRepository

class GetAiRecommendedCoursesUseCase(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(): List<AiRecommendedCourse> {
        return repository.getAiRecommendedCourses()
    }
}