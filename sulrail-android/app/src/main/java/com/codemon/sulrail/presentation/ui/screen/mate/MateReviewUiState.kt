package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.member.BasicMember

data class MateReviewUiState(
    val mateRecruitmentId: Long,
    val mates: List<BasicMember> = emptyList(),
    val currentMateIndex: Int = 0,
    val selectedFeeling: ReviewFeeling? = null,
    val reviewText: String = "",
    val reviewDataMap: Map<Long, ReviewData> = emptyMap(), // 각 동행인별 리뷰 데이터 저장
    val isLoading: Boolean = false,
    val error: String? = null,
    val isReviewComplete: Boolean = false,
    val validationError: String? = null
) {
    val currentTeammate: BasicMember?
        get() = mates.getOrNull(currentMateIndex)
    
    val isLastTeammate: Boolean
        get() = currentMateIndex >= mates.size - 1
    
    val isFirstTeammate: Boolean
        get() = currentMateIndex == 0
    
    val hasNextTeammate: Boolean
        get() = currentMateIndex < mates.size - 1
    
    val hasPreviousTeammate: Boolean
        get() = currentMateIndex > 0
    
    val currentProgress: String
        get() = "${currentMateIndex + 1}/${mates.size}"
        
    val canSubmitAllReviews: Boolean
        get() = mates.all { mate ->
            reviewDataMap[mate.id]?.selectedFeeling != null
        }
}

data class ReviewData(
    val selectedFeeling: ReviewFeeling? = null,
    val reviewText: String = ""
)

enum class ReviewFeeling(val displayName: String, val emoji: String) {
    GOOD("좋았어요", "😊"),
    NORMAL("평범해요", "😐"),
    BAD("싫었어요", "😞")
}