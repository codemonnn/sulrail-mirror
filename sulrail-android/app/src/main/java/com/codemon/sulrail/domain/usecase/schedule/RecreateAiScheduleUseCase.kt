package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class RecreateAiScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(aiCreatedId: String): Result<String> {
        return scheduleRepository.recreateAiSchedule(aiCreatedId)
    }
}