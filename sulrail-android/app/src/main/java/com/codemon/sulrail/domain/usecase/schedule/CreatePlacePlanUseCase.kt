package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import java.time.LocalDate
import java.time.LocalDateTime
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
        val placePlanCreate = PlacePlanCreate(
            scheduleId = scheduleId,
            placeId = placeId,
            date = LocalDate.parse(date),
            startTime = startTime?.let { LocalDateTime.parse(it) }
        )
        return repository.createPlacePlan(placePlanCreate)
    }
}