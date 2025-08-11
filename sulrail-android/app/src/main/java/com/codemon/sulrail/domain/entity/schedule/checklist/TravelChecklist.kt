package com.codemon.sulrail.domain.entity.schedule.checklist

data class TravelChecklist(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val category: ChecklistCategory
)
