package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class GetAiScheduleDetailUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(aiCreatedId: String): Result<Schedule> {
        return repository.getAiScheduleDetail(aiCreatedId)
    }
}