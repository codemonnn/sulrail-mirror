package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateRecruitmentListUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(filter: MateRecruitmentSearchFilter): Result<List<MateRecruitment>> {
        return mateRepository.getMateRecruitmentList(filter)
    }
}