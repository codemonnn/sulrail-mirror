package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class DeletePlanUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(planId: Long): Result<Unit> {
        return repository.deletePlan(planId)
    }
}