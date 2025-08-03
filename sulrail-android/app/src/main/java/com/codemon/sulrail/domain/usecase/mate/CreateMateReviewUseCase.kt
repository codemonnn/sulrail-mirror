package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateReviewEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateMateReviewUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(userId: Long, review: MateReviewEntity): Result<Unit> {
        return mateRepository.postMateReview(userId, review)
    }
}