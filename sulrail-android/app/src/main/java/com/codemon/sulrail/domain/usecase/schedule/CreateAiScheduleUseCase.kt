package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.ScheduleAiCreate
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateAiScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
){
    suspend operator fun invoke(scheduleAiCreate: ScheduleAiCreate): Result<Schedule> {
        return scheduleRepository.createAiSchedule(scheduleAiCreate)
    }
}