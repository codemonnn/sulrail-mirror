package com.codemon.sulrail.presentation.ui.model

import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.domain.entity.schedule.checklist.ChecklistCategory

data class ChecklistUiModel(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val categoryTitle: String,
    val categoryColor: androidx.compose.ui.graphics.Color
) {
    companion object {
        fun from(checklist: TravelChecklist): ChecklistUiModel {
            return ChecklistUiModel(
                id = checklist.id,
                title = checklist.title,
                isCompleted = checklist.isCompleted,
                categoryTitle = getCategoryTitle(checklist.category),
                categoryColor = getCategoryColor(checklist.category)
            )
        }

        private fun getCategoryTitle(category: ChecklistCategory): String {
            return when (category) {
                ChecklistCategory.RESERVATION -> "예약 확인"
                ChecklistCategory.PREPARATION -> "준비물"
                ChecklistCategory.DOCUMENT -> "서류"
                ChecklistCategory.SAFETY -> "안전"
            }
        }

        private fun getCategoryColor(category: ChecklistCategory): androidx.compose.ui.graphics.Color {
            return when (category) {
                ChecklistCategory.RESERVATION -> androidx.compose.ui.graphics.Color(0xFF4ECDC4)
                ChecklistCategory.PREPARATION -> androidx.compose.ui.graphics.Color(0xFFFF9800)
                ChecklistCategory.DOCUMENT -> androidx.compose.ui.graphics.Color(0xFF2196F3)
                ChecklistCategory.SAFETY -> androidx.compose.ui.graphics.Color(0xFFF44336)
            }
        }
    }
}