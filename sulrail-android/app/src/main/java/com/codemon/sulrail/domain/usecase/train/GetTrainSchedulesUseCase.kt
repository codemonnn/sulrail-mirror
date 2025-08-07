package com.codemon.sulrail.domain.usecase.train

import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.entity.train.TrainScheduleInfo
import com.codemon.sulrail.domain.repository.TrainRepository
import javax.inject.Inject

class GetTrainSchedulesUseCase @Inject constructor(
    private val repository: TrainRepository
) {
    suspend operator fun invoke(filter: TrainScheduleGet): Result<TrainScheduleInfo> {
        return repository.getTrainSchedules(filter)
    }
}