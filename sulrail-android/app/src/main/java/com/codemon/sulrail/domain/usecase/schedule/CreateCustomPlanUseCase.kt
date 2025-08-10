package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import javax.inject.Inject

class CreateCustomPlanUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(customPlanCreate: CustomPlanCreate): Result<Long> {
        return repository.createCustomPlan(customPlanCreate)
    }
}