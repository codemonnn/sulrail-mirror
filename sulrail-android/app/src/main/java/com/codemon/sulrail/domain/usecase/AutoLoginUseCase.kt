package com.codemon.sulrail.domain.usecase

import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class AutoLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): AutoLoginResult {
        return try {
            // 로직 구현 필요
            AutoLoginResult.NoTokens
        } catch (e: Exception) {
            // 네트워크 오류 등의 예외 처리
            AutoLoginResult.NetworkError("자동 로그인 중 오류 발생: ${e.message}")
        }
    }
}

sealed class AutoLoginResult {
    object Success : AutoLoginResult()
    object NoTokens : AutoLoginResult()
    data class TokenExpired(val message: String) : AutoLoginResult()
    data class NetworkError(val message: String) : AutoLoginResult()
}