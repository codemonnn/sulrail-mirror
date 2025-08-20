package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.mate.MateGuest
import com.codemon.sulrail.domain.entity.schedule.ScheduleGuest
import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class GetScheduleGuestUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(scheduleGuest: ScheduleGuest): Result<List<MateGuest>> {
        return scheduleRepository.getScheduleGuest(scheduleGuest)
    }
}