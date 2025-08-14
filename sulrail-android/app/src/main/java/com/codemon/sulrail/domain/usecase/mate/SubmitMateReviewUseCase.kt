package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class SubmitMateReviewUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(review: MateReview): Result<Unit> {
        return mateRepository.createMateReview(review)
    }
}