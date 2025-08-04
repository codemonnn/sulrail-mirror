package com.codemon.sulrail.presentation.ui.model.mate

import androidx.compose.ui.graphics.Color
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.presentation.theme.female
import com.codemon.sulrail.presentation.theme.male

data class MateRecruitmentUiModel(
    val id: Long,
    val title: String,
    val period: String,
    val genderIcon: String,
    val genderColor: Color,
    val isBookmarked: Boolean,
    val imageRes: Int,
    val daysLeft: String,
    val participants: String,
    val maxParticipants: Int,
    val budget: String,
    val travelStyle: String,
    val ageRange: String
) {
    companion object {
        fun from(mateRecruitment: MateRecruitmentDetail, isBookmarked: Boolean = false): MateRecruitmentUiModel {
            return MateRecruitmentUiModel(
                id = mateRecruitment.mateRecruitmentId,
                title = mateRecruitment.title,
                period = formatPeriod(mateRecruitment.startPlanId, mateRecruitment.endPlanId),
                genderIcon = getGenderIcon(mateRecruitment.genderFilter.toString()),
                genderColor = getGenderColor(mateRecruitment.genderFilter.toString()),
                isBookmarked = isBookmarked,
                imageRes = R.drawable.logo, // 기본 이미지
                daysLeft = calculateDaysLeft(mateRecruitment.startPlanId),
                participants = "0", // API 응답에서 현재 참가자 수 받아와야 함
                maxParticipants = mateRecruitment.maximumPeople?.toInt() ?: 0,
                budget = formatBudget(mateRecruitment.budget),
                travelStyle = mateRecruitment.style.toString(),
                ageRange = "${mateRecruitment.minimumAgeFilter}~${mateRecruitment.maximumAgeFilter}세"
            )
        }

        private fun formatPeriod(startPlanId: Long?, endPlanId: Long?): String {
            // TODO: Plan ID를 기반으로 실제 날짜 조회 및 포맷팅 로직 구현
            return "여행 일정"
        }

        private fun getGenderIcon(gender: String): String {
            return when (gender.lowercase()) {
                "male", "남성" -> "♂"
                "female", "여성" -> "♀"
                else -> "♂♀"
            }
        }

        private fun getGenderColor(gender: String): Color {
            return when (gender.lowercase()) {
                "male", "남성" -> male
                "female", "여성" -> female
                else -> Color.Black
            }
        }

        private fun calculateDaysLeft(startPlanId: Long?): String {
            // TODO: Plan ID를 기반으로 실제 날짜 계산 로직 구현
            return "D-7"
        }

        private fun formatBudget(budget: Int?): String {
            return if (budget != null && budget > 0) {
                "${budget / 10000}만원"
            } else {
                "예산 미정"
            }
        }
    }
}

data class MateListUiModel(
    val recruitments: List<MateRecruitmentUiModel>,
    val totalCount: Int,
    val hasNext: Boolean
)

data class MyMateStatusUiModel(
    val appliedCount: Int,
    val recruitedCount: Int
)