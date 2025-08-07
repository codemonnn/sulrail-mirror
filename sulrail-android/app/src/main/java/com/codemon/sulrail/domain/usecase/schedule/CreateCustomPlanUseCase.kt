package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import java.time.LocalDate
import java.time.LocalDateTime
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
        address: String?,
        latitude: Double?,
        longitude: Double?
    ): Result<Long> {
        val customPlanCreate = CustomPlanCreate(
            scheduleId = scheduleId,
            date = LocalDate.parse(date),
            startTime = startTime?.let { LocalDateTime.parse(it) },
            title = title,
            content = content,
            address = address
        )
        return repository.createCustomPlan(customPlanCreate)
    }
}