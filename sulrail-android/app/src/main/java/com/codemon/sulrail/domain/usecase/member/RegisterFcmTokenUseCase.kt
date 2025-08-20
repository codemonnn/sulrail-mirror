package com.codemon.sulrail.domain.usecase.member

import com.codemon.sulrail.domain.repository.UserRepository
import javax.inject.Inject

class RegisterFcmTokenUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(token: String): Result<Unit> {
        return userRepository.registerFcmToken(token)
    }
}