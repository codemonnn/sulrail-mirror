package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateMateRecruitmentUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(recruitment: MateRecruitmentDetail): Result<Unit> {
        return mateRepository.createMateRecruitment(recruitment)
    }
}