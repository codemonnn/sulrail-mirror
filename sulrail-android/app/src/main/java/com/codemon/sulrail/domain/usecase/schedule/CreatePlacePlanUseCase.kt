package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreatePlacePlanUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(
        scheduleId: Long, 
        placeId: Long, 
        date: String, 
        startTime: String?
    ): Result<Long> {
        return repository.createPlacePlan(scheduleId, placeId, date, startTime)
    }
}