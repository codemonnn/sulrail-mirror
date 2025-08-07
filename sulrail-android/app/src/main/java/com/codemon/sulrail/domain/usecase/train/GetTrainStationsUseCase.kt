package com.codemon.sulrail.domain.usecase.train

import com.codemon.sulrail.domain.entity.train.TrainStation
import com.codemon.sulrail.domain.repository.TrainRepository
import javax.inject.Inject

class GetTrainStationsUseCase @Inject constructor(
    private val repository: TrainRepository
) {
    suspend operator fun invoke(): Result<List<TrainStation>> {
        return repository.getTrainStations()
    }
}