package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.repository.ScheduleRepository

class GetCurrentSchedulesUseCase(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(memberId: Long): List<ScheduleWithDetails> {
        return repository.getCurrentSchedules(memberId)
    }
}