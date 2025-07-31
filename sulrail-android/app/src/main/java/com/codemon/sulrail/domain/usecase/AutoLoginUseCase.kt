package com.codemon.sulrail.domain.usecase

import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class AutoLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): AutoLoginResult {
        return try {
            // 1. 저장된 토큰 확인
            if (!authRepository.hasStoredTokens()) {
                return AutoLoginResult.NoTokens
            }

            // 2. 액세스 토큰 검증
            authRepository.validateToken()
                .onSuccess {
                    return AutoLoginResult.Success
                }
                .onFailure { tokenValidationError ->
                    // 3. 액세스 토큰 만료 시 리프레시 토큰으로 재발급 시도
                    return authRepository.reissueToken()
                        .fold(
                            onSuccess = { AutoLoginResult.Success },
                            onFailure = { reissueError ->
                                // 4. 리프레시 토큰도 만료된 경우
                                AutoLoginResult.TokenExpired(
                                    "토큰 갱신 실패: ${reissueError.message}"
                                )
                            }
                        )
                }

            AutoLoginResult.NetworkError("알 수 없는 오류")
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