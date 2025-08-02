package com.codemon.sulrail.domain.usecase.auth

import com.codemon.sulrail.domain.entity.TokenInfo
import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<TokenInfo> {
        if (username.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("아이디와 비밀번호를 입력해주세요."))
        }
        
        return authRepository.basicLogin(username, password)
    }
}