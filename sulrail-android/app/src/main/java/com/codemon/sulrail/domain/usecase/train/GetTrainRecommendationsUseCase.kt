package com.codemon.sulrail.domain.usecase.train

import com.codemon.sulrail.domain.entity.train.TrainRecommendation
import com.codemon.sulrail.domain.repository.TrainRepository
import javax.inject.Inject

class GetTrainRecommendationsUseCase @Inject constructor(
    private val repository: TrainRepository
) {
    suspend operator fun invoke(planId: Long): Result<List<TrainRecommendation>> {
        return repository.getTrainRecommendations(planId)
    }
}