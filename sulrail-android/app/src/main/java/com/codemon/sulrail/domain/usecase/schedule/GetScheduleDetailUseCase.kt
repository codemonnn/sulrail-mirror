package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class GetScheduleDetailUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(scheduleId: Long): Result<Schedule> {
        return repository.getScheduleDetail(scheduleId)
    }
}