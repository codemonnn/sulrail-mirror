package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateBookmarkUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateRecruitmentSummary: MateRecruitmentSummary): Result<Unit> {
        return mateRepository.createBookmark(mateRecruitmentSummary)
    }
}