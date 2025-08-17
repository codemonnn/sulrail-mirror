package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.repository.PlaceRepository
import javax.inject.Inject

class RecommendReview @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(reviewId: Long): Result<Unit> {
        return placeRepository.recommendReview(reviewId)
    }
}