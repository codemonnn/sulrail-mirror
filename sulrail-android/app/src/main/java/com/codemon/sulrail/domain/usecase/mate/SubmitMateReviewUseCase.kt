package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateReviewCreate
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class SubmitMateReviewUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateReviewCreate: MateReviewCreate): Result<Unit> {
        return mateRepository.createMateReview(mateReviewCreate)
    }
}