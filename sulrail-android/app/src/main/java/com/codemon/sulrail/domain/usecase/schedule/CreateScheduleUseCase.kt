package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateScheduleUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(title: String, startDate: String, endDate: String): Result<Long> {
        return repository.createSchedule(title, startDate, endDate)
    }
}