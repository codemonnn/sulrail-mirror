package com.codemon.sulrail.presentation.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.usecase.AutoLoginResult
import com.codemon.sulrail.domain.usecase.AutoLoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoLoginViewModel @Inject constructor(
    private val autoLoginUseCase: AutoLoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AutoLoginUiState())
    val uiState: StateFlow<AutoLoginUiState> = _uiState.asStateFlow()

    fun performAutoLogin() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = autoLoginUseCase()) {
                is AutoLoginResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAutoLoginSuccess = true
                    )
                }
                is AutoLoginResult.NoTokens -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        shouldShowLogin = true
                    )
                }
                is AutoLoginResult.TokenExpired -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        shouldShowLogin = true,
                        errorMessage = result.message
                    )
                }
                is AutoLoginResult.NetworkError -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        shouldRetry = true
                    )
                }
            }
        }
    }

    fun retryAutoLogin() {
        performAutoLogin()
    }

    fun clearAutoLoginSuccess() {
        _uiState.value = _uiState.value.copy(isAutoLoginSuccess = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null, shouldRetry = false)
    }
}

data class AutoLoginUiState(
    val isLoading: Boolean = false,
    val isAutoLoginSuccess: Boolean = false,
    val shouldShowLogin: Boolean = false,
    val shouldRetry: Boolean = false,
    val errorMessage: String? = null
)