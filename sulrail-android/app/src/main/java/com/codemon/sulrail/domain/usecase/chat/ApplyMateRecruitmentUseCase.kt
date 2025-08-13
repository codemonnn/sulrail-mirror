package com.codemon.sulrail.domain.usecase.chat

import com.codemon.sulrail.domain.repository.ChatRepository
import javax.inject.Inject

class ApplyMateRecruitmentUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(mateRecruitmentId: Long): Result<Long> {
        return repository.applyMateRecruitment(mateRecruitmentId)
    }
}