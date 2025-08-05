package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class GetSchedulesUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(filter: ScheduleSearchFilter): Result<List<Schedule>> {
        return repository.getSchedules(filter)
    }
}