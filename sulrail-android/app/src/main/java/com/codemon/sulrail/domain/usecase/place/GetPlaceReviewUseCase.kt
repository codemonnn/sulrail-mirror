package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.entity.place.Review
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter
import com.codemon.sulrail.domain.repository.PlaceRepository
import javax.inject.Inject

data class GetPlaceReviewUseCase @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(filter: ReviewSearchFilter): Result<List<Review>> {
        return placeRepository.getPlaceReviews(filter)
    }
}