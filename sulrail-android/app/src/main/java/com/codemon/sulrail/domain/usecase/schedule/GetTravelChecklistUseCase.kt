package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.domain.repository.ChecklistRepository

class GetTravelChecklistUseCase(
    private val repository: ChecklistRepository
) {
    operator fun invoke(): List<TravelChecklist> {
        return repository.getTravelChecklist()
    }
}