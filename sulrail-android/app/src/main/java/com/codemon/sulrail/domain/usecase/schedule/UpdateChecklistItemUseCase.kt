package com.codemon.sulrail.domain.usecase.schedule

import com.codemon.sulrail.domain.repository.ChecklistRepository

class UpdateChecklistItemUseCase(
    private val repository: ChecklistRepository
) {
    operator fun invoke(id: String, isCompleted: Boolean) {
        repository.updateChecklistItem(id, isCompleted)
    }
}