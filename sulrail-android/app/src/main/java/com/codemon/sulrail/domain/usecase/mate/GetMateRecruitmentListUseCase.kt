package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentListFilterEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummaryEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateRecruitmentListUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(filter: MateRecruitmentListFilterEntity): Result<List<MateRecruitmentSummaryEntity>> {
        return mateRepository.getMateRecruitmentList(filter)
    }
}