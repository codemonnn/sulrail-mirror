package com.codemon.sulrail.domain.entity.composite

data class TravelChecklist(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val category: ChecklistCategory
)
