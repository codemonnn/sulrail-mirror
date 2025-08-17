package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.MateScheduleCreate
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateMateScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(mateScheduleCreate : MateScheduleCreate): Result<Unit> {
        return scheduleRepository.createMateSchedule(mateScheduleCreate)
    }
}