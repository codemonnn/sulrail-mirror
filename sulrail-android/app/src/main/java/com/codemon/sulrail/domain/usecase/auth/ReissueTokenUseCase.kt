package com.codemon.sulrail.domain.usecase.auth

import com.codemon.sulrail.domain.entity.TokenInfo
import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class ReissueTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<TokenInfo> {
        return authRepository.reissueToken()
    }
}