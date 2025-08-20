package com.codemon.sulrail.presentation.ui.screen.auth

// UI 상태 데이터 클래스
data class LoginUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val shouldRequestNotificationPermission: Boolean = false,
    val errorMessage: String? = null
)