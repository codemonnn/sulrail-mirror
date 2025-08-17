package com.codemon.sulrail.presentation.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.usecase.profile.GetUserInfoUseCase
import com.codemon.sulrail.domain.usecase.auth.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileMainViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase,
    private val userDataManager: UserDataManager,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileMainUiState(
        memberInfo = MemberInfo(
            userName = "",
            phone = "",
            profile = "",
            nickname = "사용자",
            gender = "남성",
            birthDate = "1999.07.05",
            introduction = "안녕하세요",
            mbti = "MBTI를 선택해주세요",
            sulrailSpeed = 150.0,
            userReviews = emptyList()
        )
    ))
    val uiState: StateFlow<ProfileMainUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                loadUserInfo()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "알 수 없는 오류가 발생했습니다."
                )
            }
        }
    }

    private suspend fun loadUserInfo() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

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

            _uiState.value = _uiState.value.copy(userId = userId)
            
            getUserInfoUseCase(userId)
                .onSuccess { memberInfo ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        memberInfo = memberInfo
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

    fun logout() {
        viewModelScope.launch {
            android.util.Log.d("ProfileMainViewModel", "logout() 호출됨")
            _uiState.value = _uiState.value.copy(isLogoutLoading = true, errorMessage = null)

            try {
                android.util.Log.d("ProfileMainViewModel", "signOutUseCase 호출 시작")
                signOutUseCase().fold(
                    onSuccess = {
                        android.util.Log.d("ProfileMainViewModel", "로그아웃 성공")
                        _uiState.value = _uiState.value.copy(
                            isLogoutLoading = false,
                            isLoggedOut = true
                        )
                    },
                    onFailure = { error ->
                        android.util.Log.e("ProfileMainViewModel", "로그아웃 실패: ${error.message}")
                        _uiState.value = _uiState.value.copy(
                            isLogoutLoading = false,
                            errorMessage = error.message ?: "로그아웃 중 오류가 발생했습니다."
                        )
                    }
                )
            } catch (e: Exception) {
                android.util.Log.e("ProfileMainViewModel", "로그아웃 예외: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLogoutLoading = false,
                    errorMessage = "로그아웃 중 오류가 발생했습니다."
                )
            }
        }
    }
}