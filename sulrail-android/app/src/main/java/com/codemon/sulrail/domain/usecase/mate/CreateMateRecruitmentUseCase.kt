package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateMateRecruitmentUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(recruitment: MateRecruitmentCreate): Result<Unit> {
        return mateRepository.createMateRecruitment(recruitment)
    }
}