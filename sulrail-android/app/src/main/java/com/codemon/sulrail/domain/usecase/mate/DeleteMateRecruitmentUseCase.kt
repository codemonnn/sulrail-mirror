package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class DeleteMateRecruitmentUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateRecruitmentId: Long): Result<Unit> {
        return mateRepository.deleteMateRecruitment(mateRecruitmentId)
    }
}