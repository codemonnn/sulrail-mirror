package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetailEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateRecruitmentDetailUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateRecruitmentId: Long): Result<MateRecruitmentDetailEntity> {
        return mateRepository.getMateRecruitmentDetail(mateRecruitmentId)
    }
}