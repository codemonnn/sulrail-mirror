package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class UpdatePlanSequenceUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(planSequenceUpdate: PlanSequenceUpdate): Result<Unit> {
        return scheduleRepository.updatePlanSequence(planSequenceUpdate)
    }
}