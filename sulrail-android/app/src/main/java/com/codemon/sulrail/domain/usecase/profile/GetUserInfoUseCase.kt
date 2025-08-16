package com.codemon.sulrail.domain.usecase.profile

import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.repository.UserRepository
import javax.inject.Inject

class GetUserInfoUseCase @Inject constructor(
    private val userRepository: UserRepository
){
    suspend operator fun invoke(userId: Long): Result<MemberInfo> {
        return userRepository.getUserInfo(userId)
    }
}