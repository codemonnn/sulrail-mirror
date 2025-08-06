package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateCustomPlanUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    suspend operator fun invoke(
        scheduleId: Long,
        date: String,
        startTime: String?,
        title: String,
        content: String?,
        address: String,
        latitude: Double?,
        longitude: Double?
    ): Result<Long> {
        return repository.createCustomPlan(
            scheduleId, date, startTime, title, content, address, latitude, longitude
        )
    }
}