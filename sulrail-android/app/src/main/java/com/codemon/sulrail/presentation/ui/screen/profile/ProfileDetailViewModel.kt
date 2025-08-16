package com.codemon.sulrail.presentation.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.entity.profile.MannerRating
import com.codemon.sulrail.domain.entity.profile.TravelReview
import com.codemon.sulrail.domain.usecase.profile.GetUserInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileDetailViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase,
    private val userDataManager: UserDataManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileDetailUiState())
    val uiState: StateFlow<ProfileDetailUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                loadUserProfile()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "알 수 없는 오류가 발생했습니다."
                )
            }
        }
    }

    private suspend fun loadUserProfile() {
        try {
            // 로그인된 사용자의 ID 가져오기
            val userId = userDataManager.getMemberId()
            
            if (userId == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "로그인이 필요합니다."
                )
                return
            }
            
            getUserInfoUseCase(userId)
                .onSuccess { memberInfo ->
                    val mannerRatings = calculateMannerRatings(memberInfo)
                    val receivedReviews = mapToTravelReviews(memberInfo)
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        memberInfo = memberInfo,
                        mannerRatings = mannerRatings,
                        receivedReviews = receivedReviews
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "사용자 정보를 불러오는 중 오류가 발생했습니다."
                    )
                }
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "사용자 ID를 불러오는 중 오류가 발생했습니다."
            )
        }
    }

    fun refreshProfile() {
        loadProfileData()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun calculateMannerRatings(memberInfo: MemberInfo): List<MannerRating> {
        val ratingCounts = memberInfo.userReviews.groupingBy { it.rating }.eachCount()
        return listOf(
            MannerRating("👍", "좋아요", ratingCounts[3] ?: 0),
            MannerRating("😊", "괜찮아요", ratingCounts[2] ?: 0),
            MannerRating("⭐", "별로예요", ratingCounts[1] ?: 0)
        ).filter { it.count > 0 }
    }

    private fun mapToTravelReviews(memberInfo: MemberInfo): List<TravelReview> {
        return memberInfo.userReviews.map { review ->
            TravelReview(
                content = review.content,
                rating = review.rating
            )
        }
    }

}