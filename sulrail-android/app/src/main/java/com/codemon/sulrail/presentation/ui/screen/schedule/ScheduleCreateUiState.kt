package com.codemon.sulrail.presentation.ui.screen.schedule

import com.codemon.sulrail.domain.entity.Region
import java.time.LocalDate

data class ScheduleCreateUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val departureRegion: Region? = null,
    val arrivalRegion: Region? = null,
    val selectedRegions: List<Region> = emptyList(),
    val selectedThemes: List<TravelTheme> = emptyList(),
    val selectedCompanionType: CompanionType = CompanionType.ALONE,
    val selectedTravelStyle: TravelStyle = TravelStyle.FAST,
    val isStartDatePickerVisible: Boolean = false,
    val isEndDatePickerVisible: Boolean = false,
    val errorMessage: String? = null,
    val isCreateButtonEnabled: Boolean = false,
    val isScheduleCreated: Boolean = false,
    val createdScheduleId: Long? = null,
    val isAiRecommendationMode: Boolean = true
) {
    val isValidPeriod: Boolean
        get() = startDate != null && endDate != null && startDate <= endDate

    val periodText: String
        get() = when {
            startDate != null && endDate != null -> {
                "${startDate.year}.${startDate.monthValue.toString().padStart(2, '0')}.${startDate.dayOfMonth.toString().padStart(2, '0')} ~ ${endDate.year}.${endDate.monthValue.toString().padStart(2, '0')}.${endDate.dayOfMonth.toString().padStart(2, '0')}"
            }
            else -> ""
        }

    val selectedRegionText: String
        get() = when {
            selectedRegions.isEmpty() -> ""
            selectedRegions.size == 1 -> selectedRegions.first().sdName
            else -> "${selectedRegions.first().sdName} 외 ${selectedRegions.size - 1}곳"
        }
}

enum class TravelTheme(val displayName: String, val icon: String) {
    CULTURE_HISTORY("문화/역사", "🏛️"),
    NATURE_HEALING("자연/힐링", "🏔️"),
    FOOD("맛집탐방", "🍜"),
    PHOTO_SPOT("포토스팟", "📸"),
    FESTIVAL_ACTIVITY("축제/액티비티", "🎪")
}

enum class CompanionType(val displayName: String) {
    ALONE("혼자"),
    FRIEND("친구"),
    FAMILY("가족"),
    COUPLE("연인"),
    CHILDREN("아이")
}

enum class TravelStyle(val displayName: String, val description: String, val icon: String, val color: String) {
    FAST("빠릿빠릿", "빠른 속도 분위기로\n꽉찬 계획이 좋아요", "⚡", "#FFD700"),
    SLOW("여유롭게", "느긋한 속도가\n좋아요 충분한 휴식", "🌸", "#FFB6C1")
}