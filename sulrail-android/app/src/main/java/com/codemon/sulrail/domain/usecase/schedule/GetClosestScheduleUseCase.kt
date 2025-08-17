package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class GetClosestScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(): Result<ClosestSchedule?> {
        return scheduleRepository.getClosestSchedule()
    }
}