package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class UpdatePlacePlanUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(placePlanUpdate : PlacePlanUpdate): Result<Unit> {
        return scheduleRepository.updatePlacePlan(placePlanUpdate)
    }
}