package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.composite.TravelChecklist

interface ChecklistRepository {
    fun getTravelChecklist(): List<TravelChecklist>
    fun updateChecklistItem(id: String, isCompleted: Boolean)
    fun getChecklistItemState(id: String): Boolean
}