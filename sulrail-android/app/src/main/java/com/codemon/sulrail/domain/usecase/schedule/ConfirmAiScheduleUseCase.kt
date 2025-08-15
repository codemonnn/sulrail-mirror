package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class ConfirmAiScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(aiCreatedId: String): Result<Long> {
        return scheduleRepository.confirmAiSchedule(aiCreatedId)
    }
}