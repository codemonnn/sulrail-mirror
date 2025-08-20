package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

class CreatePlacePlanUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(placePlanCreate : PlacePlanCreate): Result<Long> {
        return scheduleRepository.createPlacePlan(placePlanCreate)
    }
}