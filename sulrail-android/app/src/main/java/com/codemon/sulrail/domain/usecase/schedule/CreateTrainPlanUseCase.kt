package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateTrainPlanUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(trainPlanCreate: TrainPlanCreate): Result<Long> {
        return scheduleRepository.createTrainPlan(trainPlanCreate)
    }
}