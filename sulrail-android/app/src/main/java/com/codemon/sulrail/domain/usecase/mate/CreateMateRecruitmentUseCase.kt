package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateMateRecruitmentUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(recruitment: MateRecruitmentEntity): Result<Unit> {
        return mateRepository.createMateRecruitment(recruitment)
    }
}