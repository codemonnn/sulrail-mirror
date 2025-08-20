package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateRecruitmentPlansUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateRecruitmentId: Long): Result<List<Plan>> {
        return mateRepository.getMateRecruitmentPlans(mateRecruitmentId)
    }
}