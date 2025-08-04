package com.codemon.sulrail.presentation.ui.model

import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import java.time.LocalDate

data class ScheduleUiModel(
    val id: Long,
    val title: String,
    val route: String,
    val startDate: String,
    val endDate: String,
    val duration: String,
    val planCount: Int,
    val trainCount: Int,
    val ownerName: String,
    val backgroundColor: androidx.compose.ui.graphics.Color,
    val isAiCreated: Boolean
) {
    companion object {
        fun from(scheduleWithDetails: ScheduleWithDetails): ScheduleUiModel {
            val schedule = scheduleWithDetails.schedule
            val duration = calculateDuration(schedule.startDate, schedule.endDate)

            return ScheduleUiModel(
                id = schedule.scheduleId,
                title = schedule.title,
                route = scheduleWithDetails.route ?: "설레일 여행",
                startDate = formatDate(schedule.startDate),
                endDate = formatDate(schedule.endDate),
                duration = duration,
                planCount = scheduleWithDetails.planCount,
                trainCount = scheduleWithDetails.trainCount,
                ownerName = scheduleWithDetails.owner.nickname,
                backgroundColor = if (schedule.aiCreated)
                    androidx.compose.ui.graphics.Color(0xFF667eea)
                else
                    androidx.compose.ui.graphics.Color(0xFF4ECDC4),
                isAiCreated = schedule.aiCreated
            )
        }

        private fun calculateDuration(startDate: LocalDate, endDate: LocalDate): String {
            // 날짜 계산 로직
            return "3박 4일" // 임시
        }

        private fun formatDate(date: LocalDate): String {
            // 날짜 포맷팅 로직
            return "2025-08-12"
        }
    }
}