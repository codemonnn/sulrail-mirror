package com.codemon.sulrail.presentation.ui.screen.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.usecase.auth.LoginUseCase
import com.codemon.sulrail.domain.usecase.member.RegisterFcmTokenUseCase
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerFcmTokenUseCase: RegisterFcmTokenUseCase
) : ViewModel() {
    
    companion object {
        private const val TAG = "LoginViewModel"
    }

    // UI 상태 관리
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // 일반 로그인
    fun basicLogin(username: String, password: String) {
        viewModelScope.launch {
            Log.d(TAG, "로그인 시작: username=$username")
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            loginUseCase(username, password)
                .onSuccess {
                    Log.d(TAG, "로그인 성공! FCM 토큰 발급 및 등록 시작")
                    
                    // 로그인 성공 후 FCM 토큰 발급 및 등록
                    handleFcmTokenRegistration()
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccess = true,
                        shouldRequestNotificationPermission = true
                    )
                    Log.d(TAG, "로그인 프로세스 완료")
                }
                .onFailure { exception ->
                    Log.e(TAG, "로그인 실패", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "로그인 실패: ${exception.message}"
                    )
                }
        }
    }

    private suspend fun handleFcmTokenRegistration() {
        try {
            Log.d(TAG, "1. FCM 토큰 발급 시작")
            
            // Firebase Messaging에서 직접 토큰 가져오기
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "FCM 토큰 가져오기 실패", task.exception)
                    return@addOnCompleteListener
                }

                // FCM 토큰 획득
                val token = task.result
                Log.d(TAG, "2. FCM 토큰 발급 성공: $token")
                
                // 서버에 토큰 등록
                viewModelScope.launch {
                    registerFcmTokenUseCase(token)
                        .onSuccess {
                            Log.d(TAG, "3. ✅ FCM 토큰 서버 등록 성공!")
                        }
                        .onFailure { exception ->
                            Log.e(TAG, "3. ❌ FCM 토큰 서버 등록 실패", exception)
                        }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "FCM 토큰 처리 중 예외 발생", e)
        }
    }

    // 에러 메시지 초기화
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 로그인 성공 상태 초기화
    fun clearLoginSuccess() {
        _uiState.value = _uiState.value.copy(isLoginSuccess = false)
    }
    
    // 알림 권한 요청 상태 초기화
    fun clearNotificationPermissionRequest() {
        _uiState.value = _uiState.value.copy(shouldRequestNotificationPermission = false)
    }
}