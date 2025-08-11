package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(title: String, startDate: String, endDate: String): Result<Long> {
        return scheduleRepository.createSchedule(title, startDate, endDate)
    }
}