package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateRevieweeUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(mateRecruitmentId: Long): Result<List<BasicMember>> {
        return mateRepository.getMateReviewee(mateRecruitmentId)
    }
}