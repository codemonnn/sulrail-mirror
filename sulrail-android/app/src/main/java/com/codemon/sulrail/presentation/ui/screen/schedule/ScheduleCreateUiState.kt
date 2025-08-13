package com.codemon.sulrail.presentation.ui.screen.schedule

import com.codemon.sulrail.domain.entity.Region
import com.codemon.sulrail.domain.entity.region.Region as RegionEntity
import com.codemon.sulrail.domain.entity.schedule.Schedule
import java.time.LocalDate

data class ScheduleCreateUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val departureRegion: Region? = null,
    val arrivalRegion: Region? = null,
    val selectedRegions: List<Region> = emptyList(),
    val regions: RegionEntity? = null,
    val selectedTheme: TravelTheme? = null,
    val selectedCompanionType: CompanionType = CompanionType.ALONE,
    val selectedTravelStyle: TravelStyle = TravelStyle.FAST,
    val isStartDatePickerVisible: Boolean = false,
    val isEndDatePickerVisible: Boolean = false,
    val errorMessage: String? = null,
    val isCreateButtonEnabled: Boolean = false,
    val isScheduleCreated: Boolean = false,
    val createdScheduleId: Long? = null,
    val createdScheduleData: Schedule? = null, // AI 생성된 전체 일정 데이터
    val isAiRecommendationMode: Boolean = true
) {
    // Date validation properties
    val isValidPeriod: Boolean
        get() = hasValidDateRange() && isDateRangeLogical()

    val hasDatesSelected: Boolean
        get() = startDate != null && endDate != null

    // Formatted text properties
    val periodText: String
        get() = formatDateRange(startDate, endDate)

    val selectedRegionText: String
        get() = formatRegionSelection(selectedRegions)

    val departureStationText: String
        get() = departureRegion?.let { formatStationName(it) } ?: ""

    val arrivalStationText: String
        get() = arrivalRegion?.let { formatStationName(it) } ?: ""

    // Validation state properties
    val isTitleValid: Boolean
        get() = title.isNotBlank()

    val isStationSelectionComplete: Boolean
        get() = departureRegion != null && arrivalRegion != null

    val isThemeSelectionComplete: Boolean
        get() = selectedTheme != null

    val isRegionSelectionComplete: Boolean
        get() = selectedRegions.isNotEmpty()

    // Helper methods for better readability
    private fun hasValidDateRange(): Boolean = startDate != null && endDate != null

    private fun isDateRangeLogical(): Boolean = 
        startDate != null && endDate != null && 
        !startDate.isBefore(LocalDate.now()) && 
        startDate <= endDate

    private fun formatDateRange(start: LocalDate?, end: LocalDate?): String {
        return when {
            start != null && end != null -> {
                "${formatDate(start)} ~ ${formatDate(end)}"
            }
            else -> ""
        }
    }

    private fun formatDate(date: LocalDate): String {
        return "${date.year}.${date.monthValue.toString().padStart(2, '0')}.${date.dayOfMonth.toString().padStart(2, '0')}"
    }

    private fun formatRegionSelection(regions: List<Region>): String {
        return when {
            regions.isEmpty() -> ""
            regions.size == 1 -> regions.first().sdName
            else -> "${regions.first().sdName} 외 ${regions.size - 1}곳"
        }
    }

    private fun formatStationName(region: Region): String {
        return if (region.sggName.isNotBlank() && !isSpecialCity(region.sdName)) {
            region.sggName
        } else {
            region.sdName
        }
    }

    private fun isSpecialCity(cityName: String): Boolean {
        return cityName.contains("특별시") || 
               cityName.contains("광역시") || 
               cityName.contains("특별자치시") || 
               cityName.contains("특별자치도")
    }
}

enum class TravelTheme(val displayName: String, val icon: String) {
    CULTURE_HISTORY("문화/역사", "🏛️"),
    NATURE_HEALING("자연/힐링", "🏔️"),
    ALCOHOL("술과함께", "🍺"),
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